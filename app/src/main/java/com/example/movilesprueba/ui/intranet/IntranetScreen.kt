package com.example.movilesprueba.ui.intranet

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movilesprueba.viewmodel.IntranetViewModel

val PrimaryCyan = Color(0xFF00BCE4)
val InfoBoxBg = Color(0xFFE8F7FC)
val DarkText = Color(0xFF1F2937)

@Composable
fun IntranetScreen(viewModel: IntranetViewModel = viewModel()) {
    val currentScreenState by viewModel.screenState.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()

    val (breadcrumb, title, subtitle) = if (isLoggedIn) {
        Triple(
            "Inicio  >  Intranet",
            "Área Personal",
            "Bienvenido a tu panel de control dentro de la comunidad CENAMAD."
        )
    } else {
        when (currentScreenState) {
            IntranetScreenState.LOGIN -> Triple(
                "Intranet",
                "Intranet",
                "Accede a los recursos y herramientas internas de la comunidad CENAMAD."
            )
            IntranetScreenState.RECUPERAR_CONTRASEÑA -> Triple(
                "Intranet  >  Recuperación",
                "Recuperar contraseña",
                "Te ayudamos a recuperar el acceso a tu cuenta de la intranet."
            )
            IntranetScreenState.REGISTRO -> Triple(
                "Intranet  >  Registro",
                "Crear cuenta",
                "Regístrate con tu correo institucional para acceder a la intranet CENAMAD."
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(breadcrumb, fontSize = 13.sp, color = PrimaryCyan, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkText)
        Text(subtitle, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

        if (isLoggedIn) {
            PerfilUsuarioView(
                userEmail = userEmail,
                onCerrarSesion = { viewModel.cerrarSesion() }
            )
        } else {
            // -----------------------------------------------------------
            // FLUJO DE FORMULARIOS DE ACCESO (LOGIN, REGISTRO, RECUPERACIÓN)
            // -----------------------------------------------------------
            Crossfade(targetState = currentScreenState, label = "IntranetTransition") { state ->
                when (state) {
                    IntranetScreenState.LOGIN -> LoginView(
                        onLoginSuccess = { emailIngresado, passwordIngresada ->
                            viewModel.iniciarSesion(emailIngresado, passwordIngresada)
                        },
                        onForgotPasswordClick = { viewModel.cambiarEstado(IntranetScreenState.RECUPERAR_CONTRASEÑA) },
                        onRegisterClick = { viewModel.cambiarEstado(IntranetScreenState.REGISTRO) }
                    )
                    IntranetScreenState.RECUPERAR_CONTRASEÑA -> RecuperarPasswordView(
                        onBackToLoginClick = { viewModel.cambiarEstado(IntranetScreenState.LOGIN) }
                    )
                    IntranetScreenState.REGISTRO -> RegistroView(
                        onBackToLoginClick = { viewModel.cambiarEstado(IntranetScreenState.LOGIN) }
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------
// 1. LOGIN
// -----------------------------------------------------------
// -----------------------------------------------------------
// 1. LOGIN
// -----------------------------------------------------------
@Composable
fun LoginView(
    onLoginSuccess: (String, String) -> Unit,
    onForgotPasswordClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var showWelcomeDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) } // Estado para el mensaje de alerta

    if (showWelcomeDialog) {
        SimpleModal(
            title = "¡Bienvenido/a!",
            message = "Hola $email, has ingresado correctamente a la Intranet de CENAMAD.",
            onDismiss = {
                showWelcomeDialog = false
                onLoginSuccess(email, password) // Persiste la sesión en DataStore
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CardContainer {
            Text("Iniciar sesión", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(modifier = Modifier.height(16.dp))

            InputField(
                label = "Correo electrónico",
                value = email,
                placeholder = "nombre@institucion.cl",
                onValueChange = { email = it; errorMessage = null }
            )
            Spacer(modifier = Modifier.height(14.dp))
            InputField(
                label = "Contraseña",
                value = password,
                placeholder = "Ingresa tu contraseña",
                isPassword = true,
                onValueChange = { password = it; errorMessage = null }
            )

            // Mensaje de alerta si falta correo o contraseña
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage!!,
                    color = Color(0xFFDC2626),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(checkedColor = PrimaryCyan)
                )
                Text("Recuérdame", fontSize = 14.sp, color = Color.Gray)
            }

            Text(
                text = "¿Olvidaste tu contraseña?",
                color = PrimaryCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onForgotPasswordClick() }
            )

            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(text = "Iniciar sesión") {
                when {
                    email.isBlank() -> {
                        errorMessage = "Por favor, ingresa tu correo electrónico."
                    }
                    password.isBlank() -> {
                        errorMessage = "Debes ingresar tu contraseña para iniciar sesión."
                    }
                    else -> {
                        errorMessage = null
                        showWelcomeDialog = true
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("¿Aún no tienes cuenta? ", fontSize = 14.sp, color = Color.Gray)
                Text(
                    "Regístrate",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCyan,
                    modifier = Modifier.clickable { onRegisterClick() }
                )
            }
        }

        InfoCard(
            icon = Icons.Outlined.Shield,
            title = "Acceso institucional",
            description = "Este espacio está destinado a integrantes de la comunidad CENAMAD."
        )
    }
}

// -----------------------------------------------------------
// 2. RECUPERAR CONTRASEÑA
// -----------------------------------------------------------
@Composable
fun RecuperarPasswordView(onBackToLoginClick: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        SimpleModal(
            title = "Correo enviado",
            message = "Hemos enviado las instrucciones para restablecer tu contraseña al correo:\n\n$email",
            onDismiss = { showDialog = false; onBackToLoginClick() }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CardContainer {
            Text("Recibe un enlace de recuperación", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Text("Ingresa el correo electrónico asociado a tu cuenta. Te enviaremos un enlace para crear una nueva contraseña.", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 6.dp, bottom = 16.dp))

            InputField(label = "Correo electrónico", value = email, placeholder = "nombre@institucion.cl", onValueChange = { email = it })

            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(text = "Enviar enlace de recuperación") { if (email.isNotBlank()) showDialog = true }

            Spacer(modifier = Modifier.height(16.dp))
            BackButton(onClick = onBackToLoginClick)
        }

        InfoCard(icon = Icons.Outlined.Email, title = "Revisa tu correo", description = "Si no encuentras el mensaje, revisa también la carpeta de spam o correo no deseado.")
    }
}

// -----------------------------------------------------------
// 3. REGISTRO
// -----------------------------------------------------------
@Composable
fun RegistroView(onBackToLoginClick: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (showRegisterDialog) {
        SimpleModal(
            title = "¡Registro Exitoso!",
            message = "Bienvenido/a $name. Tu cuenta ha sido creada exitosamente.",
            buttonText = "Iniciar sesión",
            onDismiss = { showRegisterDialog = false; onBackToLoginClick() }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CardContainer {
            Text("Datos de tu cuenta", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(modifier = Modifier.height(16.dp))

            InputField(
                label = "Nombre completo",
                value = name,
                placeholder = "Ingresa tu nombre y apellido",
                onValueChange = { name = it; errorMessage = null }
            )
            Spacer(modifier = Modifier.height(14.dp))
            InputField(
                label = "Correo electrónico",
                value = email,
                placeholder = "nombre@institucion.cl",
                onValueChange = { email = it; errorMessage = null }
            )
            Spacer(modifier = Modifier.height(14.dp))
            InputField(
                label = "Contraseña",
                value = password,
                placeholder = "Crea una contraseña",
                isPassword = true,
                onValueChange = { password = it; errorMessage = null }
            )
            Text("Usa al menos 8 caracteres.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
            InputField(
                label = "Confirmar contraseña",
                value = confirmPassword,
                placeholder = "Repite tu contraseña",
                isPassword = true,
                onValueChange = { confirmPassword = it; errorMessage = null }
            )

            // Mensaje de error
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage!!,
                    color = Color(0xFFDC2626),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(text = "Registrarse") {
                when {
                    name.isBlank() || email.isBlank() -> {
                        errorMessage = "Por favor, completa tu nombre y correo electrónico."
                    }
                    password.isBlank() -> {
                        errorMessage = "Debes ingresar una contraseña para crear tu cuenta."
                    }
                    password != confirmPassword -> {
                        errorMessage = "Las contraseñas no coinciden."
                    }
                    else -> {
                        errorMessage = null
                        showRegisterDialog = true
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("¿Ya tienes una cuenta? ", fontSize = 14.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            BackButton(onClick = onBackToLoginClick)
        }

        Text("Registro destinado a integrantes de la comunidad CENAMAD.", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 4.dp))
    }
}

// -----------------------------------------------------------
// COMPONENTES REUTILIZABLES
// -----------------------------------------------------------
@Composable
fun CardContainer(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
        content = { Column(modifier = Modifier.padding(20.dp), content = content) }
    )
}

@Composable
fun InputField(label: String, value: String, placeholder: String, isPassword: Boolean = false, onValueChange: (String) -> Unit) {
    var passwordVisible by remember { mutableStateOf(false) }
    Column {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DarkText)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.LightGray) },
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, contentDescription = null, tint = Color.Gray)
                    }
                }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Volver a iniciar sesión", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryCyan)
    }
}

@Composable
fun SimpleModal(title: String, message: String, buttonText: String = "Aceptar", onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(buttonText, color = PrimaryCyan, fontWeight = FontWeight.Bold)
            }
        },
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkText) },
        text = { Text(message, fontSize = 14.sp, color = Color.DarkGray) },
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White
    )
}

@Composable
fun InfoCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = InfoBoxBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, contentDescription = null, tint = PrimaryCyan)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(2.dp))
                Text(description, fontSize = 13.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun PerfilUsuarioView(
    userEmail: String,
    onCerrarSesion: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CardContainer {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(PrimaryCyan, shape = androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Avatar",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = if (userEmail.contains("@")) userEmail.substringBefore("@").replace(".", " ").uppercase() else "USUARIO CENAMAD",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = if (userEmail.isNotBlank()) userEmail else "usuario@cenamad.cl",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Cuenta Activa",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = Color(0xFFE5E7EB))
            Spacer(modifier = Modifier.height(16.dp))

            Text("Información del Perfil", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(modifier = Modifier.height(12.dp))

            PerfilItem(label = "Rol Institucional", valor = "Investigador / Integrante CENAMAD")
            PerfilItem(label = "Institución", valor = "Pontificia Universidad Católica de Chile")
            PerfilItem(label = "Tipo de Acceso", valor = "Intranet Completa")
            PerfilItem(label = "Estado de Validación", valor = "Verificado")

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(text = "Cerrar sesión") {
                onCerrarSesion()
            }
        }

        InfoCard(
            icon = Icons.Outlined.Shield,
            title = "Sesión Segura",
            description = "Tu sesión permanecerá abierta en este dispositivo hasta que elijas cerrarla manualmente."
        )
    }
}

@Composable
fun PerfilItem(label: String, valor: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        Text(text = valor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DarkText)
    }
}
