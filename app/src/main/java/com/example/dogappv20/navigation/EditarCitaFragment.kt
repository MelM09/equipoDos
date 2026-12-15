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
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.example.dogappv20.R
import com.example.dogappv20.model.ARG_CITA
import com.example.dogappv20.model.Cita
import com.example.dogappv20.ui.editarcita.EditarCitaScreen
import com.example.dogappv20.ui.editarcita.EditarCitaViewModel
import com.example.dogappv20.ui.theme.DogAppV20Theme
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 5.0: destino "editarCitaFragment". Se abre desde el Detalle con
 * findNavController().navigate(R.id.action_global_editarCita, bundleOf(ARG_CITA to cita)).
 */
@AndroidEntryPoint
class EditarCitaFragment : Fragment() {
    private val editar: EditarCitaViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        ComposeView(requireContext()).apply {
            val cita = BundleCompat.getSerializable(requireArguments(), ARG_CITA, Cita::class.java)
            if (cita != null) editar.start(cita)

            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                DogAppV20Theme {
                    val state by editar.state.collectAsStateWithLifecycle()
                    val context = LocalContext.current
                    // Criterio 8: tras guardar, vuelve al Home (que recarga la lista y muestra la cita modificada)
                    LaunchedEffect(state.saved) {
                        if (state.saved) {
                            Toast.makeText(context, "Cita actualizada", Toast.LENGTH_SHORT).show()
                            findNavController().popBackStack(R.id.homeFragment, false)
                        }
                    }
                    EditarCitaScreen(
                        state = state,
                        onBack = { findNavController().popBackStack() },  // criterio 1: vuelve al Detalle
                        onNombre = editar::changeNombre,
                        onRaza = editar::changeRaza,
                        onSelectRaza = editar::selectRaza,
                        onDismissSuggestions = editar::dismissSuggestions,
                        onPropietario = editar::changePropietario,
                        onTelefono = editar::changeTelefono,
                        onSave = editar::save,
                        consumeError = editar::consumeError
                    )
                }
            }
        }
}
