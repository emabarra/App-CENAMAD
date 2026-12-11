package com.example.movilesprueba.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.movilesprueba.data.preferences.UserPreferences
import com.example.movilesprueba.repository.IndicadorItem
import com.example.movilesprueba.repository.IndicadoresRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IndicadoresViewModel(
    private val repository: IndicadoresRepository,
    private val userPreferences: UserPreferences? = null
) : ViewModel() {

    private val todos = repository.obtenerIndicadores()

    private val _categoriaSeleccionada = MutableStateFlow("Todas")
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    private val _indicadorSeleccionadoId = MutableStateFlow(todos.firstOrNull()?.id ?: "")
    val indicadorSeleccionadoId: StateFlow<String> = _indicadorSeleccionadoId.asStateFlow()

    private val _pinnedIds = MutableStateFlow(UserPreferences.DEFAULT_PINNED_INDICATORS)
    val pinnedIds: StateFlow<Set<String>> = _pinnedIds.asStateFlow()

    val categorias: List<String> = listOf("Todas") + todos.map { it.categoria }.distinct()

    val indicadoresFiltrados: StateFlow<List<IndicadorItem>> = _categoriaSeleccionada
        .combine(MutableStateFlow(todos)) { cat, lista ->
            if (cat == "Todas") lista else lista.filter { it.categoria == cat }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, todos)

    init {
        userPreferences?.let { prefs ->
            viewModelScope.launch {
                prefs.pinnedIndicatorIds.collect { _pinnedIds.value = it }
            }
        }
    }

    fun seleccionarCategoria(categoria: String) {
        _categoriaSeleccionada.value = categoria
        val visibles = if (categoria == "Todas") todos else todos.filter { it.categoria == categoria }
        if (visibles.none { it.id == _indicadorSeleccionadoId.value }) {
            _indicadorSeleccionadoId.value = visibles.firstOrNull()?.id ?: ""
        }
    }

    fun seleccionarIndicador(id: String) {
        _indicadorSeleccionadoId.value = id
    }

    fun togglePinIndicador(id: String) {
        viewModelScope.launch {
            if (userPreferences != null) {
                userPreferences.togglePinnedIndicator(id)
            } else {
                val actual = _pinnedIds.value.toMutableSet()
                if (!actual.add(id)) actual.remove(id)
                _pinnedIds.value = actual
            }
        }
    }

    class Factory(
        private val repository: IndicadoresRepository,
        private val userPreferences: UserPreferences? = null
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(IndicadoresViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return IndicadoresViewModel(repository, userPreferences) as T
        }
    }
}
