package com.example.movilesprueba.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movilesprueba.di.AppContainer
import com.example.movilesprueba.repository.IndicadorItem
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
import com.example.movilesprueba.viewmodel.IndicadoresViewModel

@Composable
fun IndicadoresScreen(
    viewModel: IndicadoresViewModel = viewModel(
        factory = IndicadoresViewModel.Factory(
            repository = AppContainer.indicadoresRepository,
            userPreferences = AppContainer.getUserPreferences(LocalContext.current)
        )
    )
) {
    val indicadores by viewModel.indicadoresFiltrados.collectAsState()
    val categoriaSeleccionada by viewModel.categoriaSeleccionada.collectAsState()
    val indicadorSeleccionadoId by viewModel.indicadorSeleccionadoId.collectAsState()
    val pinnedIds by viewModel.pinnedIds.collectAsState()

    val seleccionado = indicadores.find { it.id == indicadorSeleccionadoId } ?: indicadores.firstOrNull()
    val promedioCumplimiento = if (indicadores.isNotEmpty()) {
        (indicadores.map { it.cifra.toFloat() / it.metaAnual.coerceAtLeast(1) }.average() * 100).toInt()
    } else {
        0
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Resumen general
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ForestGreen, CenamadCyanDark)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Impacto y Productividad CENAMAD",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Toca cualquier barra del gráfico para analizar su meta o fija tus indicadores clave en el Inicio.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "$promedioCumplimiento%",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Avance promedio metas",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "${pinnedIds.size}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Fijados en tu Inicio",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Filtros de dimensión
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(viewModel.categorias) { cat ->
                    val selected = categoriaSeleccionada == cat
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.seleccionarCategoria(cat) },
                        label = {
                            Text(
                                text = cat,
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
        }

        // Visualización interactiva en Canvas
        if (indicadores.isNotEmpty()) {
            item {
                CenamadCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Visualización comparativa",
                            subtitle = "Porcentaje de cumplimiento hacia meta anual (toca una barra)"
                        )

                        InteractiveBarChart(
                            indicadores = indicadores,
                            selectedId = seleccionado?.id ?: "",
                            onSelect = { viewModel.seleccionarIndicador(it) }
                        )

                        if (seleccionado != null) {
                            val pct = ((seleccionado.cifra.toFloat() / seleccionado.metaAnual.coerceAtLeast(1)) * 100)
                                .toInt()
                            val pinned = pinnedIds.contains(seleccionado.id)

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceSubtle, RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TopicPill(text = seleccionado.categoria)
                                        Text(
                                            text = "${seleccionado.cifra} / ${seleccionado.metaAnual} ($pct%)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ForestGreen
                                        )
                                    }
                                    Text(
                                        text = seleccionado.titulo,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = seleccionado.descripcionImpacto,
                                        fontSize = 13.sp,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    OutlinedButton(
                                        onClick = { viewModel.togglePinIndicador(seleccionado.id) },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                            contentDescription = null,
                                            tint = if (pinned) CenamadCyanDark else TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (pinned) "Fijado en mi Inicio" else "Fijar en mi Inicio",
                                            color = if (pinned) CenamadCyanDark else TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Lista de indicadores
        item {
            SectionHeader(
                title = "Detalle de indicadores",
                subtitle = "Marca con pin los que deseas seguir en tu inicio"
            )
        }

        items(indicadores, key = { it.id }) { indicador ->
            val isPinned = pinnedIds.contains(indicador.id)
            val isSelected = indicador.id == seleccionado?.id
            IndicadorTarjeta(
                indicador = indicador,
                pinned = isPinned,
                selected = isSelected,
                onSelect = { viewModel.seleccionarIndicador(indicador.id) },
                onTogglePin = { viewModel.togglePinIndicador(indicador.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun InteractiveBarChart(
    indicadores: List<IndicadorItem>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .pointerInput(indicadores) {
                    detectTapGestures { offset ->
                        if (indicadores.isEmpty()) return@detectTapGestures
                        val slotWidth = size.width.toFloat() / indicadores.size
                        val index = (offset.x / slotWidth).toInt().coerceIn(0, indicadores.lastIndex)
                        onSelect(indicadores[index].id)
                    }
                }
        ) {
            val count = indicadores.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.56f).coerceAtMost(56f)
            val maxRatio = 1f

            // Línea de meta 100%
            drawLine(
                color = Color(0xFFD0DCE5),
                start = Offset(0f, 12f),
                end = Offset(size.width, 12f),
                strokeWidth = 2f
            )

            indicadores.forEachIndexed { index, item ->
                val ratio = (item.cifra.toFloat() / item.metaAnual.coerceAtLeast(1)).coerceIn(0.08f, maxRatio)
                val usableHeight = size.height - 20f
                val barHeight = usableHeight * ratio
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight
                val isSelected = item.id == selectedId

                // Fondo de meta (100%)
                drawRoundRect(
                    color = Color(0xFFEFF4F8),
                    topLeft = Offset(left, 12f),
                    size = Size(barWidth, usableHeight),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                // Barra de avance actual
                drawRoundRect(
                    color = if (isSelected) CenamadCyan else ForestGreen.copy(alpha = 0.72f),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
        }

        // Etiquetas cortas alineadas bajo las barras
        Row(modifier = Modifier.fillMaxWidth()) {
            indicadores.forEach { item ->
                val isSelected = item.id == selectedId
                Text(
                    text = item.titulo.split(" ").firstOrNull().orEmpty().take(7),
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) CenamadCyanDark else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(item.id) }
                        .padding(horizontal = 2.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun IndicadorTarjeta(
    indicador: IndicadorItem,
    pinned: Boolean,
    selected: Boolean,
    onSelect: () -> Unit,
    onTogglePin: () -> Unit
) {
    val porcentaje = (indicador.cifra.toFloat() / indicador.metaAnual.coerceAtLeast(1)).coerceIn(0f, 1f)

    CenamadCard(
        containerColor = if (selected) CenamadCyanContainer.copy(alpha = 0.35f) else Color.White,
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = if (selected) CenamadCyan else CenamadCyanContainer,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconoParaIndicador(indicador.id),
                    contentDescription = null,
                    tint = if (selected) Color.White else CenamadCyanDark,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = indicador.cifra.toString(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Meta ${indicador.metaAnual}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Text(
                    text = indicador.titulo,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                LinearProgressIndicator(
                    progress = { porcentaje },
                    color = if (selected) CenamadCyan else ForestGreen,
                    trackColor = SurfaceSubtle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (pinned) "Desfijar indicador" else "Fijar indicador",
                    tint = if (pinned) CenamadCyan else TextMuted
                )
            }
        }
    }
}

private fun iconoParaIndicador(id: String): ImageVector = when (id) {
    "publicaciones" -> Icons.Outlined.Book
    "ponencias" -> Icons.Outlined.Mic
    "redes" -> Icons.Outlined.Handshake
    "postdoctorados" -> Icons.Outlined.WorkspacePremium
    "doctorados" -> Icons.Outlined.School
    "magister" -> Icons.Outlined.StarBorder
    "programas" -> Icons.AutoMirrored.Outlined.ReceiptLong
    "patentes" -> Icons.Outlined.Edit
    "industria" -> Icons.Outlined.LocationCity
    else -> Icons.Outlined.Campaign
}
