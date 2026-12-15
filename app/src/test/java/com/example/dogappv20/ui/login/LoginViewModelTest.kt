package com.example.dogappv20.ui.login

import com.example.dogappv20.data.AuthRepository
import org.junit.Assert.*
import org.junit.Test
import org.junit.Before
import org.junit.After
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.mockito.Mockito.*

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @Before fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun cleanup() = Dispatchers.resetMain()

    private val repository = mock(AuthRepository::class.java)
    private val model = LoginViewModel(repository)

    @Test fun emailIsLimitedToFortyCharacters() {
        model.changeEmail("a".repeat(45))
        assertEquals(40, model.state.value.email.length)
    }

    @Test fun passwordKeepsOnlySixDigitsIncludingLeadingZeros() {
        model.changePassword("0a12 34567")
        assertEquals("012345", model.state.value.password)
    }

    @Test fun incompleteFormDoesNotCallFirebase() {
        model.changeEmail("user@example.com")
        model.submit(false)
        assertFalse(model.state.value.enabled)
        verifyNoInteractions(repository)
        model.changePassword("123456")
        assertTrue(model.state.value.enabled)
    }

    private fun fill() {
        model.changeEmail("user@example.com")
        model.changePassword("012345")
    }

    @Test fun loginSuccessClearsCredentials() = runTest {
        fill()
        model.submit(false)
        verify(repository).login("user@example.com", "012345")
        assertEquals(LoginState(authenticated = true), model.state.value)
    }

    @Test fun registrationSuccessAuthenticates() = runTest {
        fill()
        model.submit(true)
        verify(repository).register("user@example.com", "012345")
        assertTrue(model.state.value.authenticated)
    }

    @Test fun failedRequestsShowDistinctMessagesAndAllowRetry() = runTest {
        fill()
        doThrow(IllegalArgumentException()).`when`(repository).login("user@example.com", "012345")
        doThrow(IllegalArgumentException()).`when`(repository).register("user@example.com", "012345")
        model.submit(false)
        assertEquals("Login incorrecto", model.state.value.error)
        model.consumeError()
        assertNull(model.state.value.error)
        model.submit(true)
        assertEquals("Error en el registro", model.state.value.error)
        assertTrue(model.state.value.enabled)
        assertFalse(model.state.value.authenticated)
    }
}
