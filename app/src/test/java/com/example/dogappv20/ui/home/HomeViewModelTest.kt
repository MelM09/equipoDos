package com.example.dogappv20.ui.home

import com.example.dogappv20.data.CitaRepository
import com.example.dogappv20.model.Cita
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @Before fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun cleanup() = Dispatchers.resetMain()

    private val repository = mock(CitaRepository::class.java)
    private val model = HomeViewModel(repository)

    private val citas = listOf(
        Cita(id = "1", turno = 1, nombreMascota = "Cory", sintoma = "Fractura extremidad"),
        Cita(id = "2", turno = 2, nombreMascota = "Zeus", sintoma = "Solo duerme")
    )

    @Test fun initialStateHasNoCitasAndIsNotLoaded() {
        assertTrue(model.state.value.citas.isEmpty())
        assertFalse(model.state.value.loaded)
    }

    @Test fun loadCitasPublishesTheListFromFirestore() = runTest {
        `when`(repository.getCitas()).thenReturn(citas)

        model.loadCitas()

        assertEquals(citas, model.state.value.citas)
        assertTrue(model.state.value.loaded)
        assertFalse(model.state.value.loading)
        assertNull(model.state.value.error)
    }

    @Test fun loadCitasWithEmptyResultMarksLoadedWithoutCitas() = runTest {
        `when`(repository.getCitas()).thenReturn(emptyList())

        model.loadCitas()

        assertTrue(model.state.value.citas.isEmpty())
        assertTrue(model.state.value.loaded)
    }

    @Test fun loadCitasErrorKeepsPreviousListAndSetsMessage() = runTest {
        `when`(repository.getCitas()).thenReturn(citas)
        model.loadCitas()
        `when`(repository.getCitas()).thenThrow(RuntimeException("Sin conexión"))

        model.loadCitas()

        assertEquals(citas, model.state.value.citas)
        assertEquals("Sin conexión", model.state.value.error)
        assertFalse(model.state.value.loading)
    }

    @Test fun consumeErrorClearsTheMessage() = runTest {
        `when`(repository.getCitas()).thenThrow(RuntimeException("Fallo"))
        model.loadCitas()

        model.consumeError()

        assertNull(model.state.value.error)
    }
}
