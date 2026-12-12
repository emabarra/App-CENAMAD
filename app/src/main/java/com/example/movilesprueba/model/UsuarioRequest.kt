package com.example.movilesprueba.model

data class UsuarioRequest(
    val nombre_completo: String,
    val correo_electronico: String,
    val contrasena: String? = null
)