package org.zelo.app.policy

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import org.zelo.app.ZeloDeviceAdminReceiver

/**
 * Read-only Device Owner diagnostics. This class deliberately does not apply
 * policies, enter Lock Task, or attempt to provision the device.
 */
class DeviceOwnerDiagnostics(context: Context) {
    private val appContext = context.applicationContext
    private val devicePolicyManager =
        appContext.getSystemService(DevicePolicyManager::class.java)

    fun inspect(): Result {
        val admin = ComponentName(appContext, ZeloDeviceAdminReceiver::class.java)
        val isDeviceOwner = devicePolicyManager.isDeviceOwnerApp(appContext.packageName)
        val isAdminActive = devicePolicyManager.isAdminActive(admin)

        return Result(
            packageName = appContext.packageName,
            isDeviceOwner = isDeviceOwner,
            isAdminActive = isAdminActive,
            canRemoveActiveAdmin = devicePolicyManager.isAdminActive(admin) &&
                !isDeviceOwner,
        )
    }

    data class Result(
        val packageName: String,
        val isDeviceOwner: Boolean,
        val isAdminActive: Boolean,
        /** A Device Owner cannot be removed with remove-active-admin. */
        val canRemoveActiveAdmin: Boolean,
    )
}
