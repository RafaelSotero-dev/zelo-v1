package org.zelo.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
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
    fun gridColumnCountAdaptsToAvailableWidth() {
        assertTrue("320 dp must use one column", homeGridColumns(320.dp) == 1)
        assertTrue("420 dp must use two columns", homeGridColumns(420.dp) == 2)
    }

    @Test
    fun homeActionsKeepMinimumTargetsAtCompactWidthAndLargeFont() {
        val configuration = compose.activity.resources.configuration
        assertTrue("Expected compact 320 dp AVD, got ${configuration.screenWidthDp} dp",
            configuration.screenWidthDp <= 320)
        assertTrue("Expected effective 200% font scale, got ${configuration.fontScale}",
            configuration.fontScale >= 2f)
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
        val firstTile = compose.onNodeWithText("Telefone").getUnclippedBoundsInRoot()
        val secondTile = compose.onNodeWithText("Mensagens").getUnclippedBoundsInRoot()
        assertTrue("Compact layout should stack app tiles in one column",
            secondTile.top >= firstTile.bottom)

        compose.onNodeWithText("Emergência (prévia)").assertTextContains("Emergência (prévia)")
            .assertWidthIsAtLeast(minimumTarget).assertHeightIsAtLeast(minimumTarget)
    }

    @Test
    fun emergencyActionStaysVisibleAtBottomWhileAppListScrolls() {
        val emergency = compose.onNodeWithText("Emergência (prévia)")
        listOf("Telefone", "Mensagens", "Câmera", "Galeria", "WhatsApp", "YouTube")
            .forEach { compose.onNodeWithText(it).performScrollTo() }
        emergency.assertTextContains("Emergência (prévia)")
        val bounds = emergency.getUnclippedBoundsInRoot()
        val rootBounds = compose.onRoot().getUnclippedBoundsInRoot()
        assertTrue(bounds.bottom <= rootBounds.bottom)
        assertTrue(bounds.bottom >= rootBounds.bottom - 100.dp)
    }
}
