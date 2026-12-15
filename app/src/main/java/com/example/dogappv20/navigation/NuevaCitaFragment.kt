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
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.example.dogappv20.R
import com.example.dogappv20.ui.nuevacita.NuevaCitaScreen
import com.example.dogappv20.ui.nuevacita.NuevaCitaViewModel
import com.example.dogappv20.ui.theme.DogAppV20Theme
import dagger.hilt.android.AndroidEntryPoint

/** HU 3.0: destino "nuevaCitaFragment". Se abre desde el Home con R.id.action_home_to_nueva. */
@AndroidEntryPoint
class NuevaCitaFragment : Fragment() {
    private val nueva: NuevaCitaViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                DogAppV20Theme {
                    val state by nueva.state.collectAsStateWithLifecycle()
                    val context = LocalContext.current
                    // Criterio 10: tras guardar vuelve al Home, que recarga la lista desde Firestore
                    LaunchedEffect(state.saved) {
                        if (state.saved) {
                            Toast.makeText(context, "Cita guardada", Toast.LENGTH_SHORT).show()
                            findNavController().popBackStack(R.id.homeFragment, false)
                        }
                    }
                    NuevaCitaScreen(
                        state = state,
                        onBack = { findNavController().popBackStack() }, // Criterio 1: vuelve a HU 2.0
                        onNombre = nueva::changeNombre,
                        onRaza = nueva::changeRaza,
                        onSelectRaza = nueva::selectRaza,
                        onDismissSuggestions = nueva::dismissSuggestions,
                        onPropietario = nueva::changePropietario,
                        onTelefono = nueva::changeTelefono,
                        onSintoma = nueva::selectSintoma,
                        onSave = nueva::save,
                        consumeError = nueva::consumeError
                    )
                }
            }
        }
}