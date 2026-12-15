package com.example.dogappv20.ui.editarcita

import com.example.dogappv20.data.CitaRepository
import com.example.dogappv20.data.DogRepository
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
class EditarCitaViewModelTest {
    @Before fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun cleanup() = Dispatchers.resetMain()

    private val citas = mock(CitaRepository::class.java)
    private val dogs = mock(DogRepository::class.java)
    private val model = EditarCitaViewModel(citas, dogs)

    private val pug = "https://images.dog.ceo/breeds/pug/1.jpg"
    private val original = Cita(
        id = "abc", turno = 3, nombreMascota = "Cory", raza = "pug",
        propietario = "Walter", telefono = "3045675518", sintoma = "No come", imagenUrl = pug
    )

    @Test fun startPreloadsTheFieldsFromTheCita() {
        model.start(original)

        val s = model.state.value
        assertEquals("Cory", s.nombre)
        assertEquals("pug", s.raza)
        assertEquals("Walter", s.propietario)
        assertEquals("3045675518", s.telefono)
        assertTrue(s.enabled)
    }

    @Test fun startTwiceDoesNotOverwriteWhatTheUserTyped() {
        model.start(original)
        model.changeNombre("Coryn")

        model.start(original)

        assertEquals("Coryn", model.state.value.nombre)
    }

    @Test fun nombreIsLimitedToFifteenCharacters() {
        model.changeNombre("a".repeat(20))
        assertEquals(15, model.state.value.nombre.length)
    }

    @Test fun propietarioIsLimitedToThirtyCharacters() {
        model.changePropietario("b".repeat(40))
        assertEquals(30, model.state.value.propietario.length)
    }

    @Test fun telefonoKeepsOnlyTenDigits() {
        model.changeTelefono("30a4-567 55189999")
        assertEquals("3045675518", model.state.value.telefono)
    }

    @Test fun saveIsDisabledWhileAFieldIsEmpty() {
        model.start(original)
        model.changePropietario("")
        assertFalse(model.state.value.enabled)
        model.changePropietario("Walter")
        assertTrue(model.state.value.enabled)
    }

    @Test fun changeRazaLoadsSuggestionsFromTheApi() = runTest {
        `when`(dogs.suggestions("pu")).thenReturn(listOf("pug", "puggle"))

        model.changeRaza("pu")

        assertEquals("pu", model.state.value.raza)
        assertEquals(listOf("pug", "puggle"), model.state.value.suggestions)
    }

    @Test fun changeRazaWithApiErrorLeavesNoSuggestions() = runTest {
        `when`(dogs.suggestions("pu")).thenThrow(RuntimeException("sin red"))

        model.changeRaza("pu")

        assertTrue(model.state.value.suggestions.isEmpty())
    }

    @Test fun selectRazaSetsTheValueAndClosesTheList() = runTest {
        `when`(dogs.suggestions("pu")).thenReturn(listOf("pug", "puggle"))
        model.changeRaza("pu")

        model.selectRaza("puggle")

        assertEquals("puggle", model.state.value.raza)
        assertTrue(model.state.value.suggestions.isEmpty())
    }

    @Test fun dismissSuggestionsClearsTheList() = runTest {
        `when`(dogs.suggestions("pu")).thenReturn(listOf("pug"))
        model.changeRaza("pu")

        model.dismissSuggestions()

        assertTrue(model.state.value.suggestions.isEmpty())
    }

    @Test fun saveWithSameBreedKeepsTheImageAndDoesNotCallTheDogApi() = runTest {
        model.start(original)
        model.changeNombre("Coryn")
        model.changeTelefono("3000000000")

        model.save()

        verify(citas).updateCita(original.copy(nombreMascota = "Coryn", telefono = "3000000000"))
        verify(dogs, never()).image("pug")
        assertTrue(model.state.value.saved)
        assertFalse(model.state.value.saving)
    }

    @Test fun saveWithAnotherBreedFetchesANewImage() = runTest {
        val akita = "https://images.dog.ceo/breeds/akita/1.jpg"
        `when`(dogs.image("akita")).thenReturn(akita)
        model.start(original)
        model.selectRaza("akita")

        model.save()

        verify(citas).updateCita(original.copy(raza = "akita", imagenUrl = akita))
        assertTrue(model.state.value.saved)
    }

    @Test fun saveStillWorksWhenTheImageCannotBeFetched() = runTest {
        `when`(dogs.image("xyz")).thenThrow(RuntimeException("404"))
        model.start(original)
        model.selectRaza("xyz")

        model.save()

        verify(citas).updateCita(original.copy(raza = "xyz", imagenUrl = ""))
        assertTrue(model.state.value.saved)
    }

    @Test fun saveErrorShowsTheMessageAndAllowsRetry() = runTest {
        doThrow(RuntimeException("PERMISSION_DENIED")).`when`(citas).updateCita(original)
        model.start(original)

        model.save()

        assertEquals("PERMISSION_DENIED", model.state.value.error)
        assertFalse(model.state.value.saved)
        assertTrue(model.state.value.enabled)
    }

    @Test fun saveWithoutStartDoesNothing() = runTest {
        model.save()

        verifyNoInteractions(citas)
        assertFalse(model.state.value.saved)
    }

    @Test fun consumeErrorClearsTheMessage() = runTest {
        doThrow(RuntimeException("Fallo")).`when`(citas).updateCita(original)
        model.start(original)
        model.save()

        model.consumeError()

        assertNull(model.state.value.error)
    }
}
