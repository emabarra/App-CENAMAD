package com.example.movilesprueba.repository

import com.example.movilesprueba.model.Usuario
import com.example.movilesprueba.model.UsuarioRequest
import com.example.movilesprueba.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class UsuarioRepositoryImpl(
    private val apiService: ApiService
) : UsuarioRepository {

    override suspend fun obtenerUsuarios(): Result<List<Usuario>> = withContext(Dispatchers.IO) {
        try {
            Result.success(apiService.obtenerUsuarios())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun crearUsuario(request: UsuarioRequest): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            Result.success(apiService.crearUsuario(request))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun obtenerUsuarioPorId(id: Int): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            Result.success(apiService.obtenerUsuarioPorId(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun actualizarUsuarioParcial(
        id: Int,
        campos: Map<String, Any>
    ): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            Result.success(apiService.actualizarUsuarioParcial(id, campos))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun reemplazarUsuario(
        id: Int,
        request: UsuarioRequest
    ): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            Result.success(apiService.reemplazarUsuario(id, request))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun eliminarUsuario(id: Int): Result<Response<Unit>> = withContext(Dispatchers.IO) {
        try {
            Result.success(apiService.eliminarUsuario(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}