package com.example.movilesprueba.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movilesprueba.di.AppContainer
import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.Proyecto
import com.example.movilesprueba.ui.components.CenamadCard
import com.example.movilesprueba.ui.components.SectionHeader
import com.example.movilesprueba.ui.components.TopicPill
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
import com.example.movilesprueba.ui.theme.TimberWarm
import com.example.movilesprueba.viewmodel.ProyectosViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

data class EjeEstrategico(
    val numero: String,
    val titulo: String,
    val color: Color,
    val descripcion: String,
    val iniciativas: List<String>
)

@Composable
fun NuestrasLineasScreen(
    onOpenNoticia: (Int) -> Unit = {},
    viewModel: ProyectosViewModel = viewModel(
        factory = ProyectosViewModel.Factory(
            proyectosRepository = AppContainer.proyectosRepository,
            noticiasRepository = AppContainer.getNoticiasRepository(LocalContext.current),
            userPreferences = AppContainer.getUserPreferences(LocalContext.current)
        )
    )
) {
    val proyectos by viewModel.proyectosVisibles.collectAsState()
    val followedIds by viewModel.followedIds.collectAsState()
    val soloSeguidos by viewModel.soloSeguidos.collectAsState()
    val noticias by viewModel.noticias.collectAsState()

    val ejes = remember {
        listOf(
            EjeEstrategico(
                numero = "01",
                titulo = "Sustentabilidad y Productividad Forestal",
                color = ForestGreen,
                descripcion = "Abarca desde el manejo forestal y la silvicultura hasta el desarrollo forestal, garantizando conservación y productividad.",
                iniciativas = listOf(
                    "Mejorar la sustentabilidad hídrica, productividad y captura de carbono de bosques y plantaciones.",
                    "Mejorar la diversidad, calidad y disponibilidad de madera.",
                    "Evaluar costos y beneficios socioeconómicos ambientales.",
                    "Promoción de la resiliencia y adaptación frente a incendios forestales."
                )
            ),
            EjeEstrategico(
                numero = "02",
                titulo = "Bioproductos de Valor Agregado",
                color = TimberWarm,
                descripcion = "Revaloriza subproductos tradicionalmente de bajo valor comercial (aserrín, virutas, cortezas) transformándolos en recursos industriales.",
                iniciativas = listOf(
                    "Desarrollo de productos sustentables para mejorar el desempeño constructivo en madera.",
                    "Revalorización de subproductos industriales para la bioeconomía."
                )
            ),
            EjeEstrategico(
                numero = "03",
                titulo = "Construcción en Madera",
                color = CenamadCyanDark,
                descripcion = "Desarrollo y promoción de ingeniería en madera (Mass Timber) para masificar la construcción sustentable en altura.",
                iniciativas = listOf(
                    "Optimización de sistemas mass timber, híbridos y marco plataforma.",
                    "Mitigación del riesgo sísmico y frente al fuego.",
                    "Digitalización BIM y modelo de gestión colaborativo integrado.",
                    "Eficiencia energética, confort y edificaciones demostrativas."
                )
            ),
            EjeEstrategico(
                numero = "04",
                titulo = "Herramientas Integradoras de Apoyo al Conocimiento",
                color = Color(0xFF5E4BA8),
                descripcion = "Área transversal que articula divulgación científica, formación de capital humano, equidad de género y vinculación internacional.",
                iniciativas = listOf(
                    "Divulgación científica y tecnológica.",
                    "Formación de capital humano técnico y científico.",
                    "Inclusión social y equidad de género en la cadena de valor.",
                    "Vinculación e integración internacional."
                )
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabecera Proyectos + Filtros de Seguimiento
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Proyectos y Líneas CENAMAD",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Sigue proyectos emblemáticos para recibir novedades y consultar noticias asociadas a cada eje.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !soloSeguidos,
                        onClick = { if (soloSeguidos) viewModel.toggleSoloSeguidos() },
                        label = { Text("Todos los proyectos", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CenamadCyanContainer,
                            selectedLabelColor = CenamadCyanDark
                        )
                    )
                    FilterChip(
                        selected = soloSeguidos,
                        onClick = { if (!soloSeguidos) viewModel.toggleSoloSeguidos() },
                        label = { Text("Siguiendo (${followedIds.size})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreenContainer,
                            selectedLabelColor = ForestGreen
                        )
                    )
                }
            }
        }

        // Tarjetas de proyectos con seguimiento
        items(proyectos, key = { it.id }) { proyecto ->
            val siguiendo = followedIds.contains(proyecto.id)
            val noticiasRelacionadas = noticias.filter {
                it.ejeTematicoSugerido().equals(proyecto.temaRelacionado, ignoreCase = true)
            }.take(2)

            ProyectoTrackingCard(
                proyecto = proyecto,
                siguiendo = siguiendo,
                noticiasRelacionadas = noticiasRelacionadas,
                onToggleSeguir = { viewModel.toggleSeguirProyecto(proyecto.id) },
                onOpenNoticia = onOpenNoticia
            )
        }

        // Hoja de ruta (4 ejes expandibles)
        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeader(
                title = "Hoja de Ruta Estratégica",
                subtitle = "Toca cada eje para explorar sus iniciativas"
            )
        }

        items(ejes, key = { it.numero }) { eje ->
            EjeEstrategicoExpandible(eje = eje)
        }

        // Mapa de sede
        item {
            MapaSedeCenamad()
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProyectoTrackingCard(
    proyecto: Proyecto,
    siguiendo: Boolean,
    noticiasRelacionadas: List<Noticia>,
    onToggleSeguir: () -> Unit,
    onOpenNoticia: (Int) -> Unit
) {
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
                TopicPill(text = "Eje ${proyecto.ejeNumero} · ${proyecto.temaRelacionado}")
                OutlinedButton(
                    onClick = onToggleSeguir,
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (siguiendo) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = if (siguiendo) ForestGreen else TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (siguiendo) "Siguiendo" else "Seguir",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (siguiendo) ForestGreen else TextPrimary
                    )
                }
            }

            Text(
                text = proyecto.nombre,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = proyecto.resumen,
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 19.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = proyecto.estado,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ForestGreen
                    )
                    Text(
                        text = "${(proyecto.progreso * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
                LinearProgressIndicator(
                    progress = { proyecto.progreso },
                    color = ForestGreen,
                    trackColor = SurfaceSubtle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceSubtle, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Último hito · ${proyecto.actualizadoHace}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CenamadCyanDark
                    )
                    Text(
                        text = proyecto.ultimoHito,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${proyecto.ubicacion} · ${proyecto.responsable}",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            if (noticiasRelacionadas.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Noticias vinculadas",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    noticiasRelacionadas.forEach { noticia ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CenamadCyanContainer.copy(alpha = 0.55f))
                                .clickable { onOpenNoticia(noticia.id) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Newspaper,
                                contentDescription = null,
                                tint = CenamadCyanDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = noticia.titulo ?: "Ver noticia",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CenamadCyanDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EjeEstrategicoExpandible(eje: EjeEstrategico) {
    var expanded by remember { mutableStateOf(false) }

    CenamadCard(onClick = { expanded = !expanded }) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = eje.numero,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = eje.color
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = eje.titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }

            Text(
                text = eje.descripcion,
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 19.sp
            )

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "Iniciativas estratégicas:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = eje.color
                    )
                    eje.iniciativas.forEach { iniciativa ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceSubtle, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = eje.color,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            Text(
                                text = iniciativa,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MapaSedeCenamad() {
    val context = LocalContext.current
    val ubicacionCenamad = LatLng(-33.49936500787212, -70.61654033901539)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(ubicacionCenamad, 16f)
    }

    CenamadCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                title = "Sede Central CENAMAD",
                subtitle = "Centro de Innovación en Madera UC - Edificio Anacleto Angelini\nAv. Vicuña Mackenna 4860, Piso 7, Macul, Santiago."
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    Marker(
                        state = MarkerState(position = ubicacionCenamad),
                        title = "CENAMAD",
                        snippet = "Centro Nacional de Excelencia para la Industria de la Madera"
                    )
                }
            }

            Button(
                onClick = {
                    val uri = Uri.parse(
                        "geo:${ubicacionCenamad.latitude},${ubicacionCenamad.longitude}?q=${ubicacionCenamad.latitude},${ubicacionCenamad.longitude}(CENAMAD+UC)"
                    )
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CenamadCyan),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Map,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cómo llegar en Google Maps",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
