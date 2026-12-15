package com.example.dogappv20.ui.home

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

data class HomeState(
    val citas: List<Cita> = emptyList(),
    val loading: Boolean = false,
    /** true cuando ya terminó al menos una carga (evita mostrar "No hay citas" antes de tiempo). */
    val loaded: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: CitaRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(HomeState())
    val state = mutableState.asStateFlow()

    /** HU 2.0 criterio 6: la lista de citas sale de Firestore. */
    fun loadCitas() {
        mutableState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val citas = repository.getCitas()
                mutableState.update { it.copy(citas = citas, loading = false, loaded = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutableState.update {
                    it.copy(loading = false, loaded = true, error = e.message ?: "No se pudieron cargar las citas")
                }
            }
        }
    }

    fun consumeError() {
        mutableState.update { it.copy(error = null) }
    }
}
