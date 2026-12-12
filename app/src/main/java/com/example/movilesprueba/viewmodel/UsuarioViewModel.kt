package com.example.movilesprueba.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.movilesprueba.model.Usuario
import com.example.movilesprueba.model.UsuarioRequest
import com.example.movilesprueba.repository.UsuarioRepository
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface UsuariosUiState {
    data object Cargando : UsuariosUiState
    data class Exito(val usuarios: List<Usuario>) : UsuariosUiState
    data class Error(val mensaje: String) : UsuariosUiState
}

class UsuarioViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<UsuariosUiState>(UsuariosUiState.Cargando)
    val estado: StateFlow<UsuariosUiState> = _estado.asStateFlow()

    private val _usuarioDetalle = MutableStateFlow<Usuario?>(null)
    val usuarioDetalle: StateFlow<Usuario?> = _usuarioDetalle.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    private val _mensajeOperacion = MutableStateFlow<String?>(null)
    val mensajeOperacion: StateFlow<String?> = _mensajeOperacion.asStateFlow()

    private var cargaJob: Job? = null

    init {
        obtenerUsuarios()
    }

    fun limpiarMensaje() {
        _mensajeOperacion.value = null
    }

    fun limpiarUsuarioDetalle() {
        _usuarioDetalle.value = null
    }

    // GET /usuario
    fun obtenerUsuarios() {
        if (cargaJob?.isActive == true) return
        _estado.value = UsuariosUiState.Cargando
        cargaJob = viewModelScope.launch {
            repository.obtenerUsuarios()
                .onSuccess { lista ->
                    _estado.value = UsuariosUiState.Exito(lista)
                }
                .onFailure { error ->
                    _estado.value = UsuariosUiState.Error(formatearError(error))
                }
        }
    }

    // GET /usuario/{usuario_id}
    fun obtenerUsuarioPorId(id: Int, onResultado: ((Usuario?) -> Unit)? = null) {
        viewModelScope.launch {
            repository.obtenerUsuarioPorId(id)
                .onSuccess { usuario ->
                    _usuarioDetalle.value = usuario
                    onResultado?.invoke(usuario)
                }
                .onFailure { error ->
                    _mensajeOperacion.value = formatearError(error)
                    onResultado?.invoke(null)
                }
        }
    }

    // POST /usuario
    fun crearUsuario(
        nombreCompleto: String,
        correoElectronico: String,
        contrasena: String,
        onExito: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _guardando.value = true
            _mensajeOperacion.value = null
            val request = UsuarioRequest(
                nombre_completo = nombreCompleto.trim(),
                correo_electronico = correoElectronico.trim(),
                contrasena = contrasena
            )
            repository.crearUsuario(request)
                .onSuccess {
                    _guardando.value = false
                    _mensajeOperacion.value = "Usuario creado correctamente."
                    obtenerUsuarios()
                    onExito?.invoke()
                }
                .onFailure { error ->
                    _guardando.value = false
                    _mensajeOperacion.value = formatearError(error)
                }
        }
    }

    // PATCH o PUT /usuario/{usuario_id}
    fun editarUsuario(
        id: Int,
        nombreCompleto: String,
        correoElectronico: String,
        contrasena: String? = null,
        usarPut: Boolean = false,
        onExito: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _guardando.value = true
            _mensajeOperacion.value = null

            val resultado = if (usarPut) {
                val request = UsuarioRequest(
                    nombre_completo = nombreCompleto.trim(),
                    correo_electronico = correoElectronico.trim(),
                    contrasena = contrasena?.takeIf { it.isNotBlank() }
                )
                repository.reemplazarUsuario(id, request)
            } else {
                val campos = mutableMapOf<String, Any>(
                    "nombre_completo" to nombreCompleto.trim(),
                    "correo_electronico" to correoElectronico.trim()
                )
                if (!contrasena.isNullOrBlank()) {
                    campos["contrasena"] = contrasena
                }
                repository.actualizarUsuarioParcial(id, campos)
            }

            resultado
                .onSuccess { usuarioActualizado ->
                    _guardando.value = false
                    _usuarioDetalle.value = usuarioActualizado
                    _mensajeOperacion.value = "Usuario actualizado correctamente."
                    obtenerUsuarios()
                    onExito?.invoke()
                }
                .onFailure { error ->
                    _guardando.value = false
                    _mensajeOperacion.value = formatearError(error)
                }
        }
    }

    // DELETE /usuario/{usuario_id}
    fun eliminarUsuario(id: Int) {
        viewModelScope.launch {
            _guardando.value = true
            _mensajeOperacion.value = null
            repository.eliminarUsuario(id)
                .onSuccess { response ->
                    _guardando.value = false
                    if (response.isSuccessful) {
                        _mensajeOperacion.value = "Usuario eliminado."
                        obtenerUsuarios()
                    } else {
                        _mensajeOperacion.value = "No se pudo eliminar (código ${response.code()})."
                    }
                }
                .onFailure { error ->
                    _guardando.value = false
                    _mensajeOperacion.value = formatearError(error)
                }
        }
    }

    private fun formatearError(error: Throwable): String = when (error) {
        is IOException -> "Sin conexión o tiempo de espera agotado."
        is HttpException -> "Error del servidor (${error.code()})."
        else -> error.message ?: "Ocurrió un error inesperado."
    }

    class Factory(private val repository: UsuarioRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(UsuarioViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return UsuarioViewModel(repository) as T
        }
    }
}