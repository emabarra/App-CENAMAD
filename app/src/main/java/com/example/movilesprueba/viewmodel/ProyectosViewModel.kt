package com.example.movilesprueba.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.movilesprueba.data.preferences.UserPreferences
import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.Proyecto
import com.example.movilesprueba.repository.NoticiasRepository
import com.example.movilesprueba.repository.ProyectosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProyectosViewModel(
    private val proyectosRepository: ProyectosRepository,
    private val noticiasRepository: NoticiasRepository,
    private val userPreferences: UserPreferences? = null
) : ViewModel() {

    private val todosProyectos = proyectosRepository.obtenerProyectos()

    private val _followedIds = MutableStateFlow(UserPreferences.DEFAULT_FOLLOWED_PROJECTS)
    val followedIds: StateFlow<Set<String>> = _followedIds.asStateFlow()

    private val _soloSeguidos = MutableStateFlow(false)
    val soloSeguidos: StateFlow<Boolean> = _soloSeguidos.asStateFlow()

    private val _noticias = MutableStateFlow<List<Noticia>>(emptyList())
    val noticias: StateFlow<List<Noticia>> = _noticias.asStateFlow()

    val proyectosVisibles: StateFlow<List<Proyecto>> = combine(
        MutableStateFlow(todosProyectos),
        _followedIds,
        _soloSeguidos
    ) { lista, seguidos, solo ->
        if (solo) lista.filter { seguidos.contains(it.id) } else lista
    }.stateIn(viewModelScope, SharingStarted.Eagerly, todosProyectos)

    init {
        userPreferences?.let { prefs ->
            viewModelScope.launch {
                prefs.followedProjectIds.collect { _followedIds.value = it }
            }
        }
        cargarNoticiasRelacionadas()
        viewModelScope.launch {
            noticiasRepository.cambios.collect {
                cargarNoticiasRelacionadas()
            }
        }
    }

    private fun cargarNoticiasRelacionadas() {
        viewModelScope.launch {
            runCatching {
                noticiasRepository.obtenerNoticiasConEstado().noticias
            }.onSuccess {
                _noticias.value = it
            }
        }
    }

    fun toggleSeguirProyecto(projectId: String) {
        viewModelScope.launch {
            if (userPreferences != null) {
                userPreferences.toggleFollowedProject(projectId)
            } else {
                val actual = _followedIds.value.toMutableSet()
                if (!actual.add(projectId)) actual.remove(projectId)
                _followedIds.value = actual
            }
        }
    }

    fun toggleSoloSeguidos() {
        _soloSeguidos.value = !_soloSeguidos.value
    }

    class Factory(
        private val proyectosRepository: ProyectosRepository,
        private val noticiasRepository: NoticiasRepository,
        private val userPreferences: UserPreferences? = null
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ProyectosViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return ProyectosViewModel(proyectosRepository, noticiasRepository, userPreferences) as T
        }
    }
}
