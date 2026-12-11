package com.example.movilesprueba.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movilesprueba.di.AppContainer
import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.ui.components.CenamadCard
import com.example.movilesprueba.ui.components.StatusBanner
import com.example.movilesprueba.ui.components.TopBarColor
import com.example.movilesprueba.ui.components.TopicPill
import com.example.movilesprueba.ui.theme.AlertRed
import com.example.movilesprueba.ui.theme.AmberContainer
import com.example.movilesprueba.ui.theme.AmberHighlight
import com.example.movilesprueba.ui.theme.CenamadCyan
import com.example.movilesprueba.ui.theme.CenamadCyanContainer
import com.example.movilesprueba.ui.theme.CenamadCyanDark
import com.example.movilesprueba.ui.theme.ForestGreen
import com.example.movilesprueba.ui.theme.ForestGreenContainer
import com.example.movilesprueba.ui.theme.SurfaceBackground
import com.example.movilesprueba.ui.theme.SurfaceSubtle
import com.example.movilesprueba.ui.theme.TextMuted
import com.example.movilesprueba.ui.theme.TextPrimary
import com.example.movilesprueba.ui.theme.TextSecondary
import com.example.movilesprueba.utils.mostrarNotificacionNovedadCenamad
import com.example.movilesprueba.viewmodel.GestionNoticiasViewModel
import com.example.movilesprueba.viewmodel.IntranetViewModel
import com.example.movilesprueba.viewmodel.NoticiasViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun GestionNoticiasScreenPreview() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CENAMAD",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menú",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TopBarColor)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            GestionNoticiasContent(
                isLoggedIn = true,
                onIrALogin = {},
                viewModel = viewModel(
                    factory = GestionNoticiasViewModel.Factory(
                        AppContainer.getNoticiasRepository(LocalContext.current)
                    )
                )
            )
        }
    }
}

@Composable
fun GestionNoticiasScreen(
    intranetViewModel: IntranetViewModel = viewModel(),
    gestionViewModel: GestionNoticiasViewModel = viewModel(
        factory = GestionNoticiasViewModel.Factory(
            AppContainer.getNoticiasRepository(LocalContext.current)
        )
    ),
    onNavigateToIntranet: () -> Unit = {},
    onVerNoticia: ((Int) -> Unit)? = null
) {
    val isLoggedIn by intranetViewModel.isLoggedIn.collectAsState()

    GestionNoticiasContent(
        isLoggedIn = isLoggedIn,
        onIrALogin = onNavigateToIntranet,
        onVerNoticia = onVerNoticia,
        viewModel = gestionViewModel
    )
}

@Composable
fun GestionNoticiasContent(
    isLoggedIn: Boolean,
    onIrALogin: () -> Unit,
    onVerNoticia: ((Int) -> Unit)? = null,
    viewModel: GestionNoticiasViewModel
) {
    val context = LocalContext.current
    val noticias by viewModel.noticias.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val desdeCache by viewModel.desdeCache.collectAsState()
    val noticiaEdicion by viewModel.noticiaEdicion.collectAsState()
    val mostrarFormulario by viewModel.mostrarFormulario.collectAsState()
    val noticiaAEliminar by viewModel.noticiaAEliminar.collectAsState()
    val mensajeFeedback by viewModel.mensajeFeedback.collectAsState()
    val ultimaPublicada by viewModel.ultimaNoticiaPublicada.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var notificarAlPublicar by remember { mutableStateOf(false) }

    LaunchedEffect(mensajeFeedback) {
        val msg = mensajeFeedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.limpiarMensaje()
        }
    }

    LaunchedEffect(ultimaPublicada) {
        val nueva = ultimaPublicada
        if (nueva != null && notificarAlPublicar) {
            mostrarNotificacionNovedadCenamad(
                context = context,
                titulo = "Nueva noticia CENAMAD: ${nueva.categoria ?: "Actualidad"}",
                detalle = nueva.titulo ?: "Nuevo artículo disponible"
            )
            notificarAlPublicar = false
            viewModel.limpiarUltimaPublicada()
        } else if (nueva != null) {
            viewModel.limpiarUltimaPublicada()
        }
    }

    if (!isLoggedIn) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Acceso Denegado",
                tint = CenamadCyan,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Acceso Restringido",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Debes iniciar sesión en la Intranet para crear, editar o eliminar noticias en Xano.",
                fontSize = 14.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onIrALogin,
                colors = ButtonDefaults.buttonColors(containerColor = CenamadCyan),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Ir a Iniciar Sesión", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gestión de Noticias",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "CRUD conectado a Xano (GET / POST / PUT / DELETE)",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.cargarNoticias() }) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Sincronizar con Xano",
                                    tint = CenamadCyanDark
                                )
                            }
                            Button(
                                onClick = { viewModel.abrirCrear() },
                                colors = ButtonDefaults.buttonColors(containerColor = CenamadCyan),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Nueva", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (cargando) {
                    item {
                        LinearProgressIndicator(
                            color = CenamadCyan,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    StatusBanner(
                        icon = if (desdeCache) Icons.Outlined.CloudOff else Icons.Outlined.CloudDone,
                        title = if (desdeCache) {
                            "Modo offline · ${noticias.size} noticias locales"
                        } else {
                            "En línea con Xano · ${noticias.size} noticias"
                        },
                        subtitle = "Las publicaciones, ediciones y eliminaciones actualizan Inicio y Noticias al instante.",
                        containerColor = if (desdeCache) AmberContainer else ForestGreenContainer,
                        accentColor = if (desdeCache) AmberHighlight else ForestGreen
                    )
                }

                if (noticias.isEmpty() && !cargando) {
                    item {
                        CenamadCard {
                            Text(
                                text = "No hay noticias registradas aún.",
                                fontSize = 14.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(noticias, key = { it.id }) { noticia ->
                        NoticiaGestionItem(
                            noticia = noticia,
                            onVer = onVerNoticia?.let { cb -> { cb(noticia.id) } },
                            onEditar = { viewModel.abrirEditar(noticia) },
                            onEliminar = { viewModel.solicitarEliminar(noticia) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(64.dp)) }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }

        if (mostrarFormulario) {
            FormularioNoticiaDialog(
                noticiaExistente = noticiaEdicion,
                onGuardar = { titulo, cat, fecha, desc, cont, notificar ->
                    notificarAlPublicar = notificar
                    viewModel.guardarNoticia(
                        titulo = titulo,
                        categoria = cat,
                        descripcion = desc,
                        contenido = cont,
                        fecha = fecha
                    )
                },
                onCerrar = { viewModel.cerrarFormulario() }
            )
        }

        if (noticiaAEliminar != null) {
            val target = noticiaAEliminar!!
            AlertDialog(
                onDismissRequest = { viewModel.cancelarEliminar() },
                title = {
                    Text(
                        text = "Eliminar noticia #${target.id}",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                text = {
                    Text(
                        text = "¿Seguro que deseas eliminar \"${target.titulo ?: "esta noticia"}\" del servidor Xano?",
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.confirmarEliminar() },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                    ) {
                        Text("Eliminar", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.cancelarEliminar() }) {
                        Text("Cancelar", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
fun NoticiaGestionItem(
    noticia: Noticia,
    onVer: (() -> Unit)? = null,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    CenamadCard(onClick = onVer) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    TopicPill(text = noticia.categoria?.takeIf { it.isNotBlank() } ?: "General")
                    Text(
                        text = "#${noticia.id}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Row {
                    if (onVer != null) {
                        IconButton(onClick = onVer) {
                            Icon(
                                Icons.Outlined.Visibility,
                                contentDescription = "Ver detalle",
                                tint = TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = CenamadCyanDark)
                    }
                    IconButton(onClick = onEliminar) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = AlertRed)
                    }
                }
            }

            Text(
                text = noticia.titulo ?: "Sin título",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = noticia.descripcion ?: "",
                fontSize = 13.sp,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Fecha: ${noticia.fecha ?: ""}",
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Text(
                    text = "${noticia.tiempoLecturaMinutos()} min lectura",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormularioNoticiaDialog(
    noticiaExistente: Noticia?,
    onGuardar: (String, String, String, String, String, Boolean) -> Unit,
    onCerrar: () -> Unit
) {
    val fechaHoy = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var haEditado by remember(noticiaExistente?.id) { mutableStateOf(false) }

    var titulo by remember(noticiaExistente?.id) { mutableStateOf(noticiaExistente?.titulo ?: "") }
    var categoria by remember(noticiaExistente?.id) {
        mutableStateOf(noticiaExistente?.categoria?.ifBlank { "Construcción en Madera" } ?: "Construcción en Madera")
    }
    var fecha by remember(noticiaExistente?.id) {
        mutableStateOf(noticiaExistente?.fecha?.ifBlank { fechaHoy } ?: fechaHoy)
    }
    var descripcion by remember(noticiaExistente?.id) { mutableStateOf(noticiaExistente?.descripcion ?: "") }
    var contenido by remember(noticiaExistente?.id) { mutableStateOf(noticiaExistente?.contenidoCompleto ?: "") }
    var enviarAlerta by remember(noticiaExistente?.id) { mutableStateOf(noticiaExistente == null) }

    // Si GET /noticia/{id} trae datos actualizados antes de que el usuario edite, los sincroniza
    LaunchedEffect(noticiaExistente) {
        if (!haEditado && noticiaExistente != null) {
            titulo = noticiaExistente.titulo ?: ""
            categoria = noticiaExistente.categoria?.ifBlank { "General" } ?: "General"
            fecha = noticiaExistente.fecha?.ifBlank { fechaHoy } ?: fechaHoy
            descripcion = noticiaExistente.descripcion ?: ""
            contenido = noticiaExistente.contenidoCompleto ?: ""
        }
    }

    val previewNoticia = Noticia(
        categoria = categoria,
        fecha = fecha,
        titulo = titulo,
        descripcion = descripcion,
        contenidoCompleto = contenido
    )
    val sugerencias = NoticiasViewModel.TEMAS_DISPONIBLES + "General"

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                text = if (noticiaExistente == null) {
                    "Nueva Noticia (POST)"
                } else {
                    "Editar Noticia #${noticiaExistente.id}"
                },
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it; haEditado = true },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Categoría rápida",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    sugerencias.forEach { sugerencia ->
                        val selected = categoria.equals(sugerencia, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { categoria = sugerencia; haEditado = true },
                            label = { Text(sugerencia, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CenamadCyanContainer,
                                selectedLabelColor = CenamadCyanDark
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = categoria,
                    onValueChange = { categoria = it; haEditado = true },
                    label = { Text("Categoría") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it; haEditado = true },
                    label = { Text("Fecha (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it; haEditado = true },
                    label = { Text("Resumen / Bajada") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                OutlinedTextField(
                    value = contenido,
                    onValueChange = { contenido = it; haEditado = true },
                    label = { Text("Contenido completo") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceSubtle, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Vista previa móvil: ${previewNoticia.ejeTematicoSugerido()} · ${previewNoticia.tiempoLecturaMinutos()} min lectura",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = CenamadCyanDark
                    )
                }

                if (noticiaExistente == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = enviarAlerta,
                            onCheckedChange = { enviarAlerta = it },
                            colors = CheckboxDefaults.colors(checkedColor = CenamadCyan)
                        )
                        Text(
                            text = "Enviar notificación de novedad al publicar",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(titulo, categoria, fecha, descripcion, contenido, enviarAlerta) },
                enabled = titulo.isNotBlank() && descripcion.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CenamadCyan)
            ) {
                Text(if (noticiaExistente == null) "Publicar" else "Guardar cambios", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
