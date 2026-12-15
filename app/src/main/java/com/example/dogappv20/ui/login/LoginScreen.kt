package com.example.dogappv20.ui.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dogappv20.R

private val titleFont = FontFamily(
    Font(
        googleFont = GoogleFont("Baloo 2"),
        fontProvider = GoogleFont.Provider(
            "com.google.android.gms.fonts", "com.google.android.gms", R.array.google_fonts_certs
        ),
        weight = FontWeight.ExtraBold
    )
)

@Composable
fun LoginScreen(
    state: LoginState,
    changeEmail: (String) -> Unit,
    changePassword: (String) -> Unit,
    submit: (Boolean) -> Unit,
    consumeError: () -> Unit
) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            consumeError()
        }
    }
    fun send(register: Boolean) {
        focus.clearFocus()
        submit(register)
    }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color(0xFF22282F)).safeDrawingPadding()
    ) {
        val imageSize = minOf(maxWidth * 0.53f, maxHeight * 0.28f, 240.dp)
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painterResource(R.drawable.login_dog), contentDescription = null,
                modifier = Modifier.align(Alignment.End).size(imageSize)
            )
            Text("DogApp", color = Color.White, fontSize = 50.sp, lineHeight = 60.sp,
                fontFamily = titleFont, fontWeight = FontWeight.ExtraBold)
            Column(
                Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedLabelColor = Color.White, unfocusedLabelColor = Color.White,
                    focusedBorderColor = Color.White, unfocusedBorderColor = Color(0xFF111820),
                    cursorColor = Color.White
                )
                Spacer(Modifier.height(36.dp))
                OutlinedTextField(
                    state.email, changeEmail, Modifier.fillMaxWidth(),
                    enabled = !state.loading, label = { Text("Email") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    colors = colors
                )
                Spacer(Modifier.height(34.dp))
                OutlinedTextField(
                    state.password, changePassword, Modifier.fillMaxWidth(),
                    enabled = !state.loading, label = { Text("Password") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                    colors = colors
                )
                Spacer(Modifier.height(52.dp))
                Button(
                    onClick = { send(false) }, enabled = state.enabled, shape = CircleShape,
                    modifier = Modifier.padding(horizontal = 14.dp).fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE36519), contentColor = Color.White,
                        disabledContainerColor = Color(0xFFFF8946), disabledContentColor = Color(0xFF88411E)
                    )
                ) {
                    if (state.loading && !state.registering) CircularProgressIndicator(Modifier.size(22.dp), Color.White)
                    else Text("Login", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(24.dp))
                TextButton(
                    onClick = { send(true) },
                    enabled = state.enabled,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.White,
                        disabledContentColor = Color.White.copy(alpha = 0.62f)
                    )
                ) {
                    if (state.registering) {
                        CircularProgressIndicator(Modifier.size(20.dp), Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(if (state.registering) "Creando cuenta…" else "Regístrate", fontSize = 21.sp)
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
