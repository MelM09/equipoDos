package com.example.dogappv20.navigation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.example.dogappv20.R
import com.example.dogappv20.model.ARG_CITA
import com.example.dogappv20.ui.home.HomeScreen
import com.example.dogappv20.ui.home.HomeViewModel
import com.example.dogappv20.ui.theme.DogAppV20Theme
import dagger.hilt.android.AndroidEntryPoint

/** HU 2.0: destino "homeFragment" del nav_graph. Aloja HomeScreen (Compose). */
@AndroidEntryPoint
class HomeFragment : Fragment() {
    private val home: HomeViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                DogAppV20Theme {
                    val state by home.state.collectAsStateWithLifecycle()
                    // Cada vez que se vuelve al Home (tras crear, editar o eliminar) se recarga la lista
                    LaunchedEffect(Unit) { home.loadCitas() }
                    HomeScreen(
                        state = state,
                        onAddClick = { go(R.id.action_home_to_nueva) },
                        onCitaClick = { cita -> go(R.id.action_home_to_detalle, bundleOf(ARG_CITA to cita)) },
                        consumeError = home::consumeError
                    )
                }
            }
        }

    // Evita el crash por doble toque: solo navega si todavía estamos en el Home
    private fun go(action: Int, args: Bundle? = null) {
        val nav = findNavController()
        if (nav.currentDestination?.id == R.id.homeFragment) nav.navigate(action, args)
    }
}
