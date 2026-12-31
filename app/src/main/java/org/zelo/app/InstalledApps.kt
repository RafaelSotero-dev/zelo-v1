package org.zelo.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

/**
 * Small boundary around package discovery and native intents. Callers can
 * handle absent apps/handlers without replacing or impersonating native apps.
 */
class InstalledApps(private val context: Context) {
    private val packageManager: PackageManager
        get() = context.packageManager

    fun launchableApps(): List<InstalledApp> = mapLaunchableActivities(
        packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            PackageManager.MATCH_ALL,
        ),
        packageManager,
    )

    fun launch(app: InstalledApp): LaunchResult {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(app.packageName, app.activityName)
        if (packageManager.resolveActivity(intent, PackageManager.MATCH_ALL) == null) {
            return LaunchResult.Unavailable
        }
        return start(intent)
    }

    /** Opens the system dialer with a number entered, never places a call. */
    fun openDialer(number: String? = null): LaunchResult {
        val intent = Intent(Intent.ACTION_DIAL)
        if (!number.isNullOrBlank()) intent.data = Uri.fromParts("tel", number, null)
        return start(intent)
    }

    /** Opens a native camera UI; permission and capture remain with that app. */
    fun openCamera(): LaunchResult = start(Intent("android.media.action.IMAGE_CAPTURE"))

    private fun start(intent: Intent): LaunchResult =
        startExternalActivity(intent, context::startActivity)
}

internal fun mapLaunchableActivities(
    resolvedActivities: List<android.content.pm.ResolveInfo>,
    packageManager: PackageManager,
): List<InstalledApp> = resolvedActivities.mapNotNull { resolved ->
    val activity = resolved.activityInfo ?: return@mapNotNull null
    InstalledApp(
        packageName = activity.packageName,
        activityName = activity.name,
        label = resolved.loadLabel(packageManager).toString(),
    )
}.distinctBy { it.packageName to it.activityName }
    .sortedBy { it.label.lowercase() }

/**
 * Shared result handling kept separate so error paths can be exercised without
 * requiring an installed third-party app or starting a real external activity.
 */
internal fun startExternalActivity(
    intent: Intent,
    starter: (Intent) -> Unit,
): LaunchResult = try {
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    starter(intent)
    LaunchResult.Started
} catch (_: ActivityNotFoundException) {
    LaunchResult.Unavailable
} catch (_: SecurityException) {
    LaunchResult.Unavailable
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
)

sealed interface LaunchResult {
    data object Started : LaunchResult
    data object Unavailable : LaunchResult
}
