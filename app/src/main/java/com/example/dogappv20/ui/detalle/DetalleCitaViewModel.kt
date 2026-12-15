package com.example.dogappv20.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogappv20.data.CitaRepository
import com.example.dogappv20.model.Cita
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetalleCitaState(
    val cita: Cita = Cita(),
    val loading: Boolean = false,
    val deleting: Boolean = false,
    /** Criterio 4: true cuando la cita ya se eliminó de Firestore. */
    val deleted: Boolean = false,
    /** true si al recargar, la cita ya no existe en Firestore. */
    val notFound: Boolean = false,
    val error: String? = null
) {
    /** Bloquea los botones mientras se elimina. */
    val busy get() = deleting || deleted
}

@HiltViewModel
class DetalleCitaViewModel @Inject constructor(
    private val citas: CitaRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(DetalleCitaState())
    val state = mutableState.asStateFlow()

    private var started = false

    /**
     * Muestra de inmediato la cita que llega del Home (solo la primera vez, sobrevive a rotaciones).
     * Luego refresh() la reemplaza con los datos reales de Firestore.
     */
    fun start(cita: Cita) {
        if (started) return
        started = true
        mutableState.update { it.copy(cita = cita) }
    }

    /** Criterio 6: la información sale de la base de datos Firestore. */
    fun refresh() {
        val current = state.value
        if (current.cita.id.isBlank() || current.deleting || current.deleted) return
        mutableState.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                val fresh = citas.getCita(current.cita.id)
                if (fresh == null) {
                    mutableState.update {
                        it.copy(loading = false, notFound = true, error = "La cita ya no existe")
                    }
                } else {
                    mutableState.update { it.copy(cita = fresh, loading = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Si falla la red se siguen mostrando los datos que llegaron del Home
                mutableState.update {
                    it.copy(loading = false, error = e.message ?: "No se pudo cargar la cita")
                }
            }
        }
    }

    /** Criterio 4: elimina la cita de Firestore (sin diálogo de confirmación). */
    fun delete() {
        val current = state.value
        if (current.cita.id.isBlank() || current.deleting || current.deleted) return
        mutableState.update { it.copy(deleting = true, error = null) }
        viewModelScope.launch {
            try {
                citas.deleteCita(current.cita.id)
                mutableState.update { it.copy(deleting = false, deleted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutableState.update {
                    it.copy(deleting = false, error = e.message ?: "No se pudo eliminar la cita")
                }
            }
        }
    }

    fun consumeError() {
        mutableState.update { it.copy(error = null) }
    }
}