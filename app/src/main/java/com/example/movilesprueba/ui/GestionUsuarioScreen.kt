package com.example.movilesprueba.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movilesprueba.model.Usuario
import com.example.movilesprueba.remote.RetrofitInstance
import com.example.movilesprueba.repository.UsuarioRepositoryImpl
import com.example.movilesprueba.ui.components.TopBarColor
import com.example.movilesprueba.viewmodel.IntranetViewModel
import com.example.movilesprueba.viewmodel.UsuarioViewModel
import com.example.movilesprueba.viewmodel.UsuariosUiState

@Composable
fun GestionUsuariosScreen(
    intranetViewModel: IntranetViewModel = viewModel(),
    usuarioViewModel: UsuarioViewModel = viewModel(
        factory = UsuarioViewModel.Factory(
            UsuarioRepositoryImpl(RetrofitInstance.crearApi())
        )
    ),
    onNavigateToIntranet: () -> Unit = {}
) {
    val isAdmin by intranetViewModel.isAdmin.collectAsState()

    GestionUsuariosContent(
        isLoggedIn = isAdmin,
        onIrALogin = onNavigateToIntranet,
        viewModel = usuarioViewModel
    )
}

@Composable
fun GestionUsuariosContent(
    isLoggedIn: Boolean,
    onIrALogin: () -> Unit,
    viewModel: UsuarioViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    val estado by viewModel.estado.collectAsState()
    val guardando by viewModel.guardando.collectAsState()
    val mensajeOperacion by viewModel.mensajeOperacion.collectAsState()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var usuarioEdicion by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(mensajeOperacion) {
        mensajeOperacion?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        if (!isLoggedIn) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Acceso Denegado",
                    tint = TopBarColor,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Acceso Restringido",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Debes iniciar sesión en la Intranet para administrar los usuarios.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onIrALogin,
                    colors = ButtonDefaults.buttonColors(containerColor = TopBarColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Ir a Iniciar Sesión", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gestión de Usuarios",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { viewModel.obtenerUsuarios() },
                            enabled = !guardando
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualizar lista",
                                tint = TopBarColor
                            )
                        }

                        Button(
                            onClick = {
                                usuarioEdicion = null
                                mostrarFormulario = true
                            },
                            enabled = !guardando,
                            colors = ButtonDefaults.buttonColors(containerColor = TopBarColor),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nuevo", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                when (val uiState = estado) {
                    is UsuariosUiState.Cargando -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = TopBarColor)
                        }
                    }

                    is UsuariosUiState.Error -> {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = uiState.mensaje,
                                    fontSize = 14.sp,
                                    color = Color(0xFFDC2626)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { viewModel.obtenerUsuarios() },
                                    colors = ButtonDefaults.buttonColors(containerColor = TopBarColor)
                                ) {
                                    Text("Reintentar", color = Color.White)
                                }
                            }
                        }
                    }

                    is UsuariosUiState.Exito -> {
                        if (uiState.usuarios.isEmpty()) {
                            Text(
                                text = "No hay usuarios registrados en Xano.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 16.dp)
                            )
                        } else {
                            uiState.usuarios.forEach { usuario ->
                                UsuarioGestionItem(
                                    usuario = usuario,
                                    enabled = !guardando,
                                    onEditar = {
                                        // Consulta GET /usuario/{usuario_id} antes de abrir el formulario
                                        viewModel.obtenerUsuarioPorId(usuario.id) { detalle ->
                                            usuarioEdicion = detalle ?: usuario
                                            mostrarFormulario = true
                                        }
                                    },
                                    onEliminar = { viewModel.eliminarUsuario(usuario.id) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            if (mostrarFormulario) {
                FormularioUsuarioDialog(
                    usuarioExistente = usuarioEdicion,
                    guardando = guardando,
                    onGuardar = { nombre, correo, contrasena ->
                        val actual = usuarioEdicion
                        if (actual != null) {
                            viewModel.editarUsuario(
                                id = actual.id,
                                nombreCompleto = nombre,
                                correoElectronico = correo,
                                contrasena = contrasena.ifBlank { null },
                                usarPut = false,
                                onExito = {
                                    mostrarFormulario = false
                                    usuarioEdicion = null
                                }
                            )
                        } else {
                            viewModel.crearUsuario(
                                nombreCompleto = nombre,
                                correoElectronico = correo,
                                contrasena = contrasena,
                                onExito = {
                                    mostrarFormulario = false
                                }
                            )
                        }
                    },
                    onCerrar = {
                        mostrarFormulario = false
                        usuarioEdicion = null
                    }
                )
            }
        }
    }
}

@Composable
fun UsuarioGestionItem(
    usuario: Usuario,
    enabled: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE8F7FC), shape = RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ID #${usuario.id}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TopBarColor
                    )
                }

                Row {
                    IconButton(onClick = onEditar, enabled = enabled) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = Color.Gray
                        )
                    }
                    IconButton(onClick = onEliminar, enabled = enabled) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = Color(0xFFE53935)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = usuario.nombre_completo,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = usuario.correo_electronico,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun FormularioUsuarioDialog(
    usuarioExistente: Usuario?,
    guardando: Boolean,
    onGuardar: (String, String, String) -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by remember(usuarioExistente) {
        mutableStateOf(usuarioExistente?.nombre_completo ?: "")
    }
    var correo by remember(usuarioExistente) {
        mutableStateOf(usuarioExistente?.correo_electronico ?: "")
    }
    var contrasena by remember(usuarioExistente) {
        mutableStateOf("")
    }

    val esEdicion = usuarioExistente != null
    val formularioValido = nombre.isNotBlank() &&
            correo.isNotBlank() &&
            (esEdicion || contrasena.isNotBlank())

    AlertDialog(
        onDismissRequest = { if (!guardando) onCerrar() },
        title = {
            Text(
                text = if (esEdicion) "Editar Usuario #${usuarioExistente?.id}" else "Nuevo Usuario",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = {
                        Text(
                            if (esEdicion) "Nueva contraseña (opcional)" else "Contraseña"
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(nombre, correo, contrasena) },
                enabled = formularioValido && !guardando,
                colors = ButtonDefaults.buttonColors(containerColor = TopBarColor)
            ) {
                Text(if (guardando) "Guardando..." else "Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar, enabled = !guardando) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}