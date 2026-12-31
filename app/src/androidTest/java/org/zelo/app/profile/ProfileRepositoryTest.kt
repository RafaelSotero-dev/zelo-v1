package org.zelo.app.profile

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun persistedProfileRecoversAfterRepositoryRestart() {
        context.filesDir.resolve("profile.json").delete()
        val profile = Profile(
            appIds = listOf("camera", "phone"),
            iconSizeDp = 96,
            contacts = listOf("contact-a"),
            emergencyNumbers = mapOf(EmergencyCategory.FIRE to "regional-fire"),
        )

        ProfileRepository(context).save(profile)

        assertEquals(profile, ProfileRepository(context).load())
    }

    fun profileSurvivesActualAppProcessRestart() {
        val args = InstrumentationRegistry.getArguments()
        when (args.getString("profileProcessPhase")) {
            "write" -> {
                val profile = Profile(
                    appIds = listOf("test.camera", "test.phone", "test.gallery"),
                    iconSizeDp = 112,
                    contacts = listOf("test-contact"),
                    emergencyNumbers = mapOf(EmergencyCategory.FIRE to "test-number"),
                )
                ProfileRepository(context).save(profile)
                assertEquals(profile, ProfileRepository(context).load())
            }
            "verify" -> {
                val expected = Profile(
                    appIds = listOf("test.camera", "test.phone", "test.gallery"),
                    iconSizeDp = 112,
                    contacts = listOf("test-contact"),
                    emergencyNumbers = mapOf(EmergencyCategory.FIRE to "test-number"),
                )
                assertEquals(expected, ProfileRepository(context).load())
            }
            else -> throw AssertionError("Missing profileProcessPhase instrumentation argument")
        }
    }

    @Test
    fun processRestartPersistencePhase() {
        val phase = InstrumentationRegistry.getArguments().getString("profileProcessPhase")
        if (phase != null) profileSurvivesActualAppProcessRestart()
    }

    @Test
    fun corruptStorageIsNotPublishedAndIsRepaired() {
        context.filesDir.resolve("profile.json").writeText("{not-json")

        val recovered = ProfileRepository(context).load()

        assertEquals(Profile(), recovered)
        assertEquals(Profile(), ProfileRepository(context).load())
        assertTrue(File(context.filesDir, "profile.json.corrupt").exists())
        assertFalse(File(context.filesDir, "profile.json.tmp").exists())
    }

    @Test
    fun invalidCandidateDoesNotReplacePreviouslyValidProfile() {
        val repository = ProfileRepository(context)
        val valid = Profile(appIds = listOf("phone"))
        repository.save(valid)

        runCatching { repository.save(Profile(appIds = listOf("phone", "phone"))) }

        assertEquals(valid, repository.load())
    }

    @Test
    fun coercedVersionAndAppIdsTypesAreRejectedAfterRestart() {
        val file = context.filesDir.resolve("profile.json")
        val invalidDocuments = listOf(
            """{"version":"1","appIds":["phone"],"iconSizeDp":64,"contacts":[],"emergencyNumbers":{}}""",
            """{"version":1,"appIds":[7],"iconSizeDp":64,"contacts":[],"emergencyNumbers":{}}""",
        )

        invalidDocuments.forEachIndexed { index, document ->
            file.writeText(document)

            val firstLoad = ProfileRepository(context).load()
            assertEquals("invalid document $index must fall back", Profile(), firstLoad)
            assertEquals("repaired document $index must survive restart", Profile(),
                ProfileRepository(context).load())
            assertTrue(File(context.filesDir, "profile.json.corrupt").exists())
        }
    }
}
