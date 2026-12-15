package com.example.dogappv20.ui.login

import com.example.dogappv20.data.AuthRepository
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.*

class LoginViewModelTest {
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
}
