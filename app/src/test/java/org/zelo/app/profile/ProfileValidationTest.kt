package org.zelo.app.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class ProfileValidationTest {
    @Test
    fun preservesConfiguredAppOrder() {
        val saved = validate(Profile(appIds = listOf("camera", "phone", "gallery")))
        assertEquals(listOf("camera", "phone", "gallery"), saved.appIds)
    }

    @Test
    fun rejectsDuplicateAppsAndContacts() {
        assertThrows(InvalidProfileException::class.java) {
            validate(Profile(appIds = listOf("camera", "camera")))
        }
        assertThrows(InvalidProfileException::class.java) {
            validate(Profile(contacts = listOf("contact-1", "contact-1")))
        }
    }

    @Test
    fun acceptsConfigurableEmergencyCategoriesWithoutDefaults() {
        val profile = validate(
            Profile(
                emergencyNumbers = mapOf(EmergencyCategory.POLICE to "regional-number"),
            ),
        )
        assertEquals(mapOf(EmergencyCategory.POLICE to "regional-number"), profile.emergencyNumbers)
    }

    @Test
    fun keepsOnlyExplicitEmergencyCategoryValues() {
        val profile = validate(Profile(emergencyNumbers = emptyMap()))
        assertTrue(profile.emergencyNumbers.isEmpty())
    }
}
