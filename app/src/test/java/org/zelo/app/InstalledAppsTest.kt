package org.zelo.app

import android.Manifest
import android.content.Context
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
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
                resolveInfo("first.example.app", "SecondActivity", "Second"),
                resolveInfo("second.example.app", "SecondActivity", "Second"),
                resolveInfo("first.example.app", "FirstActivity", "First duplicate"),
            ),
            context.packageManager,
        )

        assertEquals(
            listOf(
                "first.example.app" to "FirstActivity",
                "first.example.app" to "SecondActivity",
                "second.example.app" to "SecondActivity",
            ),
            results.map { it.packageName to it.activityName },
        )
    }

    @Test
    fun launchUsesTheSelectedActivityComponent() {
        val packageManager = shadowOf(context.packageManager)
        packageManager.addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName("first.example.app", "SecondActivity"),
            resolveInfo("first.example.app", "SecondActivity", "Second"),
        )
        val catalog = InstalledApps(context)
        val app = InstalledApp("first.example.app", "SecondActivity", "Second")

        assertEquals(LaunchResult.Started, catalog.launch(app))

        val started = shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity
        assertEquals("first.example.app", started.component?.packageName)
        assertEquals("SecondActivity", started.component?.className)
    }

    @Test
    fun launchUnavailableSelectedComponentReturnsUnavailable() {
        assertEquals(
            LaunchResult.Unavailable,
            InstalledApps(context).launch(
                InstalledApp("missing.example.app", "MissingActivity", "Missing"),
            ),
        )
    }

    @Test
    fun openDialerWithAndWithoutNumberUsesDialActionOnly() {
        val catalog = InstalledApps(context)
        assertEquals(LaunchResult.Started, catalog.openDialer("555-0102"))

        val withNumber = shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, withNumber.action)
        assertEquals(Uri.fromParts("tel", "555-0102", null), withNumber.data)

        assertEquals(LaunchResult.Started, catalog.openDialer())
        val withoutNumber = shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, withoutNumber.action)
        assertEquals(null, withoutNumber.data)
        assertFalse(withNumber.action == Intent.ACTION_CALL)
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
