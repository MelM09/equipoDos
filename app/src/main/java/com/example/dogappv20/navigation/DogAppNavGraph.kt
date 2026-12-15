package com.example.dogappv20.navigation

import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.withResumed
import androidx.navigation.fragment.findNavController
import com.example.dogappv20.R
import com.example.dogappv20.ui.home.HomeScreen
import com.example.dogappv20.ui.login.LoginScreen
import com.example.dogappv20.ui.login.LoginViewModel
import com.example.dogappv20.ui.splash.SplashScreen
import com.example.dogappv20.ui.theme.DogAppV20Theme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

private const val SPLASH_DURATION_MS = 5_000L

// Each destination in nav_graph.xml owns its Compose view and its lifecycle.
private fun Fragment.screen(content: @Composable () -> Unit) =
    ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent { DogAppV20Theme { content() } }
    }

class SplashFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        screen {
            SplashScreen()
            var deadline by rememberSaveable { mutableLongStateOf(0L) }
            LaunchedEffect(Unit) {
                if (deadline == 0L) {
                    withFrameNanos { deadline = SystemClock.elapsedRealtime() + SPLASH_DURATION_MS }
                }
                delay(deadline - SystemClock.elapsedRealtime())
                viewLifecycleOwner.lifecycle.withResumed {
                    findNavController().navigate(R.id.action_splash_to_login)
                }
            }
        }
}

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private val login: LoginViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        screen {
            val state by login.state.collectAsStateWithLifecycle()
            LoginScreen(
                state = state,
                changeEmail = login::changeEmail,
                changePassword = login::changePassword,
                submit = login::submit,
                consumeError = login::consumeError,
            )
            LaunchedEffect(state.authenticated) {
                if (state.authenticated) {
                    viewLifecycleOwner.lifecycle.withResumed {
                        findNavController().navigate(R.id.action_login_to_home)
                    }
                }
            }
        }
}

class HomeFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        screen { HomeScreen() }
}
