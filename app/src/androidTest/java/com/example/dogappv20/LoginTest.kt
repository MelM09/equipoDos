package com.example.dogappv20

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class LoginTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun openLogin() {
        compose.waitUntil(12_000) {
            compose.onAllNodesWithText("Login").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun bothActionsRequireBothFields() {
        openLogin()
        val login = compose.onNodeWithText("Login")
        val register = compose.onNodeWithText("Regístrate")
        login.assertIsNotEnabled()
        register.assertIsNotEnabled()
        val fields = compose.onAllNodes(hasSetTextAction())
        fields[1].performTextInput("012345")
        register.assertIsNotEnabled()
        login.assertIsNotEnabled()
        fields[1].performTextClearance()
        fields[0].performTextInput("test@example.com")
        register.assertIsNotEnabled()
        fields[1].performTextInput("123456")
        login.assertIsEnabled()
        register.assertIsEnabled()
        fields[0].performTextClearance()
        login.assertIsNotEnabled()
        register.assertIsNotEnabled()
    }

    @Test fun registrationAndLoginOpenHome() {
        val target = InstrumentationRegistry.getArguments().getString("authTarget")
        assumeTrue(target == if (BuildConfig.LOCAL_AUTH) "emulator" else "cloud")
        openLogin()
        val email = "dog${java.util.UUID.randomUUID().toString().take(18)}@example.com"
        val password = java.security.SecureRandom().nextInt(1_000_000).toString().padStart(6, '0')
        fun fill(password: String) {
            val fields = compose.onAllNodes(hasSetTextAction())
            fields[0].performTextReplacement(email)
            fields[1].performTextReplacement(password)
            compose.activityRule.scenario.onActivity { it.currentFocus?.clearFocus() }
        }
        fun home() {
            compose.waitUntil(15_000) {
                compose.onAllNodesWithText("Administrador de Citas").fetchSemanticsNodes().isNotEmpty()
            }
        }
        fill(password)
        compose.onNodeWithText("Regístrate").performScrollTo().performClick()
        home()
        val app = if (BuildConfig.LOCAL_AUTH) com.google.firebase.FirebaseApp.getInstance("local-auth")
            else com.google.firebase.FirebaseApp.getInstance()
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance(app)
        check(auth.currentUser?.email == email)
        auth.signOut()
        compose.activityRule.scenario.onActivity { activity ->
            activity.startActivity(android.content.Intent(activity, MainActivity::class.java))
        }
        openLogin()
        fill(password)
        compose.onNodeWithText("Regístrate").performScrollTo().performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText("Login") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        check(auth.currentUser == null)
        fill(if (password == "654321") "123456" else "654321")
        compose.onNodeWithText("Login").performScrollTo().performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText("Login") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        check(auth.currentUser == null)
        fill(password)
        compose.onNodeWithText("Login").performScrollTo().performClick()
        home()
        check(auth.currentUser?.email == email)
        com.google.android.gms.tasks.Tasks.await(
            checkNotNull(auth.currentUser).delete(), 20, java.util.concurrent.TimeUnit.SECONDS
        )
        auth.signOut()
    }
}
