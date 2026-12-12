package com.example.movilesprueba.repository

import com.example.movilesprueba.model.Usuario
import com.example.movilesprueba.model.UsuarioRequest
import retrofit2.Response

interface UsuarioRepository {
    suspend fun obtenerUsuarios(): Result<List<Usuario>>
    suspend fun crearUsuario(request: UsuarioRequest): Result<Usuario>
    suspend fun obtenerUsuarioPorId(id: Int): Result<Usuario>
    suspend fun actualizarUsuarioParcial(id: Int, campos: Map<String, Any>): Result<Usuario>
    suspend fun reemplazarUsuario(id: Int, request: UsuarioRequest): Result<Usuario>
    suspend fun eliminarUsuario(id: Int): Result<Response<Unit>>
}