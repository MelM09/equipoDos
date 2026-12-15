package com.example.dogappv20.ui.detalle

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
class DetalleCitaViewModelTest {
    @Before fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun cleanup() = Dispatchers.resetMain()

    private val citas = mock(CitaRepository::class.java)
    private val model = DetalleCitaViewModel(citas)

    private val cita = Cita(
        id = "abc", turno = 3, nombreMascota = "Cory", raza = "pitbull",
        propietario = "Walter", telefono = "3045675518", sintoma = "Tiene garrapatas"
    )

    @Test fun startShowsTheCitaReceivedFromHome() {
        model.start(cita)
        assertEquals(cita, model.state.value.cita)
    }

    @Test fun startTwiceKeepsTheFirstCita() {
        model.start(cita)
        model.start(cita.copy(nombreMascota = "Otro"))
        assertEquals("Cory", model.state.value.cita.nombreMascota)
    }

    @Test fun refreshReplacesTheCitaWithTheFirestoreData() = runTest {
        val fresca = cita.copy(nombreMascota = "Coryn")
        `when`(citas.getCita("abc")).thenReturn(fresca)
        model.start(cita)

        model.refresh()

        assertEquals(fresca, model.state.value.cita)
        assertFalse(model.state.value.loading)
        assertFalse(model.state.value.notFound)
    }

    @Test fun refreshMarksNotFoundWhenTheCitaWasDeleted() = runTest {
        `when`(citas.getCita("abc")).thenReturn(null)
        model.start(cita)

        model.refresh()

        assertTrue(model.state.value.notFound)
        assertEquals("La cita ya no existe", model.state.value.error)
    }

    @Test fun refreshWithNetworkErrorKeepsTheCitaFromHome() = runTest {
        `when`(citas.getCita("abc")).thenThrow(RuntimeException("sin red"))
        model.start(cita)

        model.refresh()

        assertEquals(cita, model.state.value.cita)
        assertEquals("sin red", model.state.value.error)
        assertFalse(model.state.value.loading)
    }

    @Test fun refreshWithoutCitaDoesNotCallFirestore() = runTest {
        model.refresh()

        verifyNoInteractions(citas)
    }

    @Test fun deleteRemovesTheCitaFromFirestore() = runTest {
        model.start(cita)

        model.delete()

        verify(citas).deleteCita("abc")
        assertTrue(model.state.value.deleted)
        assertTrue(model.state.value.busy)
        assertFalse(model.state.value.deleting)
    }

    @Test fun deleteTwiceCallsFirestoreOnlyOnce() = runTest {
        model.start(cita)

        model.delete()
        model.delete()

        verify(citas, times(1)).deleteCita("abc")
    }

    @Test fun deleteErrorShowsTheMessageAndAllowsRetry() = runTest {
        doThrow(RuntimeException("PERMISSION_DENIED")).`when`(citas).deleteCita("abc")
        model.start(cita)

        model.delete()

        assertEquals("PERMISSION_DENIED", model.state.value.error)
        assertFalse(model.state.value.deleted)
        assertFalse(model.state.value.busy)
    }

    @Test fun consumeErrorClearsTheMessage() = runTest {
        doThrow(RuntimeException("Fallo")).`when`(citas).deleteCita("abc")
        model.start(cita)
        model.delete()

        model.consumeError()

        assertNull(model.state.value.error)
    }
}
