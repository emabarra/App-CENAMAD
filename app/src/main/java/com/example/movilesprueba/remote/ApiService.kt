package com.example.movilesprueba.remote

import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.NoticiaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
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
}
