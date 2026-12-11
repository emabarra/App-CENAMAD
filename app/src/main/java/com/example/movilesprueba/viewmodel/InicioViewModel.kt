package com.example.movilesprueba.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.movilesprueba.data.preferences.UserPreferences
import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.Proyecto
import com.example.movilesprueba.repository.IndicadorItem
import com.example.movilesprueba.repository.IndicadoresRepository
import com.example.movilesprueba.repository.NoticiasRepository
import com.example.movilesprueba.repository.ProyectosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InicioViewModel(
    private val noticiasRepository: NoticiasRepository,
    private val proyectosRepository: ProyectosRepository,
    private val indicadoresRepository: IndicadoresRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _todasNoticias = MutableStateFlow<List<Noticia>>(emptyList())
    private val _desdeCache = MutableStateFlow(false)
    val desdeCache: StateFlow<Boolean> = _desdeCache.asStateFlow()

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    val temasInteres: StateFlow<Set<String>> = userPreferences.preferredTopics
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences.DEFAULT_TOPICS)

    val savedNewsIds: StateFlow<Set<Int>> = userPreferences.savedNewsIds
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val readNewsIds: StateFlow<Set<Int>> = userPreferences.readNewsIds
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val notificacionesActivas: StateFlow<Boolean> = userPreferences.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val userEmail: StateFlow<String> = userPreferences.userEmail
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val indicadoresFijados: StateFlow<List<IndicadorItem>> = userPreferences.pinnedIndicatorIds
        .combine(MutableStateFlow(indicadoresRepository.obtenerIndicadores())) { pinned, todos ->
            val filtrados = todos.filter { pinned.contains(it.id) }
            filtrados.ifEmpty { todos.take(3) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val proyectosSeguidos: StateFlow<List<Proyecto>> = userPreferences.followedProjectIds
        .combine(MutableStateFlow(proyectosRepository.obtenerProyectos())) { seguidos, todos ->
            val filtrados = todos.filter { seguidos.contains(it.id) }
            filtrados.ifEmpty { todos.take(2) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val noticiasDestacadasParaTi: StateFlow<List<Noticia>> = combine(
        _todasNoticias,
        temasInteres
    ) { noticias, temas ->
        val afines = noticias.filter { temas.contains(it.ejeTematicoSugerido()) }
        val resto = noticias.filterNot { afines.contains(it) }
        (afines + resto).take(4)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val totalNoticias: StateFlow<Int> = _todasNoticias
        .combine(MutableStateFlow(Unit)) { lista, _ -> lista.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    init {
        refrescar()
        viewModelScope.launch {
            noticiasRepository.cambios.collect {
                refrescar()
            }
        }
    }

    fun refrescar() {
        viewModelScope.launch {
            _cargando.value = true
            runCatching {
                noticiasRepository.obtenerNoticiasConEstado()
            }.onSuccess { res ->
                _todasNoticias.value = res.noticias.sortedByDescending { it.id }
                _desdeCache.value = res.desdeCache
            }
            _cargando.value = false
        }
    }

    fun toggleTemaInteres(tema: String) {
        viewModelScope.launch {
            userPreferences.togglePreferredTopic(tema)
        }
    }

    fun toggleGuardarNoticia(noticiaId: Int) {
        viewModelScope.launch {
            userPreferences.toggleSavedNews(noticiaId)
        }
    }

    fun toggleNotificaciones(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(enabled)
        }
    }

    class Factory(
        private val noticiasRepository: NoticiasRepository,
        private val proyectosRepository: ProyectosRepository,
        private val indicadoresRepository: IndicadoresRepository,
        private val userPreferences: UserPreferences
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(InicioViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return InicioViewModel(
                noticiasRepository = noticiasRepository,
                proyectosRepository = proyectosRepository,
                indicadoresRepository = indicadoresRepository,
                userPreferences = userPreferences
            ) as T
        }
    }
}
