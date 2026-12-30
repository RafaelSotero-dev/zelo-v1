package org.zelo.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeLayoutTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeClockAndActionsAreDisplayed() {
        listOf(
            "14:35", "segunda-feira", "Administração", "Telefone", "Mensagens",
            "Câmera", "Galeria", "WhatsApp", "YouTube", "Emergência (prévia)",
        ).forEach { label ->
            compose.onNodeWithText(label).assertIsDisplayed()
        }
    }
}
