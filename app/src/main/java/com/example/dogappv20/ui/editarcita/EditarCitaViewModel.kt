package com.example.dogappv20.ui.editarcita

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

data class EditarCitaState(
    val nombre: String = "",
    val raza: String = "",
    val propietario: String = "",
    val telefono: String = "",
    val suggestions: List<String> = emptyList(),
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
) {
    /** HU 5.0 criterios 6 y 7: el botón solo se habilita con los cuatro campos diligenciados. */
    val enabled get() =
        nombre.isNotBlank() && raza.isNotBlank() && propietario.isNotBlank() &&
            telefono.isNotBlank() && !saving && !saved
}

@HiltViewModel
class EditarCitaViewModel @Inject constructor(
    private val citas: CitaRepository,
    private val dogs: DogRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(EditarCitaState())
    val state = mutableState.asStateFlow()

    private var original: Cita? = null
    private var suggestionsJob: Job? = null

    /** Precarga los datos de la cita que viene del detalle (solo la primera vez, sobrevive a rotaciones). */
    fun start(cita: Cita) {
        if (original != null) return
        original = cita
        mutableState.value = EditarCitaState(
            nombre = cita.nombreMascota.take(15),
            raza = cita.raza,
            propietario = cita.propietario.take(30),
            telefono = cita.telefono.filter { it.isDigit() }.take(10)
        )
    }

    fun changeNombre(value: String) {
        mutableState.update { it.copy(nombre = value.take(15), error = null) }
    }

    fun changePropietario(value: String) {
        mutableState.update { it.copy(propietario = value.take(30), error = null) }
    }

    fun changeTelefono(value: String) {
        mutableState.update { it.copy(telefono = value.filter { char -> char.isDigit() }.take(10), error = null) }
    }

    /** Criterio 3: AutoComplete de razas (API dog.ceo con Retrofit) a partir de 2 letras. */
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

    fun consumeError() {
        mutableState.update { it.copy(error = null) }
    }

    /** Criterio 8: modifica la cita en Firestore. Si la raza cambió, busca una imagen nueva de esa raza. */
    fun save() {
        val cita = original ?: return
        val input = state.value
        if (!input.enabled) return
        mutableState.update { it.copy(saving = true, suggestions = emptyList(), error = null) }
        viewModelScope.launch {
            try {
                val raza = input.raza.trim()
                val imagen = if (raza.equals(cita.raza, ignoreCase = true) && cita.imagenUrl.isNotEmpty()) {
                    cita.imagenUrl
                } else {
                    imageFor(raza)
                }
                citas.updateCita(
                    cita.copy(
                        nombreMascota = input.nombre.trim(),
                        raza = raza,
                        propietario = input.propietario.trim(),
                        telefono = input.telefono,
                        imagenUrl = imagen
                    )
                )
                mutableState.update { it.copy(saving = false, saved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutableState.update {
                    it.copy(saving = false, error = e.message ?: "No se pudo actualizar la cita")
                }
            }
        }
    }

    // Si la API no tiene la raza (404) o no hay red, la cita se guarda igual y la UI muestra un placeholder.
    private suspend fun imageFor(raza: String): String =
        try {
            dogs.image(raza)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ""
        }
}
