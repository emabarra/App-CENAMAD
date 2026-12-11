package com.example.movilesprueba.model

import com.google.gson.annotations.SerializedName
import kotlin.math.max

data class Noticia(
    val id: Int = 0,
    val categoria: String? = "",
    val fecha: String? = "",
    val titulo: String? = "",
    val descripcion: String? = "",
    @SerializedName("contenido_completo")
    val contenidoCompleto: String? = ""
) {
    /** Calcula el tiempo estimado de lectura en minutos a ~180 palabras/minuto. */
    fun tiempoLecturaMinutos(): Int {
        val texto = listOfNotNull(titulo, descripcion, contenidoCompleto)
            .joinToString(" ")
            .trim()
        if (texto.isEmpty()) return 1
        val palabras = texto.split(Regex("\\s+")).count { it.isNotBlank() }
        return max(1, (palabras + 179) / 180)
    }

    /** Asocia la noticia a un eje o tema de interés de CENAMAD para filtrado personalizado. */
    fun ejeTematicoSugerido(): String {
        val contenido = listOfNotNull(categoria, titulo, descripcion, contenidoCompleto)
            .joinToString(" ")
            .lowercase()

        return when {
            contenido.contains("construcci") || contenido.contains("mass timber") ||
                contenido.contains("edificio") || contenido.contains("altura") ->
                "Construcción en Madera"

            contenido.contains("bosque") || contenido.contains("forestal") ||
                contenido.contains("sustentab") || contenido.contains("carbono") ||
                contenido.contains("incendio") ->
                "Sustentabilidad Forestal"

            contenido.contains("bioproduct") || contenido.contains("residuo") ||
                contenido.contains("aserr") || contenido.contains("celulosa") ||
                contenido.contains("valor agregado") ->
                "Bioproductos"

            contenido.contains("evento") || contenido.contains("taller") ||
                contenido.contains("charla") || contenido.contains("comunit") ->
                "Eventos y Talleres"

            contenido.contains("biblioteca") || contenido.contains("recurso") ||
                contenido.contains("guía") || contenido.contains("guia") ||
                contenido.contains("documento") ->
                "Biblioteca y Recursos"

            else -> categoria?.takeIf { it.isNotBlank() } ?: "Comunidad CENAMAD"
        }
    }
}

data class NoticiaRequest(
    val categoria: String,
    val fecha: String,
    val titulo: String,
    val descripcion: String,
    @SerializedName("contenido_completo")
    val contenidoCompleto: String
)
