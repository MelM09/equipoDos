package com.example.dogappv20.ui.editarcita

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.example.dogappv20.R

private val DarkGray = Color(0xFF22282F)
private val Pink = Color(0xFFF05861)
private val Purple = Color(0xFF6650A4)
private val GrayText = Color(0xFF79747E)

/** HU 5.0: Ventana Editar Cita. */
@Composable
fun EditarCitaScreen(
    state: EditarCitaState,
    onBack: () -> Unit,
    onNombre: (String) -> Unit,
    onRaza: (String) -> Unit,
    onSelectRaza: (String) -> Unit,
    onDismissSuggestions: () -> Unit,
    onPropietario: (String) -> Unit,
    onTelefono: (String) -> Unit,
    onSave: () -> Unit,
    consumeError: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            consumeError()
        }
    }
    // Criterio 2: hint gris, borde morado al tomar el foco
    val colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
        disabledTextColor = Color.Black.copy(alpha = 0.6f),
        focusedBorderColor = Purple, unfocusedBorderColor = GrayText,
        focusedLabelColor = Purple, unfocusedLabelColor = GrayText,
        cursorColor = Purple
    )

    Column(Modifier.fillMaxSize().background(Color(0xFFFFF8FC))) {
        // Criterio 1: toolbar gris oscuro con esquinas inferiores curvas, flecha rosada y título centrado
        Box(
            Modifier.fillMaxWidth()
                .background(DarkGray, RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .statusBarsPadding().height(80.dp)
        ) {
            IconButton(onClick = onBack, Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) {
                Icon(painterResource(R.drawable.ic_arrow_back_pink), "Atrás", tint = Color.Unspecified)
            }
            Text(
                "Editar Cita", Modifier.align(Alignment.Center), color = Color.White,
                fontWeight = FontWeight.Bold, fontSize = 22.sp
            )
        }

        Column(
            Modifier.weight(1f).fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Campo(state.nombre, onNombre, "Nombre de la Mascota", colors, !state.saving,
                capitalization = KeyboardCapitalization.Words)
            Spacer(Modifier.height(20.dp))

            // Criterio 3: AutoCompleteTextView -> campo + menú con las razas que empiezan por lo escrito
            Box {
                Campo(state.raza, onRaza, "Raza", colors, !state.saving)
                DropdownMenu(
                    expanded = state.suggestions.isNotEmpty(),
                    onDismissRequest = onDismissSuggestions,
                    modifier = Modifier.background(Color.White),
                    properties = PopupProperties(focusable = false)
                ) {
                    state.suggestions.forEach { raza ->
                        DropdownMenuItem(
                            text = { Text(raza, color = Color.Black) },
                            onClick = { onSelectRaza(raza) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))

            Campo(state.propietario, onPropietario, "Nombre del Propietario", colors, !state.saving,
                capitalization = KeyboardCapitalization.Words)
            Spacer(Modifier.height(20.dp))

            Campo(state.telefono, onTelefono, "Teléfono", colors, !state.saving, keyboard = KeyboardType.Number)
            Spacer(Modifier.height(56.dp))

            // Criterios 6 y 7: botón rosado #F05861, inactivo mientras falte algún campo
            Button(
                onClick = onSave,
                enabled = state.enabled,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink, contentColor = Color.White,
                    disabledContainerColor = Pink.copy(alpha = 0.5f),
                    disabledContentColor = Color.Black.copy(alpha = 0.4f)
                )
            ) {
                if (state.saving) {
                    CircularProgressIndicator(Modifier.size(22.dp), Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(painterResource(R.drawable.ic_edit), contentDescription = null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Editar Cita", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun Campo(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    colors: TextFieldColors,
    enabled: Boolean,
    keyboard: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard, capitalization = capitalization),
        colors = colors
    )
}
