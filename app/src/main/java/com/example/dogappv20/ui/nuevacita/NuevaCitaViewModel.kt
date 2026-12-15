package com.example.dogappv20.ui.nuevacita

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogappv20.data.CitaRepository
import com.example.dogappv20.data.DogRepository
import com.example.dogappv20.model.Cita
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** HU 3.0 criterio 6: lista "quemada" de síntomas (no viene de una API). */
val SINTOMAS = listOf(
    "Solo duerme", "No come", "Fractura extremidad",
    "Tiene pulgas", "Tiene garrapatas", "Bota demasiado pelo"
)
const val SINTOMA_POR_DEFECTO = "Síntomas"
const val MSG_SELECCIONA_SINTOMA = "Selecciona un síntoma"

data class NuevaCitaState(
    val nombre: String = "",
    val raza: String = "",
    val propietario: String = "",
    val telefono: String = "",
    /** Vacío = sigue seleccionado el ítem por defecto "Síntomas". */
    val sintoma: String = "",
    val suggestions: List<String> = emptyList(),
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
) {
    /** Criterios 7 y 9: el botón se habilita con los cuatro campos diligenciados. */
    val enabled get() =
        nombre.isNotBlank() && raza.isNotBlank() && propietario.isNotBlank() &&
                telefono.isNotBlank() && !saving && !saved
}

@HiltViewModel
class NuevaCitaViewModel @Inject constructor(
    private val citas: CitaRepository,
    private val dogs: DogRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(NuevaCitaState())
    val state = mutableState.asStateFlow()

    private var suggestionsJob: Job? = null

    /** Criterio 2: máximo 15 caracteres. */
    fun changeNombre(value: String) {
        mutableState.update { it.copy(nombre = value.take(15), error = null) }
    }

    /** Criterio 3: AutoComplete con la API dog.ceo (razas que empiezan por lo escrito). */
    fun changeRaza(value: String) {
        mutableState.update { it.copy(raza = value, error = null) }
        suggestionsJob?.cancel()
        suggestionsJob = viewModelScope.launch {
            val found = try {
                dogs.suggestions(value)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
            mutableState.update { it.copy(suggestions = found.take(8)) }
        }
    }

    fun selectRaza(raza: String) {
        suggestionsJob?.cancel()
        mutableState.update { it.copy(raza = raza, suggestions = emptyList()) }
    }

    fun dismissSuggestions() {
        mutableState.update { it.copy(suggestions = emptyList()) }
    }

    /** Criterio 4: máximo 30 caracteres. */
    fun changePropietario(value: String) {
        mutableState.update { it.copy(propietario = value.take(30), error = null) }
    }

    /** Criterio 5: solo números, máximo 10. */
    fun changeTelefono(value: String) {
        mutableState.update { it.copy(telefono = value.filter { c -> c.isDigit() }.take(10), error = null) }
    }

    fun selectSintoma(value: String) {
        mutableState.update { it.copy(sintoma = value, error = null) }
    }

    fun consumeError() {
        mutableState.update { it.copy(error = null) }
    }

    /**
     * Criterio 8: sin síntoma seleccionado muestra "Selecciona un síntoma".
     * Criterio 10: guarda en Firestore (con imagen de la raza) y marca saved = true.
     */
    fun save() {
        val input = state.value
        if (!input.enabled) return
        if (input.sintoma.isEmpty()) {
            mutableState.update { it.copy(error = MSG_SELECCIONA_SINTOMA) }
            return
        }
        mutableState.update { it.copy(saving = true, suggestions = emptyList(), error = null) }
        viewModelScope.launch {
            try {
                val raza = input.raza.trim()
                citas.saveCita(
                    Cita(
                        nombreMascota = input.nombre.trim(),
                        raza = raza,
                        propietario = input.propietario.trim(),
                        telefono = input.telefono,
                        sintoma = input.sintoma,
                        imagenUrl = imageFor(raza)
                    )
                )
                mutableState.update { it.copy(saving = false, saved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutableState.update {
                    it.copy(saving = false, error = e.message ?: "No se pudo guardar la cita")
                }
            }
        }
    }

    // Si la API no tiene la raza o no hay red, la cita se guarda igual (Home muestra un placeholder).
    private suspend fun imageFor(raza: String): String =
        try {
            dogs.image(raza)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ""
        }
}