package org.zelo.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeLayoutTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeClockAndActionsRemainAvailableWhenScrolled() {
        listOf(
            "14:35", "segunda-feira", "Administração", "Telefone", "Mensagens",
            "Câmera", "Galeria", "WhatsApp", "YouTube",
        ).forEach { label ->
            compose.onNodeWithText(label).performScrollTo().assertTextContains(label)
        }
        compose.onNodeWithText("Emergência (prévia)").assertTextContains("Emergência (prévia)")
    }

    @Test
    fun homeActionsKeepMinimumTargetsAtCompactWidthAndLargeFont() {
        // Run this test on a 320 dp emulator with system font scale set to 200%.
        val minimumTarget = 56.dp
        compose.onNodeWithText("Administração").performScrollTo().assertTextContains("Administração")
            .assertWidthIsAtLeast(minimumTarget).assertHeightIsAtLeast(minimumTarget)

        listOf("Telefone", "Mensagens", "Câmera", "Galeria", "WhatsApp", "YouTube")
            .forEach { label ->
                val tile = compose.onNodeWithText(label)
                tile.performScrollTo().assertTextContains(label)
                    .assertWidthIsAtLeast(minimumTarget)
                    .assertHeightIsAtLeast(minimumTarget)
            }

        compose.onNodeWithText("Emergência (prévia)").assertTextContains("Emergência (prévia)")
            .assertWidthIsAtLeast(minimumTarget).assertHeightIsAtLeast(minimumTarget)
    }
}
