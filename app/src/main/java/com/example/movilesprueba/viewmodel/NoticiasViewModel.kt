package com.example.movilesprueba.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.movilesprueba.data.preferences.UserPreferences
import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.repository.NoticiasRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class OrdenNoticias(val etiqueta: String) {
    MAS_RECIENTES("Más recientes"),
    MAS_ANTIGUAS("Más antiguas"),
    LECTURA_RAPIDA("Lectura rápida")
}

sealed interface NoticiasUiState {
    data object Cargando : NoticiasUiState
    data class Exito(val noticias: List<Noticia>) : NoticiasUiState
    data object Error : NoticiasUiState
}

class NoticiasViewModel(
    private val repository: NoticiasRepository,
    private val userPreferences: UserPreferences? = null
) : ViewModel() {

    companion object {
        val TEMAS_DISPONIBLES = listOf(
            "Construcción en Madera",
            "Sustentabilidad Forestal",
            "Bioproductos",
            "Eventos y Talleres",
            "Biblioteca y Recursos"
        )
        const val FILTRO_TODAS = "Todas"
        const val FILTRO_PARA_TI = "Para ti"
        const val FILTRO_GUARDADAS = "Guardadas"
    }

    private val _estado = MutableStateFlow<NoticiasUiState>(NoticiasUiState.Cargando)
    val estado: StateFlow<NoticiasUiState> = _estado.asStateFlow()

    private val _desdeCache = MutableStateFlow(false)
    val desdeCache: StateFlow<Boolean> = _desdeCache.asStateFlow()

    private val _noticiaSeleccionada = MutableStateFlow<Noticia?>(null)
    val noticiaSeleccionada: StateFlow<Noticia?> = _noticiaSeleccionada.asStateFlow()

    private val _cargandoDetalle = MutableStateFlow(false)
    val cargandoDetalle: StateFlow<Boolean> = _cargandoDetalle.asStateFlow()

    private val _detalleDesdeCache = MutableStateFlow(false)
    val detalleDesdeCache: StateFlow<Boolean> = _detalleDesdeCache.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(FILTRO_TODAS)
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _sortOrder = MutableStateFlow(OrdenNoticias.MAS_RECIENTES)
    val sortOrder: StateFlow<OrdenNoticias> = _sortOrder.asStateFlow()

    private val _soloNoLeidas = MutableStateFlow(false)
    val soloNoLeidas: StateFlow<Boolean> = _soloNoLeidas.asStateFlow()

    private val _savedNewsIds = MutableStateFlow<Set<Int>>(emptySet())
    val savedNewsIds: StateFlow<Set<Int>> = _savedNewsIds.asStateFlow()

    private val _readNewsIds = MutableStateFlow<Set<Int>>(emptySet())
    val readNewsIds: StateFlow<Set<Int>> = _readNewsIds.asStateFlow()

    private val _preferredTopics = MutableStateFlow(UserPreferences.DEFAULT_TOPICS)
    val preferredTopics: StateFlow<Set<String>> = _preferredTopics.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private var carga: Job? = null
    private var cargaDetalle: Job? = null

    val categoriasDisponibles: StateFlow<List<String>> = _estado
        .combine(_savedNewsIds) { uiState, _ ->
            val lista = (uiState as? NoticiasUiState.Exito)?.noticias.orEmpty()
            val categorias = lista
                .mapNotNull { it.categoria?.trim() }
                .filter { it.isNotBlank() }
                .distinct()
            listOf(FILTRO_TODAS, FILTRO_PARA_TI, FILTRO_GUARDADAS) + categorias
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, listOf(FILTRO_TODAS, FILTRO_PARA_TI, FILTRO_GUARDADAS))

    val noticiasDestacadas: StateFlow<List<Noticia>> = _estado
        .combine(_preferredTopics) { uiState, topics ->
            val lista = (uiState as? NoticiasUiState.Exito)?.noticias.orEmpty()
            val afines = lista.filter { topics.contains(it.ejeTematicoSugerido()) }
            val resto = lista.filterNot { afines.contains(it) }
            (afines + resto).take(4)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val noticiasFiltradas: StateFlow<List<Noticia>> = combine(
        _estado,
        _searchQuery,
        _selectedFilter,
        _sortOrder,
        _soloNoLeidas,
        _savedNewsIds,
        _readNewsIds,
        _preferredTopics
    ) { values ->
        val uiState = values[0] as NoticiasUiState
        val query = (values[1] as String).trim().lowercase()
        val filter = values[2] as String
        val order = values[3] as OrdenNoticias
        val onlyUnread = values[4] as Boolean
        @Suppress("UNCHECKED_CAST")
        val savedIds = values[5] as Set<Int>
        @Suppress("UNCHECKED_CAST")
        val readIds = values[6] as Set<Int>
        @Suppress("UNCHECKED_CAST")
        val topics = values[7] as Set<String>

        val base = (uiState as? NoticiasUiState.Exito)?.noticias.orEmpty()

        val filtradas = base.filter { noticia ->
            val coincideBusqueda = if (query.isEmpty()) {
                true
            } else {
                val querySinGato = query.removePrefix("#")
                noticia.id.toString() == querySinGato ||
                    listOfNotNull(
                        noticia.titulo,
                        noticia.descripcion,
                        noticia.categoria,
                        noticia.contenidoCompleto,
                        noticia.ejeTematicoSugerido()
                    ).any { it.lowercase().contains(query) }
            }

            val coincideFiltro = when (filter) {
                FILTRO_TODAS -> true
                FILTRO_PARA_TI -> topics.isEmpty() || topics.contains(noticia.ejeTematicoSugerido())
                FILTRO_GUARDADAS -> savedIds.contains(noticia.id)
                else -> noticia.categoria.equals(filter, ignoreCase = true)
            }

            val coincideLectura = !onlyUnread || !readIds.contains(noticia.id)

            coincideBusqueda && coincideFiltro && coincideLectura
        }

        when (order) {
            OrdenNoticias.MAS_RECIENTES -> filtradas.sortedByDescending { it.id }
            OrdenNoticias.MAS_ANTIGUAS -> filtradas.sortedBy { it.id }
            OrdenNoticias.LECTURA_RAPIDA -> filtradas.sortedBy { it.tiempoLecturaMinutos() }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        observarPreferencias()
        observarCambiosRepositorio()
        cargarNoticias()
    }

    private fun observarPreferencias() {
        val prefs = userPreferences ?: return
        viewModelScope.launch {
            prefs.savedNewsIds.collect { _savedNewsIds.value = it }
        }
        viewModelScope.launch {
            prefs.readNewsIds.collect { _readNewsIds.value = it }
        }
        viewModelScope.launch {
            prefs.preferredTopics.collect { _preferredTopics.value = it }
        }
        viewModelScope.launch {
            prefs.notificationsEnabled.collect { _notificationsEnabled.value = it }
        }
    }

    private fun observarCambiosRepositorio() {
        viewModelScope.launch {
            repository.cambios.collect {
                cargarNoticias()
            }
        }
    }

    fun cargarNoticias() {
        if (carga?.isActive == true) return
        if (_estado.value !is NoticiasUiState.Exito) {
            _estado.value = NoticiasUiState.Cargando
        }
        carga = viewModelScope.launch {
            try {
                val resultado = repository.obtenerNoticiasConEstado()
                _desdeCache.value = resultado.desdeCache
                _estado.value = NoticiasUiState.Exito(resultado.noticias)

                val seleccionada = _noticiaSeleccionada.value
                if (seleccionada != null) {
                    val actualizada = resultado.noticias.find { it.id == seleccionada.id }
                    if (actualizada != null) {
                        _noticiaSeleccionada.value = actualizada
                    } else {
                        _noticiaSeleccionada.value = null
                    }
                }
            } catch (_: IOException) {
                _estado.value = NoticiasUiState.Error
            } catch (_: HttpException) {
                _estado.value = NoticiasUiState.Error
            }
        }
    }

    fun seleccionarNoticia(noticia: Noticia) {
        _noticiaSeleccionada.value = noticia
        _detalleDesdeCache.value = _desdeCache.value
        viewModelScope.launch {
            userPreferences?.markNewsAsRead(noticia.id)
        }
        if (noticia.id > 0) {
            refrescarDetalle(noticia.id)
        }
    }

    fun seleccionarNoticiaPorId(id: Int) {
        val lista = (_estado.value as? NoticiasUiState.Exito)?.noticias.orEmpty()
        val existente = lista.find { it.id == id }
        if (existente != null) {
            seleccionarNoticia(existente)
        } else {
            refrescarDetalle(id)
        }
    }

    fun refrescarDetalleActual() {
        val id = _noticiaSeleccionada.value?.id ?: return
        refrescarDetalle(id)
    }

    private fun refrescarDetalle(id: Int) {
        cargaDetalle?.cancel()
        cargaDetalle = viewModelScope.launch {
            _cargandoDetalle.value = true
            runCatching {
                repository.obtenerNoticiaPorId(id)
            }.onSuccess { res ->
                _noticiaSeleccionada.value = res.noticia
                _detalleDesdeCache.value = res.desdeCache
                userPreferences?.markNewsAsRead(res.noticia.id)
            }
            _cargandoDetalle.value = false
        }
    }

    fun limpiarSeleccion() {
        cargaDetalle?.cancel()
        _cargandoDetalle.value = false
        _noticiaSeleccionada.value = null
    }

    fun actualizarBusqueda(query: String) {
        _searchQuery.value = query
    }

    fun seleccionarFiltro(filtro: String) {
        _selectedFilter.value = filtro
    }

    fun cambiarOrden(orden: OrdenNoticias) {
        _sortOrder.value = orden
    }

    fun toggleSoloNoLeidas() {
        _soloNoLeidas.value = !_soloNoLeidas.value
    }

    fun toggleGuardarNoticia(noticiaId: Int) {
        viewModelScope.launch {
            if (userPreferences != null) {
                userPreferences.toggleSavedNews(noticiaId)
            } else {
                val actual = _savedNewsIds.value.toMutableSet()
                if (!actual.add(noticiaId)) actual.remove(noticiaId)
                _savedNewsIds.value = actual
            }
        }
    }

    fun toggleTemaInteres(tema: String) {
        viewModelScope.launch {
            if (userPreferences != null) {
                userPreferences.togglePreferredTopic(tema)
            } else {
                val actual = _preferredTopics.value.toMutableSet()
                if (!actual.add(tema)) actual.remove(tema)
                _preferredTopics.value = actual
            }
        }
    }

    fun setNotificacionesActivas(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences?.setNotificationsEnabled(enabled)
            _notificationsEnabled.value = enabled
        }
    }

    fun obtenerRelacionadas(noticia: Noticia): List<Noticia> {
        val lista = (_estado.value as? NoticiasUiState.Exito)?.noticias.orEmpty()
        return lista
            .filter { it.id != noticia.id }
            .sortedByDescending {
                (if (it.ejeTematicoSugerido() == noticia.ejeTematicoSugerido()) 2 else 0) +
                    (if (it.categoria == noticia.categoria) 1 else 0)
            }
            .take(3)
    }

    class Factory(
        private val repository: NoticiasRepository,
        private val userPreferences: UserPreferences? = null
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(NoticiasViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return NoticiasViewModel(repository, userPreferences) as T
        }
    }
}
