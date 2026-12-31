package org.zelo.app

import android.Manifest
import android.content.Context
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class InstalledAppsTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Test
    fun missingAppOrDialerHandlerReturnsUnavailable() {
        val catalog = InstalledApps(context)

        assertEquals(
            LaunchResult.Unavailable,
            catalog.launch(InstalledApp("missing.example.app", "MissingActivity", "Missing")),
        )
        assertEquals(
            LaunchResult.Unavailable,
            startExternalActivity(Intent(Intent.ACTION_DIAL)) { throw ActivityNotFoundException() },
        )
    }

    @Test
    fun launchableCatalogKeepsMultipleHandlersAsDistinctApps() {
        val results = mapLaunchableActivities(
            listOf(
                resolveInfo("first.example.app", "FirstActivity", "First"),
                resolveInfo("second.example.app", "SecondActivity", "Second"),
                resolveInfo("first.example.app", "FirstActivity", "First duplicate"),
            ),
            context.packageManager,
        )

        val discovered = results.map { it.packageName to it.activityName }.toSet()
        assertTrue(discovered.contains("first.example.app" to "FirstActivity"))
        assertTrue(discovered.contains("second.example.app" to "SecondActivity"))
    }

    @Test
    fun cameraUsesNativeCaptureIntentWithoutRequestingCameraPermission() {
        assertEquals(LaunchResult.Started, InstalledApps(context).openCamera())
        assertEquals(
            "android.media.action.IMAGE_CAPTURE",
            shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity.action,
        )
        assertFalse(context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions.orEmpty().contains(Manifest.permission.CAMERA))
    }

    private fun resolveInfo(packageName: String, activityName: String, label: String) =
        ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                this.packageName = packageName
                name = activityName
                applicationInfo = context.applicationInfo
            }
            nonLocalizedLabel = label
        }
}
