package com.example.dogappv20.ui.nuevacita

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
class NuevaCitaViewModelTest {
    @Before fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun cleanup() = Dispatchers.resetMain()

    private val citas = mock(CitaRepository::class.java)
    private val dogs = mock(DogRepository::class.java)
    private val model = NuevaCitaViewModel(citas, dogs)

    private val pugUrl = "https://images.dog.ceo/breeds/pug/1.jpg"

    private fun fill() {
        model.changeNombre("Cory")
        model.selectRaza("pug")
        model.changePropietario("Walter")
        model.changeTelefono("3045675518")
    }

    private val esperada = Cita(
        nombreMascota = "Cory", raza = "pug", propietario = "Walter",
        telefono = "3045675518", sintoma = "No come", imagenUrl = pugUrl
    )

    @Test fun initialStateIsDisabled() {
        assertFalse(model.state.value.enabled)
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

    @Test fun buttonIsEnabledOnlyWhenTheFourFieldsAreFilled() {
        model.changeNombre("Cory")
        model.selectRaza("pug")
        model.changePropietario("Walter")
        assertFalse(model.state.value.enabled)
        model.changeTelefono("3045675518")
        assertTrue(model.state.value.enabled)
    }

    @Test fun changeRazaLoadsSuggestionsFromTheApi() = runTest {
        `when`(dogs.suggestions("pu")).thenReturn(listOf("pug", "puggle"))

        model.changeRaza("pu")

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

    @Test fun selectSintomaStoresTheSymptom() {
        model.selectSintoma("No come")
        assertEquals("No come", model.state.value.sintoma)
    }

    @Test fun saveWithoutSymptomShowsTheMessageAndDoesNotCallFirestore() = runTest {
        fill()

        model.save()

        assertEquals(MSG_SELECCIONA_SINTOMA, model.state.value.error)
        assertFalse(model.state.value.saved)
        verifyNoInteractions(citas)
    }

    @Test fun saveWithAMissingFieldDoesNothing() = runTest {
        model.changeNombre("Cory")
        model.selectSintoma("No come")

        model.save()

        verifyNoInteractions(citas)
        assertNull(model.state.value.error)
    }

    @Test fun saveStoresTheCitaWithTheBreedImage() = runTest {
        `when`(dogs.image("pug")).thenReturn(pugUrl)
        `when`(citas.saveCita(esperada)).thenReturn(esperada.copy(id = "abc", turno = 1))
        fill()
        model.selectSintoma("No come")

        model.save()

        verify(citas).saveCita(esperada)
        assertTrue(model.state.value.saved)
        assertFalse(model.state.value.saving)
    }

    @Test fun saveTrimsTheTextFields() = runTest {
        `when`(dogs.image("pug")).thenReturn(pugUrl)
        `when`(citas.saveCita(esperada)).thenReturn(esperada)
        model.changeNombre(" Cory ")
        model.selectRaza(" pug ")
        model.changePropietario(" Walter ")
        model.changeTelefono("3045675518")
        model.selectSintoma("No come")

        model.save()

        verify(citas).saveCita(esperada)
    }

    @Test fun saveStillWorksWhenTheImageCannotBeFetched() = runTest {
        `when`(dogs.image("pug")).thenThrow(RuntimeException("404"))
        val sinImagen = esperada.copy(imagenUrl = "")
        `when`(citas.saveCita(sinImagen)).thenReturn(sinImagen)
        fill()
        model.selectSintoma("No come")

        model.save()

        verify(citas).saveCita(sinImagen)
        assertTrue(model.state.value.saved)
    }

    @Test fun saveErrorShowsTheMessageAndAllowsRetry() = runTest {
        `when`(dogs.image("pug")).thenReturn(pugUrl)
        `when`(citas.saveCita(esperada)).thenThrow(RuntimeException("PERMISSION_DENIED"))
        fill()
        model.selectSintoma("No come")

        model.save()

        assertEquals("PERMISSION_DENIED", model.state.value.error)
        assertFalse(model.state.value.saved)
        assertTrue(model.state.value.enabled)
    }

    @Test fun consumeErrorClearsTheMessage() = runTest {
        fill()
        model.save()

        model.consumeError()

        assertNull(model.state.value.error)
    }
}
