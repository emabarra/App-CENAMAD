package com.example.movilesprueba.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.NoticiaRequest
import com.example.movilesprueba.repository.NoticiasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GestionNoticiasViewModel(
    private val repository: NoticiasRepository
) : ViewModel() {

    private val _noticias = MutableStateFlow<List<Noticia>>(emptyList())
    val noticias: StateFlow<List<Noticia>> = _noticias.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _desdeCache = MutableStateFlow(false)
    val desdeCache: StateFlow<Boolean> = _desdeCache.asStateFlow()

    private val _noticiaEdicion = MutableStateFlow<Noticia?>(null)
    val noticiaEdicion: StateFlow<Noticia?> = _noticiaEdicion.asStateFlow()

    private val _mostrarFormulario = MutableStateFlow(false)
    val mostrarFormulario: StateFlow<Boolean> = _mostrarFormulario.asStateFlow()

    private val _noticiaAEliminar = MutableStateFlow<Noticia?>(null)
    val noticiaAEliminar: StateFlow<Noticia?> = _noticiaAEliminar.asStateFlow()

    private val _mensajeFeedback = MutableStateFlow<String?>(null)
    val mensajeFeedback: StateFlow<String?> = _mensajeFeedback.asStateFlow()

    private val _ultimaNoticiaPublicada = MutableStateFlow<Noticia?>(null)
    val ultimaNoticiaPublicada: StateFlow<Noticia?> = _ultimaNoticiaPublicada.asStateFlow()

    init {
        cargarNoticias()
        viewModelScope.launch {
            repository.cambios.collect {
                cargarNoticias()
            }
        }
    }

    fun cargarNoticias() {
        viewModelScope.launch {
            _cargando.value = true
            runCatching {
                repository.obtenerNoticiasConEstado()
            }.onSuccess { resultado ->
                _noticias.value = resultado.noticias.sortedByDescending { it.id }
                _desdeCache.value = resultado.desdeCache
            }.onFailure {
                _mensajeFeedback.value = "No se pudo sincronizar la tabla de noticias."
            }
            _cargando.value = false
        }
    }

    fun abrirCrear() {
        _noticiaEdicion.value = null
        _mostrarFormulario.value = true
    }

    fun abrirEditar(noticia: Noticia) {
        _noticiaEdicion.value = noticia
        _mostrarFormulario.value = true
        // Sincroniza el registro puntual desde GET /noticia/{noticia_id} para editar la versión más reciente
        viewModelScope.launch {
            runCatching {
                repository.obtenerNoticiaPorId(noticia.id)
            }.onSuccess { res ->
                if (_mostrarFormulario.value && _noticiaEdicion.value?.id == noticia.id) {
                    _noticiaEdicion.value = res.noticia
                }
            }
        }
    }

    fun cerrarFormulario() {
        _noticiaEdicion.value = null
        _mostrarFormulario.value = false
    }

    fun solicitarEliminar(noticia: Noticia) {
        _noticiaAEliminar.value = noticia
    }

    fun cancelarEliminar() {
        _noticiaAEliminar.value = null
    }

    fun confirmarEliminar() {
        val objetivo = _noticiaAEliminar.value ?: return
        _noticiaAEliminar.value = null
        eliminarNoticia(objetivo.id)
    }

    fun limpiarMensaje() {
        _mensajeFeedback.value = null
    }

    fun limpiarUltimaPublicada() {
        _ultimaNoticiaPublicada.value = null
    }

    fun guardarNoticia(
        titulo: String,
        categoria: String,
        descripcion: String,
        contenido: String,
        fecha: String = ""
    ) {
        val edicion = _noticiaEdicion.value
        val fechaPorDefecto = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val fechaFormateada = fecha.trim().ifBlank {
            edicion?.fecha?.takeIf { it.isNotBlank() } ?: fechaPorDefecto
        }

        val request = NoticiaRequest(
            categoria = categoria.trim().ifBlank { "General" },
            fecha = fechaFormateada,
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            contenidoCompleto = contenido.trim().ifBlank { descripcion.trim() }
        )

        viewModelScope.launch {
            _cargando.value = true
            val resultado = runCatching {
                if (edicion != null) {
                    repository.actualizarNoticia(edicion.id, request)
                } else {
                    repository.crearNoticia(request)
                }
            }
            resultado.onSuccess { res ->
                _mensajeFeedback.value = res.mensaje
                if (edicion == null) {
                    _ultimaNoticiaPublicada.value = res.noticia
                }
                cerrarFormulario()
                cargarNoticias()
            }.onFailure {
                _mensajeFeedback.value = "Ocurrió un error al guardar la noticia."
            }
            _cargando.value = false
        }
    }

    fun eliminarNoticia(id: Int) {
        viewModelScope.launch {
            _cargando.value = true
            runCatching {
                repository.eliminarNoticia(id)
            }.onSuccess { res ->
                _mensajeFeedback.value = res.mensaje
                cargarNoticias()
            }.onFailure {
                _mensajeFeedback.value = "No se pudo eliminar la noticia."
            }
            _cargando.value = false
        }
    }

    class Factory(private val repository: NoticiasRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(GestionNoticiasViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return GestionNoticiasViewModel(repository) as T
        }
    }
}
