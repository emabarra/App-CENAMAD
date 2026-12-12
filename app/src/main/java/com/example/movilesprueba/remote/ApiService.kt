package com.example.movilesprueba.remote

import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.NoticiaRequest
import com.example.movilesprueba.model.Usuario
import com.example.movilesprueba.model.UsuarioRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("noticia")
    suspend fun obtenerNoticias(): List<Noticia>

    @GET("noticia/{noticia_id}")
    suspend fun obtenerNoticiaPorId(@Path("noticia_id") id: Int): Noticia

    @POST("noticia")
    suspend fun crearNoticia(@Body request: NoticiaRequest): Noticia

    @PUT("noticia/{noticia_id}")
    suspend fun actualizarNoticia(
        @Path("noticia_id") id: Int,
        @Body request: NoticiaRequest
    ): Noticia

    @DELETE("noticia/{noticia_id}")
    suspend fun eliminarNoticia(@Path("noticia_id") id: Int): Response<Unit>

    @GET("usuario")
    suspend fun obtenerUsuarios(): List<Usuario>

    @POST("usuario")
    suspend fun crearUsuario(@Body request: UsuarioRequest): Usuario

    @GET("usuario/{usuario_id}")
    suspend fun obtenerUsuarioPorId(@Path("usuario_id") id: Int): Usuario

    @PATCH("usuario/{usuario_id}")
    suspend fun actualizarUsuarioParcial(
        @Path("usuario_id") id: Int,
        @Body request: Map<String, @JvmSuppressWildcards Any>
    ): Usuario

    @PUT("usuario/{usuario_id}")
    suspend fun reemplazarUsuario(
        @Path("usuario_id") id: Int,
        @Body request: UsuarioRequest
    ): Usuario

    @DELETE("usuario/{usuario_id}")
    suspend fun eliminarUsuario(@Path("usuario_id") id: Int): Response<Unit>
}
