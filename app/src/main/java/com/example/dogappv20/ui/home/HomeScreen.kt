package com.example.dogappv20.ui.home

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Card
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.dogappv20.R
import com.example.dogappv20.model.Cita

private val DarkGray = Color(0xFF22282F)
private val Pink = Color(0xFFF05861)
private val GrayText = Color(0xFF5F6368)

/** HU 2.0: Home Administrador de Citas. */
@Composable
fun HomeScreen(
    state: HomeState,
    onAddClick: () -> Unit,
    onCitaClick: (Cita) -> Unit,
    consumeError: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            consumeError()
        }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFFFFF8FC))) {
        Column(Modifier.fillMaxSize()) {
            // Criterio 2: header gris oscuro con la esquina inferior izquierda curva
            Row(
                Modifier.fillMaxWidth()
                    .background(DarkGray, RoundedCornerShape(bottomStart = 48.dp))
                    .statusBarsPadding().padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Administrador de Citas", Modifier.weight(1f), color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 24.sp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.drawable.dog_splash), null, Modifier.size(80.dp))
                    Text("DogApp", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            when {
                state.citas.isEmpty() && !state.loaded -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator(color = Pink)
                }
                state.citas.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("No hay citas registradas", color = GrayText, fontSize = 16.sp)
                }
                else -> LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.citas, key = { it.id }) { cita ->
                        CitaItem(cita, onClick = { onCitaClick(cita) })
                    }
                }
            }
        }

        // Criterio 4: botón flotante rosado #F05861 abajo a la derecha
        FloatingActionButton(
            onClick = onAddClick,
            containerColor = Pink,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(24.dp)
        ) {
            Icon(painterResource(R.drawable.ic_add), contentDescription = "Agregar cita")
        }
    }
}

/** Criterio 3: tarjeta blanca, bordes redondeados y elevación; imagen circular, nombre, síntoma y turno. */
@Composable
private fun CitaItem(cita: Cita, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(Modifier.fillMaxWidth().padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val paw = painterResource(R.drawable.ic_paw)
                AsyncImage(
                    model = cita.imagenUrl.ifEmpty { null },
                    contentDescription = cita.nombreMascota,
                    placeholder = paw,
                    error = paw,
                    fallback = paw,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(CircleShape)
                )
                Column(Modifier.weight(1f).padding(start = 16.dp, end = 40.dp)) {
                    Text(
                        cita.nombreMascota, color = Color.Black, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(cita.sintoma, color = GrayText, fontSize = 14.sp)
                }
            }
            Text(
                "# ${cita.turno}", color = Pink, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}
