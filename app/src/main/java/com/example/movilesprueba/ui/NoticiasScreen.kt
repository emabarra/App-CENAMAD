package com.example.movilesprueba.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movilesprueba.R
import com.example.movilesprueba.di.AppContainer
import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.ui.components.CenamadCard
import com.example.movilesprueba.ui.components.SectionHeader
import com.example.movilesprueba.ui.components.StatusBanner
import com.example.movilesprueba.ui.components.TopicPill
import com.example.movilesprueba.ui.theme.AmberContainer
import com.example.movilesprueba.ui.theme.AmberHighlight
import com.example.movilesprueba.ui.theme.BorderSubtle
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
import com.example.movilesprueba.utils.mostrarNotificacionLeerMasTarde
import com.example.movilesprueba.viewmodel.NoticiasUiState
import com.example.movilesprueba.viewmodel.NoticiasViewModel
import com.example.movilesprueba.viewmodel.OrdenNoticias

@Composable
fun NoticiasScreen(
    isLoggedIn: Boolean = false,
    onNuevaNoticia: (() -> Unit)? = null,
    onEditarNoticia: ((Noticia) -> Unit)? = null,
    viewModel: NoticiasViewModel = viewModel(
        factory = NoticiasViewModel.Factory(
            repository = AppContainer.getNoticiasRepository(LocalContext.current),
            userPreferences = AppContainer.getUserPreferences(LocalContext.current)
        )
    )
) {
    val estado by viewModel.estado.collectAsState()
    val noticiaSeleccionada by viewModel.noticiaSeleccionada.collectAsState()
    val cargandoDetalle by viewModel.cargandoDetalle.collectAsState()
    val detalleDesdeCache by viewModel.detalleDesdeCache.collectAsState()
    val desdeCache by viewModel.desdeCache.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val soloNoLeidas by viewModel.soloNoLeidas.collectAsState()
    val savedNewsIds by viewModel.savedNewsIds.collectAsState()
    val readNewsIds by viewModel.readNewsIds.collectAsState()
    val preferredTopics by viewModel.preferredTopics.collectAsState()
    val categoriasDisponibles by viewModel.categoriasDisponibles.collectAsState()
    val noticiasDestacadas by viewModel.noticiasDestacadas.collectAsState()
    val noticiasFiltradas by viewModel.noticiasFiltradas.collectAsState()

    if (noticiaSeleccionada != null) {
        val noticia = noticiaSeleccionada!!
        NoticiaDetalleView(
            noticia = noticia,
            guardada = savedNewsIds.contains(noticia.id),
            cargandoDetalle = cargandoDetalle,
            desdeCache = detalleDesdeCache,
            isLoggedIn = isLoggedIn,
            relacionadas = viewModel.obtenerRelacionadas(noticia),
            onToggleGuardar = { viewModel.toggleGuardarNoticia(noticia.id) },
            onRefreshDetalle = { viewModel.refrescarDetalleActual() },
            onEditarNoticia = onEditarNoticia?.let { cb -> { cb(noticia) } },
            onSelectRelacionada = { viewModel.seleccionarNoticia(it) },
            onBack = { viewModel.limpiarSeleccion() }
        )
    } else {
        when (estado) {
            is NoticiasUiState.Cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SurfaceBackground),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CenamadCyan)
                }
            }

            is NoticiasUiState.Exito -> {
                NoticiasListaView(
                    noticias = noticiasFiltradas,
                    destacadas = noticiasDestacadas,
                    desdeCache = desdeCache,
                    isLoggedIn = isLoggedIn,
                    searchQuery = searchQuery,
                    selectedFilter = selectedFilter,
                    sortOrder = sortOrder,
                    soloNoLeidas = soloNoLeidas,
                    categorias = categoriasDisponibles,
                    savedNewsIds = savedNewsIds,
                    readNewsIds = readNewsIds,
                    preferredTopics = preferredTopics,
                    onSearchChange = { viewModel.actualizarBusqueda(it) },
                    onFilterSelect = { viewModel.seleccionarFiltro(it) },
                    onSortChange = { viewModel.cambiarOrden(it) },
                    onToggleSoloNoLeidas = { viewModel.toggleSoloNoLeidas() },
                    onToggleGuardar = { viewModel.toggleGuardarNoticia(it) },
                    onToggleTopic = { viewModel.toggleTemaInteres(it) },
                    onRefresh = { viewModel.cargarNoticias() },
                    onNuevaNoticia = onNuevaNoticia,
                    onNoticiaClick = { viewModel.seleccionarNoticia(it) }
                )
            }

            is NoticiasUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SurfaceBackground)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No se pudieron cargar las noticias.",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Verifica tu conexión para sincronizar con el centro CENAMAD.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.cargarNoticias() },
                        colors = ButtonDefaults.buttonColors(containerColor = CenamadCyan),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoticiasListaView(
    noticias: List<Noticia>,
    destacadas: List<Noticia>,
    desdeCache: Boolean,
    isLoggedIn: Boolean = false,
    searchQuery: String,
    selectedFilter: String,
    sortOrder: OrdenNoticias,
    soloNoLeidas: Boolean,
    categorias: List<String>,
    savedNewsIds: Set<Int>,
    readNewsIds: Set<Int>,
    preferredTopics: Set<String>,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (String) -> Unit,
    onSortChange: (OrdenNoticias) -> Unit,
    onToggleSoloNoLeidas: () -> Unit,
    onToggleGuardar: (Int) -> Unit,
    onToggleTopic: (String) -> Unit,
    onRefresh: () -> Unit,
    onNuevaNoticia: (() -> Unit)? = null,
    onNoticiaClick: (Noticia) -> Unit
) {
    var mostrarConfigIntereses by remember { mutableStateOf(false) }
    var mostrarMenuOrden by remember { mutableStateOf(false) }

    if (mostrarConfigIntereses) {
        AlertDialog(
            onDismissRequest = { mostrarConfigIntereses = false },
            title = {
                Text(
                    text = "Personaliza tus intereses",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Elige las áreas de investigación que quieres priorizar en el filtro \"Para ti\":",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NoticiasViewModel.TEMAS_DISPONIBLES.forEach { tema ->
                            val selected = preferredTopics.contains(tema)
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleTopic(tema) },
                                label = { Text(tema, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreenContainer,
                                    selectedLabelColor = ForestGreen
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarConfigIntereses = false }) {
                    Text("Listo", color = CenamadCyan, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cabecera + acciones rápidas
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Actualidad CENAMAD",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Investigación, biblioteca técnica y eventos",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isLoggedIn && onNuevaNoticia != null) {
                        IconButton(onClick = onNuevaNoticia) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Publicar noticia",
                                tint = ForestGreen
                            )
                        }
                    }
                    IconButton(onClick = { mostrarConfigIntereses = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Configurar intereses",
                            tint = CenamadCyanDark
                        )
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Actualizar noticias",
                            tint = CenamadCyanDark
                        )
                    }
                }
            }
        }

        if (desdeCache) {
            item {
                StatusBanner(
                    icon = Icons.Outlined.CloudOff,
                    title = "Mostrando copia offline",
                    subtitle = "Tus noticias guardadas y consultadas siguen disponibles sin internet.",
                    containerColor = AmberContainer,
                    accentColor = AmberHighlight
                )
            }
        }

        // Búsqueda instantánea
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = "Buscar por título, tema o palabra clave...",
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = CenamadCyan,
                    unfocusedBorderColor = BorderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Contenidos destacados (solo si no está buscando ni filtrando en Guardadas)
        if (searchQuery.isBlank() &&
            selectedFilter == NoticiasViewModel.FILTRO_TODAS &&
            destacadas.isNotEmpty()
        ) {
            item {
                SectionHeader(
                    title = "Contenidos destacados",
                    subtitle = "Priorizados según tus intereses"
                )
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(destacadas, key = { "dest_${it.id}" }) { noticia ->
                        DestacadaCarouselCard(
                            noticia = noticia,
                            guardada = savedNewsIds.contains(noticia.id),
                            onClick = { onNoticiaClick(noticia) },
                            onToggleGuardar = { onToggleGuardar(noticia.id) }
                        )
                    }
                }
            }
        }

        // Filtros por categoría / modo + ordenamiento
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categorias) { categoria ->
                        val etiqueta = if (categoria == NoticiasViewModel.FILTRO_GUARDADAS) {
                            "Guardadas (${savedNewsIds.size})"
                        } else {
                            categoria
                        }
                        val selected = selectedFilter == categoria
                        FilterChip(
                            selected = selected,
                            onClick = { onFilterSelect(categoria) },
                            label = {
                                Text(
                                    text = etiqueta,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CenamadCyanContainer,
                                selectedLabelColor = CenamadCyanDark
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = soloNoLeidas,
                            onClick = onToggleSoloNoLeidas,
                            label = { Text("Solo no leídas", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreenContainer,
                                selectedLabelColor = ForestGreen
                            )
                        )
                        Text(
                            text = "${noticias.size} resultados",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }

                    Box {
                        TextButton(onClick = { mostrarMenuOrden = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Sort,
                                contentDescription = "Ordenar",
                                tint = CenamadCyanDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = sortOrder.etiqueta,
                                fontSize = 12.sp,
                                color = CenamadCyanDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        DropdownMenu(
                            expanded = mostrarMenuOrden,
                            onDismissRequest = { mostrarMenuOrden = false }
                        ) {
                            OrdenNoticias.entries.forEach { orden ->
                                DropdownMenuItem(
                                    text = { Text(orden.etiqueta) },
                                    onClick = {
                                        onSortChange(orden)
                                        mostrarMenuOrden = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Lista filtrada
        if (noticias.isEmpty()) {
            item {
                CenamadCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No hay noticias con estos filtros",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Prueba limpiando la búsqueda o seleccionando \"Todas\".",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        TextButton(onClick = {
                            onSearchChange("")
                            onFilterSelect(NoticiasViewModel.FILTRO_TODAS)
                            if (soloNoLeidas) onToggleSoloNoLeidas()
                        }) {
                            Text("Restablecer filtros", color = CenamadCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(noticias, key = { it.id }) { noticia ->
                NoticiaCard(
                    noticia = noticia,
                    guardada = savedNewsIds.contains(noticia.id),
                    leida = readNewsIds.contains(noticia.id),
                    onToggleGuardar = { onToggleGuardar(noticia.id) },
                    onClick = { onNoticiaClick(noticia) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun DestacadaCarouselCard(
    noticia: Noticia,
    guardada: Boolean,
    onClick: () -> Unit,
    onToggleGuardar: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.width(276.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(CenamadCyanDark, Color(0xFF145A6E))
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = noticia.ejeTematicoSugerido(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    IconButton(
                        onClick = onToggleGuardar,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (guardada) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Guardar",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Text(
                    text = noticia.titulo ?: "Sin título",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )

                Text(
                    text = noticia.descripcion ?: "",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = noticia.fecha.orEmpty(),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "${noticia.tiempoLecturaMinutos()} min lectura",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun NoticiaCard(
    noticia: Noticia,
    guardada: Boolean = false,
    leida: Boolean = false,
    onToggleGuardar: () -> Unit = {},
    onClick: () -> Unit
) {
    CenamadCard(onClick = onClick) {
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
                    TopicPill(text = noticia.ejeTematicoSugerido())
                    if (!noticia.categoria.isNullOrBlank() &&
                        !noticia.categoria.equals(noticia.ejeTematicoSugerido(), ignoreCase = true)
                    ) {
                        Text(
                            text = noticia.categoria,
                            fontSize = 11.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onToggleGuardar,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (guardada) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (guardada) "Quitar de guardadas" else "Guardar noticia",
                        tint = if (guardada) CenamadCyan else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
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
                color = TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = noticia.fecha.orEmpty(),
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    if (leida) {
                        Box(
                            modifier = Modifier
                                .background(SurfaceSubtle, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Leída",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${noticia.tiempoLecturaMinutos()} min",
                        fontSize = 12.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun NoticiaDetalleView(
    noticia: Noticia,
    guardada: Boolean = false,
    cargandoDetalle: Boolean = false,
    desdeCache: Boolean = false,
    isLoggedIn: Boolean = false,
    relacionadas: List<Noticia> = emptyList(),
    onToggleGuardar: () -> Unit = {},
    onRefreshDetalle: () -> Unit = {},
    onEditarNoticia: (() -> Unit)? = null,
    onSelectRelacionada: (Noticia) -> Unit = {},
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var fontScaleOffset by remember { mutableIntStateOf(0) }

    BackHandler {
        onBack()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            mostrarNotificacionLeerMasTarde(context, noticia.titulo ?: "Noticia")
            Toast.makeText(context, "Recordatorio creado", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Barra superior de acciones móviles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Volver")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                if (isLoggedIn && onEditarNoticia != null) {
                    IconButton(onClick = onEditarNoticia) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar en Gestión",
                            tint = ForestGreen
                        )
                    }
                }
                IconButton(onClick = onRefreshDetalle) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Sincronizar noticia",
                        tint = CenamadCyanDark
                    )
                }
                IconButton(onClick = onToggleGuardar) {
                    Icon(
                        imageVector = if (guardada) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Guardar",
                        tint = if (guardada) CenamadCyan else TextSecondary
                    )
                }
                IconButton(onClick = {
                    val shareText = buildString {
                        append(noticia.titulo ?: "Noticia CENAMAD")
                        append("\n\n")
                        append(noticia.descripcion.orEmpty())
                        append("\n\nCompartido desde la App CENAMAD")
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, noticia.titulo ?: "CENAMAD")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Compartir noticia"))
                }) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Compartir",
                        tint = TextSecondary
                    )
                }
                Button(
                    onClick = {
                        val tituloNoticia = noticia.titulo ?: "Noticia CENAMAD"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val tienePermiso = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED

                            if (tienePermiso) {
                                mostrarNotificacionLeerMasTarde(context, tituloNoticia)
                                Toast.makeText(context, "Recordatorio creado", Toast.LENGTH_SHORT).show()
                            } else {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            mostrarNotificacionLeerMasTarde(context, tituloNoticia)
                            Toast.makeText(context, "Recordatorio creado", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CenamadCyan),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Recordatorio",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Recordar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        if (cargandoDetalle) {
            LinearProgressIndicator(
                color = CenamadCyan,
                modifier = Modifier.fillMaxWidth()
            )
        }

        StatusBanner(
            icon = if (desdeCache) Icons.Outlined.CloudOff else Icons.Outlined.CloudDone,
            title = if (desdeCache) {
                "Lectura offline (#${noticia.id})"
            } else {
                "Sincronizado en vivo con Xano (#${noticia.id})"
            },
            containerColor = if (desdeCache) AmberContainer else ForestGreenContainer,
            accentColor = if (desdeCache) AmberHighlight else ForestGreen
        )

        // Categoría, Eje y Fecha
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TopicPill(text = noticia.ejeTematicoSugerido())
                if (!noticia.categoria.isNullOrBlank()) {
                    TopicPill(
                        text = noticia.categoria,
                        containerColor = SurfaceSubtle,
                        contentColor = TextSecondary
                    )
                }
            }
            Text(
                text = noticia.fecha.orEmpty(),
                fontSize = 12.sp,
                color = TextMuted
            )
        }

        // Título
        Text(
            text = noticia.titulo ?: "Sin título",
            fontSize = 23.sp,
            lineHeight = 29.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        // Tarjeta visual CENAMAD
        CenamadCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White, CenamadCyanContainer.copy(alpha = 0.45f))
                        )
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.isologo_cenamad_solo),
                    contentDescription = "Imagen de la noticia",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        // Ficha técnica y control de tamaño de lectura
        CenamadCard(containerColor = Color.White) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Información de publicación",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "A-",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CenamadCyanDark,
                            modifier = Modifier
                                .background(CenamadCyanContainer, RoundedCornerShape(6.dp))
                                .clickable { if (fontScaleOffset > -2) fontScaleOffset-- }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Text(
                            text = "A+",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CenamadCyanDark,
                            modifier = Modifier
                                .background(CenamadCyanContainer, RoundedCornerShape(6.dp))
                                .clickable { if (fontScaleOffset < 6) fontScaleOffset++ }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = "• Fuente: Equipo de Comunicaciones CENAMAD\n" +
                        "• Línea temática: ${noticia.ejeTematicoSugerido()}\n" +
                        "• Tiempo estimado de lectura: ${noticia.tiempoLecturaMinutos()} min",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextSecondary
                )
            }
        }

        // Cuerpo de la noticia
        CenamadCard {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Detalle del artículo",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = noticia.contenidoCompleto?.takeIf { it.isNotBlank() }
                        ?: noticia.descripcion
                        ?: "Sin contenido disponible.",
                    fontSize = (15 + fontScaleOffset).sp,
                    color = TextPrimary,
                    lineHeight = (23 + fontScaleOffset * 1.4f).sp
                )
            }
        }

        // Siguiente lectura / relacionadas
        if (relacionadas.isNotEmpty()) {
            SectionHeader(
                title = "También te puede interesar",
                subtitle = "Artículos relacionados de la comunidad CENAMAD"
            )
            relacionadas.forEach { rel ->
                CenamadCard(onClick = { onSelectRelacionada(rel) }) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TopicPill(text = rel.ejeTematicoSugerido())
                        Text(
                            text = rel.titulo ?: "Sin título",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = rel.descripcion ?: "",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
