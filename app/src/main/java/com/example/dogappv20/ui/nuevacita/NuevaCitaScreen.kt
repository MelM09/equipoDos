package com.example.dogappv20.ui.nuevacita

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

/** HU 3.0: Ventana Nueva Cita. */
@Composable
fun NuevaCitaScreen(
    state: NuevaCitaState,
    onBack: () -> Unit,
    onNombre: (String) -> Unit,
    onRaza: (String) -> Unit,
    onSelectRaza: (String) -> Unit,
    onDismissSuggestions: () -> Unit,
    onPropietario: (String) -> Unit,
    onTelefono: (String) -> Unit,
    onSintoma: (String) -> Unit,
    onSave: () -> Unit,
    consumeError: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show() // Criterio 8
            consumeError()
        }
    }

    // Criterios 2 a 5: hint gris que sube al enfocar, borde morado con foco
    val colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
        disabledTextColor = Color.Black.copy(alpha = 0.6f),
        focusedBorderColor = Purple, unfocusedBorderColor = GrayText,
        focusedLabelColor = Purple, unfocusedLabelColor = GrayText,
        cursorColor = Purple
    )

    // Colores del spinner: texto gris mientras está en "Síntomas", negro cuando ya hay uno elegido
    val spinnerTextColor = if (state.sintoma.isEmpty()) GrayText else Color.Black
    val spinnerColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = spinnerTextColor, unfocusedTextColor = spinnerTextColor,
        disabledTextColor = spinnerTextColor.copy(alpha = 0.6f),
        focusedBorderColor = Purple, unfocusedBorderColor = GrayText,
        disabledBorderColor = GrayText,
        cursorColor = Purple
    )

    var spinnerOpen by remember { mutableStateOf(false) }

    // Criterio 1: fondo blanco
    Column(Modifier.fillMaxSize().background(Color.White)) {
        // Criterio 1: toolbar gris oscuro, esquinas inferiores curvas, flecha rosada, título blanco bold centrado
        Box(
            Modifier.fillMaxWidth()
                .background(DarkGray, RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .statusBarsPadding().height(80.dp)
        ) {
            IconButton(onClick = onBack, Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) {
                Icon(painterResource(R.drawable.ic_arrow_back_pink), "Atrás", tint = Color.Unspecified)
            }
            Text(
                "Nueva Cita", Modifier.align(Alignment.Center), color = Color.White,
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

            // Criterio 3: campo con menú de razas que empiezan por lo escrito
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
            Spacer(Modifier.height(20.dp))

            // Criterio 6: Spinner con "Síntomas" por defecto y lista fija
            Box {
                OutlinedTextField(
                    value = state.sintoma.ifEmpty { SINTOMA_POR_DEFECTO },
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_arrow_drop_down),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    },
                    colors = spinnerColors
                )
                if (!state.saving) {
                    Box(Modifier.matchParentSize().clickable { spinnerOpen = true })
                }
                DropdownMenu(
                    expanded = spinnerOpen,
                    onDismissRequest = { spinnerOpen = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    (listOf(SINTOMA_POR_DEFECTO) + SINTOMAS).forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item, color = Color.Black) },
                            onClick = {
                                onSintoma(if (item == SINTOMA_POR_DEFECTO) "" else item)
                                spinnerOpen = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(48.dp))

            // Criterios 7 y 9: botón #F05861 redondeado, ícono a la izquierda, inactivo si falta un campo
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
                    Icon(painterResource(R.drawable.ic_save), contentDescription = null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Guardar Cita", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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