package com.example.movilesprueba.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movilesprueba.R
import com.example.movilesprueba.ui.theme.BorderSubtle
import com.example.movilesprueba.ui.theme.CenamadCyan
import com.example.movilesprueba.ui.theme.CenamadCyanContainer
import com.example.movilesprueba.ui.theme.CenamadCyanDark
import com.example.movilesprueba.ui.theme.ForestGreen
import com.example.movilesprueba.ui.theme.ForestGreenContainer
import com.example.movilesprueba.ui.theme.SurfaceBackground
import com.example.movilesprueba.ui.theme.SurfaceSubtle
import com.example.movilesprueba.ui.theme.TextPrimary
import com.example.movilesprueba.ui.theme.TextSecondary

val TopBarColor = CenamadCyan
val DrawerBgColor = SurfaceBackground
val SubItemBgColor = SurfaceSubtle

@Composable
fun AppDrawer(
    currentRoute: String = "inicio",
    isLoggedIn: Boolean = false,
    userEmail: String = "",
    onNavigate: (String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = DrawerBgColor,
        modifier = Modifier.width(316.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Cabecera institucional CENAMAD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CenamadCyanDark, CenamadCyan)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.isologo_cenamad_solo),
                                contentDescription = "Isologo CENAMAD",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "CENAMAD",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Ciencia e Innovación en Madera",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }

                    if (isLoggedIn && userEmail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Sesión activa: $userEmail",
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DrawerSectionLabel("EXPLORAR EN LA APP")

                DrawerSimpleItem(
                    title = "Inicio personalizado",
                    icon = Icons.Outlined.Home,
                    selected = currentRoute == "inicio",
                    onClick = { onNavigate("inicio"); onCloseDrawer() }
                )

                DrawerSimpleItem(
                    title = "Noticias y Actualidad",
                    icon = Icons.AutoMirrored.Outlined.Article,
                    selected = currentRoute == "noticias",
                    onClick = { onNavigate("noticias"); onCloseDrawer() }
                )

                DrawerSimpleItem(
                    title = "Proyectos y Líneas",
                    icon = Icons.Outlined.Forest,
                    selected = currentRoute == "proyectos" || currentRoute == "quienes_somos/Nuestras líneas",
                    onClick = { onNavigate("proyectos"); onCloseDrawer() }
                )

                DrawerSimpleItem(
                    title = "Indicadores de Impacto",
                    icon = Icons.Outlined.Analytics,
                    selected = currentRoute == "indicadores",
                    onClick = { onNavigate("indicadores"); onCloseDrawer() }
                )

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(modifier = Modifier.height(4.dp))
                DrawerSectionLabel("CENTRO E INSTITUCIÓN")

                DrawerExpandableItem(
                    title = "Quiénes somos",
                    icon = Icons.Outlined.Info,
                    subItems = listOf("Qué es CENAMAD", "Nuestras líneas"),
                    onSubItemClick = { subItem ->
                        onNavigate("quienes_somos/$subItem")
                        onCloseDrawer()
                    }
                )

                DrawerExpandableItem(
                    title = "Equipos",
                    icon = Icons.Outlined.Groups,
                    subItems = listOf(
                        "Dirección",
                        "Directorio",
                        "Subdirección de Investigación",
                        "Subdirección de Transferencia",
                        "Subdirección de Operaciones"
                    ),
                    onSubItemClick = { subItem ->
                        onNavigate("equipos/$subItem")
                        onCloseDrawer()
                    }
                )

                DrawerSimpleItem(
                    title = "Alianzas",
                    icon = Icons.Outlined.Handshake,
                    selected = currentRoute == "alianzas",
                    onClick = { onNavigate("alianzas"); onCloseDrawer() }
                )

                DrawerSimpleItem(
                    title = "Trabaja con nosotros",
                    icon = Icons.Outlined.BusinessCenter,
                    selected = currentRoute == "trabaja_con_nosotros",
                    onClick = { onNavigate("trabaja_con_nosotros"); onCloseDrawer() }
                )

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(modifier = Modifier.height(4.dp))
                DrawerSectionLabel("GESTIÓN Y COMUNIDAD")

                DrawerSimpleItem(
                    title = "Gestión de Noticias",
                    icon = Icons.Outlined.EditNote,
                    selected = currentRoute == "gestion_noticias",
                    onClick = { onNavigate("gestion_noticias"); onCloseDrawer() }
                )

                DrawerSimpleItem(
                    title = "Gestión de Usuarios",
                    icon = Icons.Outlined.Person,
                    selected = currentRoute == "gestion_usuarios",
                    onClick = { onNavigate("gestion_usuarios"); onCloseDrawer() }
                )

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (currentRoute == "intranet") CenamadCyanContainer else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate("intranet"); onCloseDrawer() }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = if (isLoggedIn) ForestGreen else CenamadCyan,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Person,
                                contentDescription = "Intranet",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Intranet",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isLoggedIn) "Perfil activo" else "Acceso comunidad",
                                fontSize = 12.sp,
                                color = if (isLoggedIn) ForestGreen else TextSecondary
                            )
                        }
                        if (isLoggedIn) {
                            Box(
                                modifier = Modifier
                                    .background(ForestGreenContainer, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Online",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
fun DrawerSimpleItem(
    title: String,
    icon: ImageVector? = null,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) CenamadCyanContainer else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) CenamadCyanDark else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) CenamadCyanDark else TextPrimary
            )
        }
    }
}

@Composable
fun DrawerExpandableItem(
    title: String,
    subItems: List<String>,
    onSubItemClick: (String) -> Unit,
    icon: ImageVector? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subItems.forEach { subItem ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SubItemBgColor, shape = RoundedCornerShape(8.dp))
                                .clickable { onSubItemClick(subItem) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = subItem,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
