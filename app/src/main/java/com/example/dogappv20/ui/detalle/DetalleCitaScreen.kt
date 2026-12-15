package com.example.dogappv20.ui.detalle

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.dogappv20.R
import com.example.dogappv20.model.Cita
import com.example.dogappv20.ui.theme.DogAppV20Theme

private val DarkGray = Color(0xFF22282F)
private val Pink = Color(0xFFF05861)
private val DarkBlue = Color(0xFF10223E)
private val GrayText = Color(0xFF5F6368)

private val ImageCardSize = 220.dp

/** HU 4.0: Ventana Detalle de la Cita. */
@Composable
fun DetalleCitaScreen(
    state: DetalleCitaState,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    consumeError: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            consumeError()
        }
    }
    val cita = state.cita

    // Criterio 1: fondo blanco
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.fillMaxSize()) {
            // Criterio 1: toolbar gris oscuro, esquinas inferiores curvas, flecha rosada
            // y nombre de la mascota (blanco, bold) en el centro
            Box(
                Modifier.fillMaxWidth()
                    .background(DarkGray, RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                    .statusBarsPadding().height(80.dp)
            ) {
                IconButton(onClick = onBack, Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) {
                    Icon(painterResource(R.drawable.ic_arrow_back_pink), "Atrás", tint = Color.Unspecified)
                }
                Text(
                    cita.nombreMascota,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 64.dp),
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 120.dp)
            ) {
                Box(Modifier.fillMaxWidth()) {
                    // Criterio 3: tarjeta blanca con los datos, DEBAJO de la tarjeta de la imagen
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = ImageCardSize / 2),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Box(Modifier.fillMaxWidth()) {
                            // Turno arriba a la derecha
                            Text(
                                "# ${cita.turno}", color = Pink, fontWeight = FontWeight.Bold,
                                fontSize = 14.sp, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                            )
                            Column(
                                Modifier.fillMaxWidth().padding(
                                    start = 20.dp, end = 20.dp,
                                    top = ImageCardSize / 2 + 16.dp, bottom = 24.dp
                                )
                            ) {
                                // Raza en negro y bold
                                Text(
                                    cita.raza, Modifier.fillMaxWidth(), color = Color.Black,
                                    fontWeight = FontWeight.Bold, fontSize = 24.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                // Descripción del síntoma
                                Text(
                                    cita.sintoma, Modifier.fillMaxWidth(), color = GrayText,
                                    fontSize = 18.sp, textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(12.dp))
                                // Línea delgada de color rosado
                                Box(Modifier.fillMaxWidth().height(1.dp).background(Pink))
                                Spacer(Modifier.height(16.dp))
                                Text("Propietario: ${cita.propietario}", color = Color.Black, fontSize = 18.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("Teléfono: ${cita.telefono}", color = Color.Black, fontSize = 18.sp)
                            }
                        }
                    }

                    // Criterio 2: tarjeta con elevación y esquinas redondeadas con la imagen de la
                    // mascota (con margen interno), encima de la tarjeta blanca
                    val paw = painterResource(R.drawable.ic_paw)
                    Card(
                        modifier = Modifier.align(Alignment.TopCenter).size(ImageCardSize),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        AsyncImage(
                            model = cita.imagenUrl.ifEmpty { null },
                            contentDescription = cita.nombreMascota,
                            placeholder = paw,
                            error = paw,
                            fallback = paw,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().padding(10.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            }
        }

        // Criterio 4: botón flotante rosado con ícono de eliminar, abajo a la izquierda
        FloatingActionButton(
            onClick = { if (!state.busy) onDelete() },
            containerColor = Pink,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(24.dp)
        ) {
            if (state.deleting) {
                CircularProgressIndicator(Modifier.size(24.dp), Color.White, strokeWidth = 2.dp)
            } else {
                Icon(painterResource(R.drawable.ic_delete), contentDescription = "Eliminar cita")
            }
        }

        // Criterio 5: botón flotante azul con ícono de editar, abajo a la derecha
        FloatingActionButton(
            onClick = { if (!state.busy) onEdit() },
            containerColor = DarkBlue,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(24.dp)
        ) {
            Icon(painterResource(R.drawable.ic_edit), contentDescription = "Editar cita")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DetalleCitaPreview() {
    DogAppV20Theme(dynamicColor = false) {
        DetalleCitaScreen(
            state = DetalleCitaState(
                cita = Cita(
                    id = "1", turno = 1, nombreMascota = "Cory", raza = "pitbull",
                    propietario = "Walter", telefono = "3045675518", sintoma = "Tiene garrapatas"
                )
            ),
            onBack = {}, onDelete = {}, onEdit = {}, consumeError = {}
        )
    }
}