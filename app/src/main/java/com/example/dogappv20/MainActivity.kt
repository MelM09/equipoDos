package com.example.dogappv20

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dogappv20.ui.home.HomeScreen
import com.example.dogappv20.ui.login.LoginScreen
import com.example.dogappv20.ui.login.LoginViewModel
import com.example.dogappv20.ui.splash.SplashScreen
import com.example.dogappv20.ui.theme.DogAppV20Theme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

private const val SPLASH_DURATION_MS = 5_000L

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            DogAppV20Theme {
                var finished by rememberSaveable { mutableStateOf(false) }
                if (finished) {
                    val login: LoginViewModel = viewModel()
                    val state by login.state.collectAsStateWithLifecycle()
                    if (state.authenticated) {
                        HomeScreen()
                    } else {
                        LoginScreen(state, login::changeEmail, login::changePassword, login::submit, login::consumeError)
                    }
                } else {
                    SplashScreen()
                    var deadline by rememberSaveable { mutableLongStateOf(0L) }
                    LaunchedEffect(Unit) {
                        if (deadline == 0L) {
                            withFrameNanos { deadline = SystemClock.elapsedRealtime() + SPLASH_DURATION_MS }
                        }
                        delay(deadline - SystemClock.elapsedRealtime())
                        finished = true
                    }
                }
            }
        }
    }
}
