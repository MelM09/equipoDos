package com.example.dogappv20.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.FirebaseApp

@Composable
fun LoginScreen(model: LoginViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val configured = remember(context) { FirebaseApp.getApps(context).isNotEmpty() }
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFF984D))) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFF292B32)).safeDrawingPadding()
                .imePadding().verticalScroll(rememberScrollState()).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            Text("DogApp", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                state.email, model::changeEmail, Modifier.fillMaxWidth(),
                label = { Text("Email") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            OutlinedTextField(
                state.password, model::changePassword, Modifier.fillMaxWidth(),
                label = { Text("Password") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
            Button(
                onClick = { model.submit(false) }, enabled = configured && state.enabled,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Login") }
            TextButton(onClick = { model.submit(true) }, enabled = configured && state.enabled) {
                Text("Regístrate", color = Color.White)
            }
            if (!configured) Text("Acceso pendiente de configurar Firebase", color = Color.LightGray)
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}
