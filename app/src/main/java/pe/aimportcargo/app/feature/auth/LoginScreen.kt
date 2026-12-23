package pe.aimportcargo.app.feature.auth

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import pe.aimportcargo.app.core.firebase.FirebaseBootstrap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (role: String) -> Unit,
    onNavigateToSetup: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Iniciar Sesión, 1 = Registrarse
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var supervisorCode by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var selectedRole by remember { mutableStateOf("REPARTIDOR") } // REPARTIDOR, SUPERVISOR, DEVOLUCION
    var roleComboExpanded by remember { mutableStateOf(false) }
    val rolesList = listOf("REPARTIDOR", "SUPERVISOR", "DEVOLUCION")

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    var showTruckLoadingScreen by remember { mutableStateOf(false) }
    var pendingRole by remember { mutableStateOf("") }

    var failedAttempts by remember { mutableIntStateOf(0) }
    var isLockedOut by remember { mutableStateOf(false) }
    var lockoutSecondsLeft by remember { mutableIntStateOf(0) }

    LaunchedEffect(isLockedOut) {
        if (isLockedOut) {
            lockoutSecondsLeft = 30
            while (lockoutSecondsLeft > 0) {
                delay(1000)
                lockoutSecondsLeft--
            }
            isLockedOut = false
            failedAttempts = 0
        }
    }

    // PANTALLA DE CARGA DEL CAMIÓN GIRANDO AL INICIAR SESIÓN / REGISTRARSE
    if (showTruckLoadingScreen) {
        val infiniteTransition = rememberInfiniteTransition()
        val rotationAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )

        LaunchedEffect(Unit) {
            delay(2500) // 2.5 segundos de pantalla de carga animada del camión
            onLoginSuccess(pendingRole)
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .graphicsLayer { rotationZ = rotationAngle },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = "Cargando camión A Import Cargo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(75.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "🚚 Cargando sistema A Import Cargo...",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Sincronizando datos con Firebase y preparando entorno...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))

                LinearProgressIndicator(
                    modifier = Modifier.width(220.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        return
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(16.dp))

            Icon(
                imageVector = Icons.Default.LocalShipping,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "A Import Cargo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Sistema de Gestión · Courier y Última Milla",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = {
                                selectedTab = 0
                                errorMessage = null
                                successMessage = null
                            },
                            text = { Text("Iniciar Sesión", fontWeight = FontWeight.SemiBold) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = {
                                selectedTab = 1
                                errorMessage = null
                                successMessage = null
                            },
                            text = { Text("Registrarse", fontWeight = FontWeight.SemiBold) }
                        )
                    }

                    Text(
                        text = if (selectedTab == 0) "Ingresa a tu cuenta" else "Crear nueva cuenta en Firebase",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    // COMBOBOX DE SELECCIÓN DE ROL DE USUARIO
                    ExposedDropdownMenuBox(
                        expanded = roleComboExpanded,
                        onExpandedChange = { roleComboExpanded = !roleComboExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedRole,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Rol de Usuario en la App") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleComboExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = roleComboExpanded,
                            onDismissRequest = { roleComboExpanded = false }
                        ) {
                            rolesList.forEach { r ->
                                DropdownMenuItem(
                                    text = { Text(r, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        selectedRole = r
                                        roleComboExpanded = false
                                        errorMessage = null
                                    }
                                )
                            }
                        }
                    }

                    // Campo Nombre (solo en registro)
                    if (selectedTab == 1) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nombre completo") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // Campo Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo electrónico") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    // Campo Contraseña
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    // Campo Confirmar Contraseña (solo en registro)
                    if (selectedTab == 1) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirmar contraseña") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                    }

                    // CAMPO OBLIGATORIO DE CREDENCIAL EXCLUSIVA DE SUPERVISOR
                    if (selectedRole == "SUPERVISOR") {
                        OutlinedTextField(
                            value = supervisorCode,
                            onValueChange = { supervisorCode = it },
                            label = { Text("Clave de Autorización de Supervisor") },
                            placeholder = { Text("SUPERVISOR2026") },
                            leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                    }

                    if (!FirebaseBootstrap.isConfigured()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "⚠️ Falta app/google-services.json en el proyecto",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Súbelo en la carpeta app/ para iniciar sesión con tu cuenta real de Firebase, o ingresa abajo en Modo Demo para probar la app sin Firebase.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        errorMessage = null
                                        if (selectedRole == "SUPERVISOR") {
                                            val cleanCode = supervisorCode.trim().uppercase()
                                            if (cleanCode != "SUPERVISOR2026" && cleanCode != "9988") {
                                                errorMessage = "❌ Clave de supervisor incorrecta. Ingrese la clave autorizada: SUPERVISOR2026"
                                                return@Button
                                            }
                                        }
                                        pendingRole = when (selectedRole) {
                                            "SUPERVISOR" -> "supervisor"
                                            "DEVOLUCION" -> "devolucion"
                                            else -> "courier"
                                        }
                                        showTruckLoadingScreen = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text("🚀 Ingresar en Modo Demo (Prueba Offline)")
                                }
                                TextButton(
                                    onClick = onNavigateToSetup,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text("Ver guía de configuración Firebase", color = MaterialTheme.colorScheme.onErrorContainer)
                                }
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (successMessage != null) {
                        Text(
                            text = successMessage!!,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val role = when (selectedRole) {
                        "SUPERVISOR" -> "supervisor"
                        "DEVOLUCION" -> "devolucion"
                        else -> "courier"
                    }
                    val roleNameConst = selectedRole

                    Button(
                        onClick = {
                            if (isLockedOut) {
                                errorMessage = "⚠️ Bloqueo de seguridad activo. Espera ${lockoutSecondsLeft}s antes de reintentar."
                                return@Button
                            }

                            errorMessage = null
                            successMessage = null

                            // VALIDACIÓN DE CLAVE EXCLUSIVA DE SUPERVISOR
                            if (selectedRole == "SUPERVISOR") {
                                val cleanCode = supervisorCode.trim().uppercase()
                                if (cleanCode != "SUPERVISOR2026" && cleanCode != "9988") {
                                    errorMessage = "❌ Clave de supervisor incorrecta. Ingrese la clave autorizada: SUPERVISOR2026"
                                    return@Button
                                }
                            }

                            if (!FirebaseBootstrap.isConfigured()) {
                                errorMessage = "⚠️ Falta app/google-services.json en el proyecto. Súbelo en la carpeta app/ o presiona 'Ingresar en Modo Demo'."
                                return@Button
                            }

                            if (selectedTab == 0) {
                                // INICIAR SESIÓN ESTRICTO CON FIREBASE AUTH Y FIRESTORE
                                if (email.isBlank() || password.isBlank()) {
                                    errorMessage = "Por favor ingresa correo y contraseña."
                                    return@Button
                                }
                                isLoading = true
                                try {
                                    val auth = FirebaseAuth.getInstance()
                                    auth.signInWithEmailAndPassword(email.trim(), password)
                                        .addOnSuccessListener { authResult ->
                                            failedAttempts = 0
                                            val uid = authResult.user?.uid ?: ""
                                            // Leer y respetar SIEMPRE el rol del usuario guardado en Firestore
                                            FirebaseFirestore.getInstance().collection("usuarios").document(uid).get()
                                                .addOnSuccessListener { doc ->
                                                    isLoading = false
                                                    if (doc != null && doc.exists()) {
                                                        val activo = doc.getBoolean("activo") ?: true
                                                        val firestoreRol = doc.getString("rol")?.uppercase() ?: selectedRole.uppercase()
                                                        val selectedRolUpper = selectedRole.uppercase()

                                                        val isSupervisorMatch = (selectedRolUpper.contains("SUPERVISOR") || selectedRolUpper.contains("ADMIN")) && 
                                                                                (firestoreRol.contains("SUPERVISOR") || firestoreRol.contains("ADMIN"))

                                                        val isDevolucionMatch = selectedRolUpper.contains("DEVOLUCION") && firestoreRol.contains("DEVOLUCION")

                                                        val isCourierMatch = (selectedRolUpper.contains("REPARTIDOR") || selectedRolUpper.contains("COURIER")) && 
                                                                             (!firestoreRol.contains("SUPERVISOR") && !firestoreRol.contains("ADMIN") && !firestoreRol.contains("DEVOLUCION"))

                                                        if (!isSupervisorMatch && !isDevolucionMatch && !isCourierMatch) {
                                                            auth.signOut()
                                                            errorMessage = "❌ Rol no coincidente: Tu cuenta tiene asignado el rol '${firestoreRol}'. Por favor selecciona '${firestoreRol}' en la casilla para ingresar."
                                                            return@addOnSuccessListener
                                                        }

                                                        if (activo) {
                                                            val determinedRole = when {
                                                                firestoreRol.contains("SUPERVISOR") || firestoreRol.contains("ADMIN") -> "supervisor"
                                                                firestoreRol.contains("DEVOLUCION") -> "devolucion"
                                                                else -> "courier"
                                                            }
                                                            pendingRole = determinedRole
                                                            showTruckLoadingScreen = true
                                                        } else {
                                                            auth.signOut()
                                                            errorMessage = "❌ Tu cuenta ha sido desactivada por el administrador."
                                                        }
                                                    } else {
                                                        // Si el usuario existe en Auth pero aún no en Firestore, crearlo automáticamente
                                                        val userMap = hashMapOf(
                                                            "uid" to uid,
                                                            "nombre" to email.substringBefore("@"),
                                                            "email" to email.trim(),
                                                            "rol" to roleNameConst,
                                                            "activo" to true,
                                                            "fechaCreacion" to FieldValue.serverTimestamp()
                                                        )
                                                        FirebaseFirestore.getInstance().collection("usuarios").document(uid).set(userMap)
                                                            .addOnCompleteListener {
                                                                isLoading = false
                                                                pendingRole = role
                                                                showTruckLoadingScreen = true
                                                            }
                                                    }
                                                }
                                                .addOnFailureListener {
                                                    isLoading = false
                                                    pendingRole = role
                                                    showTruckLoadingScreen = true
                                                }
                                        }
                                        .addOnFailureListener { exc ->
                                            isLoading = false
                                            failedAttempts++
                                            if (failedAttempts >= 5) {
                                                isLockedOut = true
                                                errorMessage = "⚠️ Demasiados intentos fallidos (5/5). Bloqueo de seguridad activado por 30 segundos."
                                            } else {
                                                errorMessage = "❌ Credenciales inválidas. Intentos restantes: ${5 - failedAttempts}"
                                            }
                                        }
                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "❌ Error inesperado: ${e.localizedMessage}"
                                }
                            } else {
                                // REGISTRARSE
                                if (name.isBlank()) {
                                    errorMessage = "Ingresa tu nombre completo."
                                    return@Button
                                }
                                if (email.isBlank() || !email.contains("@")) {
                                    errorMessage = "Ingresa un correo electrónico válido."
                                    return@Button
                                }
                                if (password.length < 6) {
                                    errorMessage = "La contraseña debe tener al menos 6 caracteres."
                                    return@Button
                                }
                                if (password != confirmPassword) {
                                    errorMessage = "Las contraseñas no coinciden."
                                    return@Button
                                }

                                isLoading = true
                                try {
                                    val auth = FirebaseAuth.getInstance()
                                    auth.createUserWithEmailAndPassword(email.trim(), password)
                                        .addOnSuccessListener { result ->
                                            val uid = result.user?.uid ?: ""
                                            val userMap = hashMapOf(
                                                "uid" to uid,
                                                "nombre" to name.trim(),
                                                "email" to email.trim(),
                                                "rol" to roleNameConst,
                                                "activo" to true,
                                                "fechaCreacion" to FieldValue.serverTimestamp()
                                            )

                                            // GUARDAR DE MANERA ASÍNCRONA Y ESPERAR CONFIRMACIÓN DE FIRESTORE
                                            FirebaseFirestore.getInstance()
                                                .collection("usuarios")
                                                .document(uid)
                                                .set(userMap)
                                                .addOnSuccessListener {
                                                    isLoading = false
                                                    successMessage = "¡Cuenta creada en Firebase Auth y Firestore con éxito!"
                                                    pendingRole = role
                                                    showTruckLoadingScreen = true
                                                }
                                                .addOnFailureListener { exc ->
                                                    isLoading = false
                                                    errorMessage = "❌ Error al guardar en Firestore: ${exc.localizedMessage}"
                                                }
                                        }
                                        .addOnFailureListener { exc ->
                                            isLoading = false
                                            val msg = exc.localizedMessage ?: ""
                                            if (msg.contains("email-already-in-use")) {
                                                errorMessage = "Este correo ya está registrado en Firebase. Inicia sesión."
                                            } else {
                                                errorMessage = "❌ Error al registrar en Firebase Auth: $msg"
                                            }
                                        }
                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "❌ Error: ${e.localizedMessage}"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = if (selectedTab == 0) "Ingresar" else "Crear Cuenta en Firebase",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
