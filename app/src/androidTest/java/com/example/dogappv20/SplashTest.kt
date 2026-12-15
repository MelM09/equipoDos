package com.example.dogappv20

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import androidx.lifecycle.Lifecycle
import org.junit.Rule
import org.junit.Test

class SplashTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun splashExpiresAndBackLeavesLogin() {
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("DogApp").assertIsDisplayed()
        compose.onNodeWithText("Login").assertDoesNotExist()
        compose.mainClock.advanceTimeBy(4_500)
        compose.onNodeWithText("Login").assertDoesNotExist()
        compose.mainClock.advanceTimeBy(600)
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("Login").assertIsDisplayed()
        compose.onNodeWithText("Regístrate").assertIsDisplayed()
        Espresso.pressBackUnconditionally()
        compose.waitUntil(5_000) {
            !compose.activityRule.scenario.state.isAtLeast(Lifecycle.State.STARTED)
        }
    }
}
