package com.example.dogappv20.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dogappv20.R

@Composable
fun HomeScreen() {
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Row(
            Modifier.fillMaxWidth()
                .background(Color(0xFF22282F), RoundedCornerShape(bottomStart = 48.dp))
                .statusBarsPadding().padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Administrador de Citas", Modifier.weight(1f), color = Color.White,
                fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.dog_splash), null, Modifier.size(80.dp))
                Text("DogApp", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
