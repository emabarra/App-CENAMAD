package com.example.movilesprueba.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.movilesprueba.model.Proyecto
import com.example.movilesprueba.repository.IndicadorItem
import com.example.movilesprueba.ui.components.CenamadCard
import com.example.movilesprueba.ui.components.SectionHeader
import com.example.movilesprueba.ui.components.StatusBanner
import com.example.movilesprueba.ui.components.TopicPill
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
import com.example.movilesprueba.viewmodel.InicioViewModel
import com.example.movilesprueba.viewmodel.NoticiasViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InicioScreen(
    onNavigateToNoticias: () -> Unit,
    onOpenNoticia: (Int) -> Unit,
    onNavigateToProyectos: () -> Unit,
    onNavigateToIndicadores: () -> Unit,
    viewModel: InicioViewModel = viewModel(
        factory = InicioViewModel.Factory(
            noticiasRepository = AppContainer.getNoticiasRepository(LocalContext.current),
            proyectosRepository = AppContainer.proyectosRepository,
            indicadoresRepository = AppContainer.indicadoresRepository,
            userPreferences = AppContainer.getUserPreferences(LocalContext.current)
        )
    )
) {
    val context = LocalContext.current
    val temasInteres by viewModel.temasInteres.collectAsState()
    val indicadoresFijados by viewModel.indicadoresFijados.collectAsState()
    val proyectosSeguidos by viewModel.proyectosSeguidos.collectAsState()
    val noticiasParaTi by viewModel.noticiasDestacadasParaTi.collectAsState()
    val savedIds by viewModel.savedNewsIds.collectAsState()
    val readIds by viewModel.readNewsIds.collectAsState()
    val totalNoticias by viewModel.totalNoticias.collectAsState()
    val desdeCache by viewModel.desdeCache.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val notificacionesActivas by viewModel.notificacionesActivas.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val tema = temasInteres.firstOrNull() ?: "CENAMAD"
            mostrarNotificacionNovedadCenamad(
                context = context,
                titulo = "Alertas activas: $tema",
                detalle = "Recibirás avisos móviles de nuevas publicaciones e hitos."
            )
            Toast.makeText(context, "Alertas personalizadas activadas", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Hero de bienvenida móvil
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CenamadCyanDark, CenamadCyan, ForestGreen)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (userEmail.isNotBlank()) {
                                        "Hola, ${userEmail.substringBefore("@")}"
                                    } else {
                                        "Tu Centro CENAMAD"
                                    },
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Seguimiento móvil de investigación en madera, proyectos e impacto en tiempo real.",
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color.White, RoundedCornerShape(14.dp))
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.isologo_cenamad_solo),
                                    contentDescription = "CENAMAD",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        // Mini métricas personales de lectura y seguimiento
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatChip(
                                valor = "${savedIds.size}",
                                etiqueta = "Guardadas",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateToNoticias
                            )
                            MiniStatChip(
                                valor = "${readIds.size}/$totalNoticias",
                                etiqueta = "Leídas",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateToNoticias
                            )
                            MiniStatChip(
                                valor = "${proyectosSeguidos.size}",
                                etiqueta = "Proyectos",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateToProyectos
                            )
                        }
                    }
                }
            }
        }

        if (desdeCache) {
            item {
                StatusBanner(
                    icon = Icons.Outlined.CloudOff,
                    title = "Modo sin conexión activo",
                    subtitle = "Mostrando noticias guardadas localmente para consulta en terreno.",
                    containerColor = AmberContainer,
                    accentColor = AmberHighlight
                )
            }
        }

        // 2. Personalización de intereses + Alertas móviles
        item {
            CenamadCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tus temas de interés",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Personaliza tu feed y alertas móviles",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (notificacionesActivas) {
                                    Icons.Outlined.NotificationsActive
                                } else {
                                    Icons.Outlined.NotificationsOff
                                },
                                contentDescription = "Alertas",
                                tint = if (notificacionesActivas) CenamadCyan else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = notificacionesActivas,
                                onCheckedChange = { activar ->
                                    viewModel.toggleNotificaciones(activar)
                                    if (activar) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            val tema = temasInteres.firstOrNull() ?: "Madera"
                                            mostrarNotificacionNovedadCenamad(
                                                context = context,
                                                titulo = "Alertas CENAMAD activadas",
                                                detalle = "Te avisaremos sobre novedades en $tema."
                                            )
                                        }
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = CenamadCyan
                                )
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NoticiasViewModel.TEMAS_DISPONIBLES.forEach { tema ->
                            val selected = temasInteres.contains(tema)
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.toggleTemaInteres(tema) },
                                label = {
                                    Text(
                                        text = tema,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreenContainer,
                                    selectedLabelColor = ForestGreen
                                )
                            )
                        }
                    }
                }
            }
        }

        // 3. Indicadores Fijados (Personalizados)
        item {
            SectionHeader(
                title = "Tus indicadores fijados",
                subtitle = "Métricas clave que decidiste monitorear",
                actionText = "Ver gráficos",
                onActionClick = onNavigateToIndicadores
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(indicadoresFijados, key = { it.id }) { indicador ->
                    IndicadorFijadoMiniCard(
                        indicador = indicador,
                        onClick = onNavigateToIndicadores
                    )
                }
            }
        }

        // 4. Proyectos en seguimiento
        item {
            SectionHeader(
                title = "Proyectos en seguimiento",
                subtitle = "Avance de líneas estratégicas seleccionadas",
                actionText = "Explorar todos",
                onActionClick = onNavigateToProyectos
            )
        }

        items(proyectosSeguidos, key = { it.id }) { proyecto ->
            ProyectoResumenCard(
                proyecto = proyecto,
                onClick = onNavigateToProyectos
            )
        }

        // 5. Noticias destacadas para ti
        item {
            SectionHeader(
                title = "Destacado para ti",
                subtitle = "Noticias filtradas según tus ejes de interés",
                actionText = "Ver todas",
                onActionClick = onNavigateToNoticias
            )
        }

        if (cargando && noticiasParaTi.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CenamadCyan)
                }
            }
        } else if (noticiasParaTi.isEmpty()) {
            item {
                CenamadCard {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Sin noticias disponibles aún",
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { viewModel.refrescar() },
                            colors = ButtonDefaults.buttonColors(containerColor = CenamadCyan)
                        ) {
                            Text("Actualizar", color = Color.White)
                        }
                    }
                }
            }
        } else {
            items(noticiasParaTi, key = { it.id }) { noticia ->
                NoticiaInicioCard(
                    noticia = noticia,
                    guardada = savedIds.contains(noticia.id),
                    leida = readIds.contains(noticia.id),
                    onOpen = { onOpenNoticia(noticia.id) },
                    onToggleGuardar = { viewModel.toggleGuardarNoticia(noticia.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MiniStatChip(
    valor: String,
    etiqueta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = valor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = etiqueta,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun IndicadorFijadoMiniCard(
    indicador: IndicadorItem,
    onClick: () -> Unit
) {
    val porcentaje = (indicador.cifra.toFloat() / indicador.metaAnual.coerceAtLeast(1)).coerceIn(0f, 1f)
    CenamadCard(
        onClick = onClick,
        modifier = Modifier.width(178.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(CenamadCyanContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                        contentDescription = null,
                        tint = CenamadCyanDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.PushPin,
                    contentDescription = "Fijado",
                    tint = CenamadCyan,
                    modifier = Modifier.size(15.dp)
                )
            }

            Text(
                text = indicador.cifra.toString(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = indicador.titulo,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            LinearProgressIndicator(
                progress = { porcentaje },
                color = ForestGreen,
                trackColor = SurfaceSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            Text(
                text = "Meta 2026: ${indicador.metaAnual}",
                fontSize = 10.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun ProyectoResumenCard(
    proyecto: Proyecto,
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
                TopicPill(text = "Eje ${proyecto.ejeNumero} · ${proyecto.temaRelacionado}")
                Text(
                    text = "${(proyecto.progreso * 100).toInt()}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            }
            Text(
                text = proyecto.nombre,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            LinearProgressIndicator(
                progress = { proyecto.progreso },
                color = ForestGreen,
                trackColor = SurfaceSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            Text(
                text = "Último hito: ${proyecto.ultimoHito}",
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NoticiaInicioCard(
    noticia: Noticia,
    guardada: Boolean,
    leida: Boolean,
    onOpen: () -> Unit,
    onToggleGuardar: () -> Unit
) {
    CenamadCard(onClick = onOpen) {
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopicPill(text = noticia.ejeTematicoSugerido())
                    if (leida) {
                        Text(
                            text = "Leída",
                            fontSize = 11.sp,
                            color = TextMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                IconButton(
                    onClick = onToggleGuardar,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (guardada) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Guardar noticia",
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = noticia.fecha.orEmpty(),
                    fontSize = 11.sp,
                    color = TextMuted
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${noticia.tiempoLecturaMinutos()} min de lectura",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
        }
    }
}
