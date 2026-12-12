package com.example.movilesprueba.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movilesprueba.R
import com.example.movilesprueba.di.AppContainer
import com.example.movilesprueba.ui.components.AppDrawer
import com.example.movilesprueba.ui.intranet.IntranetScreen
import com.example.movilesprueba.ui.theme.CenamadCyan
import com.example.movilesprueba.ui.theme.CenamadCyanContainer
import com.example.movilesprueba.ui.theme.CenamadCyanDark
import com.example.movilesprueba.ui.theme.ForestGreen
import com.example.movilesprueba.ui.theme.SurfaceBackground
import com.example.movilesprueba.ui.theme.TextMuted
import com.example.movilesprueba.ui.theme.TextSecondary
import com.example.movilesprueba.viewmodel.GestionNoticiasViewModel
import com.example.movilesprueba.viewmodel.IntranetViewModel
import com.example.movilesprueba.viewmodel.NoticiasViewModel
import kotlinx.coroutines.launch

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var currentRoute by remember { mutableStateOf("inicio") }

    val intranetViewModel: IntranetViewModel = viewModel()
    val isLoggedIn by intranetViewModel.isLoggedIn.collectAsState()
    val userEmail by intranetViewModel.userEmail.collectAsState()

    val noticiasViewModel: NoticiasViewModel = viewModel(
        factory = NoticiasViewModel.Factory(
            repository = AppContainer.getNoticiasRepository(context),
            userPreferences = AppContainer.getUserPreferences(context)
        )
    )

    val gestionViewModel: GestionNoticiasViewModel = viewModel(
        factory = GestionNoticiasViewModel.Factory(
            repository = AppContainer.getNoticiasRepository(context)
        )
    )

    val bottomItems = remember {
        listOf(
            BottomNavItem("inicio", "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavItem("noticias", "Noticias", Icons.AutoMirrored.Filled.Article, Icons.AutoMirrored.Outlined.Article),
            BottomNavItem("proyectos", "Proyectos", Icons.Filled.Forest, Icons.Outlined.Forest),
            BottomNavItem("indicadores", "Impacto", Icons.Filled.Analytics, Icons.Outlined.Analytics)
        )
    }

    val openNoticia: (Int) -> Unit = { noticiaId ->
        noticiasViewModel.seleccionarNoticiaPorId(noticiaId)
        currentRoute = "noticias"
    }

    if (drawerState.isOpen) {
        BackHandler {
            scope.launch { drawerState.close() }
        }
    } else if (currentRoute != "inicio") {
        BackHandler {
            currentRoute = "inicio"
        }
    }

    val subtituloRuta = when (currentRoute) {
        "inicio" -> "Resumen Personalizado"
        "noticias" -> "Actualidad y Biblioteca"
        "proyectos", "quienes_somos/Nuestras líneas" -> "Proyectos y Ejes"
        "indicadores" -> "Impacto CENAMAD"
        "intranet" -> "Intranet"
        "gestion_noticias" -> "Gestión de Noticias"
        "alianzas" -> "Alianzas"
        "trabaja_con_nosotros" -> "Oportunidades"
        "gestion_usuarios" -> "Gestión de Usuarios"
        else -> currentRoute.substringAfter("/")
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                currentRoute = currentRoute,
                isLoggedIn = isLoggedIn,
                userEmail = userEmail,
                onNavigate = { route ->
                    if (route == "noticias") {
                        noticiasViewModel.limpiarSeleccion()
                    }
                    currentRoute = route
                },
                onCloseDrawer = {
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            containerColor = SurfaceBackground,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.isologo_cenamad_solo),
                                    contentDescription = "Logo CENAMAD",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            Column {
                                Text(
                                    text = "CENAMAD",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = subtituloRuta,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menú",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { currentRoute = "intranet" }) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        color = if (isLoggedIn) ForestGreen else Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Intranet",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CenamadCyan)
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 4.dp
                ) {
                    bottomItems.forEach { item ->
                        val selected = currentRoute == item.route ||
                            (item.route == "proyectos" && currentRoute == "quienes_somos/Nuestras líneas")
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (item.route == "noticias" && currentRoute == "noticias") {
                                    noticiasViewModel.limpiarSeleccion()
                                }
                                currentRoute = item.route
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CenamadCyanDark,
                                selectedTextColor = CenamadCyanDark,
                                indicatorColor = CenamadCyanContainer,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (currentRoute) {
                    "inicio" -> InicioScreen(
                        onNavigateToNoticias = {
                            noticiasViewModel.limpiarSeleccion()
                            currentRoute = "noticias"
                        },
                        onOpenNoticia = openNoticia,
                        onNavigateToProyectos = { currentRoute = "proyectos" },
                        onNavigateToIndicadores = { currentRoute = "indicadores" }
                    )

                    "noticias" -> NoticiasScreen(
                        isLoggedIn = isLoggedIn,
                        onNuevaNoticia = {
                            gestionViewModel.abrirCrear()
                            currentRoute = "gestion_noticias"
                        },
                        onEditarNoticia = { noticia ->
                            gestionViewModel.abrirEditar(noticia)
                            currentRoute = "gestion_noticias"
                        },
                        viewModel = noticiasViewModel
                    )
                    "indicadores" -> IndicadoresScreen()
                    "proyectos", "quienes_somos/Nuestras líneas" -> NuestrasLineasScreen(
                        onOpenNoticia = openNoticia
                    )

                    "intranet" -> IntranetScreen(viewModel = intranetViewModel)
                    "quienes_somos/Qué es CENAMAD" -> QuienesSomosScreen()
                    "equipos/Dirección" -> DireccionScreen()
                    "equipos/Directorio" -> DirectorioScreen()
                    "equipos/Subdirección de Transferencia" -> SubdireccionTransferenciaScreen()
                    "equipos/Subdirección de Investigación" -> SubdireccionInvestigacionScreen()
                    "equipos/Subdirección de Operaciones" -> SubdireccionOperacionesScreen()
                    "alianzas" -> AlianzasScreen()
                    "trabaja_con_nosotros" -> TrabajaConNosotrosScreen()
                    "gestion_usuarios" -> GestionUsuariosScreen(
                        intranetViewModel = intranetViewModel,
                        onNavigateToIntranet = { currentRoute = "intranet" }
                    )
                    "gestion_noticias" -> GestionNoticiasScreen(
                        intranetViewModel = intranetViewModel,
                        gestionViewModel = gestionViewModel,
                        onNavigateToIntranet = { currentRoute = "intranet" },
                        onVerNoticia = openNoticia
                    )

                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Sección: $currentRoute",
                                fontSize = 18.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
