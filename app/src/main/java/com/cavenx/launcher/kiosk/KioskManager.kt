package com.cavenx.launcher.kiosk

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.UserManager
import android.provider.Settings
import android.util.Log
import android.widget.Toast

/**
 * Wraps [DevicePolicyManager] and exposes one API that works in both supported phases:
 *
 *  - **OWNER**  – app is Device Owner (provisioned via ADB). Full kiosk: whitelist only the
 *    selected games, hide the Play Store, disable the status bar & keyguard, block factory reset,
 *    and pin without any user prompt.
 *  - **ADMIN**  – app is only an active Device Admin (or neither). Falls back to screen pinning
 *    ([Activity.startLockTask]) which shows the system pin prompt and is best-effort.
 */
class KioskManager(context: Context) {

    private val appContext = context.applicationContext
    private val dpm = appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val admin: ComponentName = CavenXAdminReceiver.componentName(appContext)

    enum class Mode { OWNER, ADMIN, NONE }

    fun mode(): Mode = when {
        dpm.isDeviceOwnerApp(appContext.packageName) -> Mode.OWNER
        dpm.isAdminActive(admin) -> Mode.ADMIN
        else -> Mode.NONE
    }

    val isDeviceOwner: Boolean get() = dpm.isDeviceOwnerApp(appContext.packageName)
    val isAdminActive: Boolean get() = dpm.isAdminActive(admin)

    /** Intent to prompt the user to activate device admin (used in ADMIN/dev flow). */
    fun adminActivationIntent(): Intent =
        Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
            .putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                appContext.getString(com.cavenx.launcher.R.string.admin_description),
            )

    // --- Lock task / kiosk control -------------------------------------------------------------

    /** Packages allowed to run inside lock task: this launcher + every enabled game + extras. */
    fun buildWhitelist(gamePackages: Collection<String>, extra: Collection<String>): Array<String> =
        (listOf(appContext.packageName) + gamePackages + extra).distinct().toTypedArray()

    /** Push the lock-task whitelist (owner only). Safe no-op when not owner. */
    fun updateWhitelist(gamePackages: Collection<String>, extra: Collection<String> = emptySet()) {
        if (!isDeviceOwner) return
        runCatching { dpm.setLockTaskPackages(admin, buildWhitelist(gamePackages, extra)) }
            .onFailure { Log.w(TAG, "setLockTaskPackages failed", it) }
    }

    /** Apply the full set of owner-only restrictions for a dedicated kiosk device. */
    fun applyOwnerPolicies(gamePackages: Collection<String>, extra: Collection<String> = emptySet()) {
        if (!isDeviceOwner) return
        runCatching {
            // Be the default home app so reboots & Home land back on the grid.
            val homeFilter = IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
            }
            dpm.addPersistentPreferredActivity(
                admin, homeFilter,
                ComponentName(appContext, "com.cavenx.launcher.ui.MainActivity"),
            )

            dpm.setLockTaskPackages(admin, buildWhitelist(gamePackages, extra))
            dpm.setLockTaskFeatures(
                admin,
                DevicePolicyManager.LOCK_TASK_FEATURE_HOME or
                    DevicePolicyManager.LOCK_TASK_FEATURE_GLOBAL_ACTIONS or
                    DevicePolicyManager.LOCK_TASK_FEATURE_KEYGUARD,
            )

            dpm.setStatusBarDisabled(admin, true)
            runCatching { dpm.setKeyguardDisabled(admin, true) }

            // Keep the screen on while the tablet is powered (typical for a bar fixture).
            dpm.setGlobalSetting(
                admin, Settings.Global.STAY_ON_WHILE_PLUGGED_IN,
                (BatteryPluggedAc or BatteryPluggedUsb or BatteryPluggedWireless).toString(),
            )

            for (r in OWNER_RESTRICTIONS) runCatching { dpm.addUserRestriction(admin, r) }

            // Keep patrons out of the Play Store.
            for (store in BLOCKED_PACKAGES) {
                runCatching { dpm.setApplicationHidden(admin, store, true) }
            }
        }.onFailure { Log.w(TAG, "applyOwnerPolicies failed", it) }
    }

    /** Reverse owner policies so a technician can use the device normally (Manager → Exit). */
    fun clearOwnerPolicies() {
        if (!isDeviceOwner) return
        runCatching {
            dpm.setStatusBarDisabled(admin, false)
            runCatching { dpm.setKeyguardDisabled(admin, false) }
            dpm.setLockTaskPackages(admin, emptyArray())
            for (r in OWNER_RESTRICTIONS) runCatching { dpm.clearUserRestriction(admin, r) }
            for (store in BLOCKED_PACKAGES) runCatching { dpm.setApplicationHidden(admin, store, false) }
        }.onFailure { Log.w(TAG, "clearOwnerPolicies failed", it) }
    }

    /** Begin lock task. In OWNER mode this is silent; in ADMIN mode the system shows a pin prompt. */
    fun startKiosk(activity: Activity, gamePackages: Collection<String>, extra: Collection<String> = emptySet()) {
        if (isDeviceOwner) {
            applyOwnerPolicies(gamePackages, extra)
        }
        runCatching {
            if (!isInLockTask(activity)) activity.startLockTask()
        }.onFailure { Log.w(TAG, "startLockTask failed", it) }
    }

    /** Temporarily leave lock task (e.g. for Manager Mode). */
    fun stopKiosk(activity: Activity) {
        runCatching { activity.stopLockTask() }.onFailure { Log.w(TAG, "stopLockTask failed", it) }
    }

    fun isInLockTask(context: Context): Boolean {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        return am.lockTaskModeState != android.app.ActivityManager.LOCK_TASK_MODE_NONE
    }

    // --- Launching games -----------------------------------------------------------------------

    fun launchGame(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            Toast.makeText(context, "Not installed: $packageName", Toast.LENGTH_SHORT).show()
            return false
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent); true }
            .getOrElse { Log.w(TAG, "launchGame failed for $packageName", it); false }
    }

    companion object {
        private const val TAG = "KioskManager"

        // android.os.BatteryManager constants, inlined to avoid the import noise.
        private const val BatteryPluggedAc = 1
        private const val BatteryPluggedUsb = 2
        private const val BatteryPluggedWireless = 4

        private val OWNER_RESTRICTIONS = listOf(
            UserManager.DISALLOW_SAFE_BOOT,
            UserManager.DISALLOW_FACTORY_RESET,
            UserManager.DISALLOW_ADD_USER,
            UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA,
            UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES,
            UserManager.DISALLOW_CONFIG_TETHERING,
        )

        /** Stores / installers patrons must never reach. */
        private val BLOCKED_PACKAGES = listOf(
            "com.android.vending",          // Google Play Store
            "com.google.android.gms.policy_sidecar_aps",
            "com.amazon.venezia",           // Amazon Appstore
            "com.sec.android.app.samsungapps", // Galaxy Store
        )
    }
}
