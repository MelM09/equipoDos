package com.example.dogappv20.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dogappv20.R

@Composable
fun SplashScreen() {
    val motion = rememberInfiniteTransition(label = "Saludo")
    val tilt by motion.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "Inclinación de la cabeza"
    )
    Box(Modifier.fillMaxSize().background(Color(0xFF10223E)), contentAlignment = Alignment.Center) {
        Image(
            painterResource(R.drawable.dog_splash),
            contentDescription = null,
            modifier = Modifier.size(156.dp).graphicsLayer { rotationZ = tilt }
        )
        Text(
            "DogApp",
            modifier = Modifier.offset(y = 106.dp),
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp
        )
    }
}
