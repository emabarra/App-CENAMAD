package com.example.movilesprueba.model

data class Proyecto(
    val id: String,
    val nombre: String,
    val ejeNumero: String,
    val ejeTitulo: String,
    val estado: String,
    val progreso: Float,
    val responsable: String,
    val ubicacion: String,
    val resumen: String,
    val ultimoHito: String,
    val actualizadoHace: String,
    val temaRelacionado: String
)
