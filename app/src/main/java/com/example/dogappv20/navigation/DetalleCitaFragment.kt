package com.example.dogappv20.navigation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.example.dogappv20.R
import com.example.dogappv20.model.ARG_CITA
import com.example.dogappv20.model.Cita
import com.example.dogappv20.ui.detalle.DetalleCitaScreen
import com.example.dogappv20.ui.detalle.DetalleCitaViewModel
import com.example.dogappv20.ui.theme.DogAppV20Theme
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 4.0: destino "detalleCitaFragment". Se abre desde el Home con
 * navigate(R.id.action_home_to_detalle, bundleOf(ARG_CITA to cita)).
 */
@AndroidEntryPoint
class DetalleCitaFragment : Fragment() {
    private val detalle: DetalleCitaViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        ComposeView(requireContext()).apply {
            val cita = BundleCompat.getSerializable(requireArguments(), ARG_CITA, Cita::class.java)
            if (cita != null) detalle.start(cita)

            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                DogAppV20Theme {
                    val state by detalle.state.collectAsStateWithLifecycle()
                    val context = LocalContext.current

                    // Criterio 6: cada vez que se muestra la ventana (incluso al volver desde
                    // Editar con la flecha atrás) se leen los datos actuales de Firestore
                    LaunchedEffect(Unit) { detalle.refresh() }

                    // Criterio 4: tras eliminar, vuelve al Home (que recarga la lista sin esa cita)
                    LaunchedEffect(state.deleted, state.notFound) {
                        if (state.deleted) {
                            Toast.makeText(context, "Cita eliminada", Toast.LENGTH_SHORT).show()
                        }
                        if (state.deleted || state.notFound) {
                            findNavController().popBackStack(R.id.homeFragment, false)
                        }
                    }

                    DetalleCitaScreen(
                        state = state,
                        onBack = { findNavController().popBackStack() }, // Criterio 1: vuelve a HU 2.0
                        onDelete = detalle::delete,
                        // Criterio 5: abre HU 5.0 con la cita actual
                        onEdit = { goToEditar(state.cita) },
                        consumeError = detalle::consumeError
                    )
                }
            }
        }

    // Evita abrir dos veces Editar por doble toque: solo navega si todavía estamos en el Detalle
    private fun goToEditar(cita: Cita) {
        val nav = findNavController()
        if (nav.currentDestination?.id == R.id.detalleCitaFragment) {
            nav.navigate(R.id.action_global_editarCita, bundleOf(ARG_CITA to cita))
        }
    }
}