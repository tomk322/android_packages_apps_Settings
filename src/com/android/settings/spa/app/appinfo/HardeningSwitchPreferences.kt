package com.android.settings.spa.app.appinfo

import android.app.AlertDialog
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.SystemProperties
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.settings.R
import com.android.settingslib.spa.framework.compose.OverridableFlow
import com.android.settingslib.spa.widget.preference.SwitchPreference
import com.android.settingslib.spa.widget.preference.SwitchPreferenceModel
import kotlinx.coroutines.flow.flow

/**
 * Per-app "exploit protection compatibility mode" (GrapheneOS): the app runs with the standard
 * Scudo allocator instead of hardened_malloc and with a 39-bit address space instead of the
 * 48-bit one. Backed by persist.security.exploit_compat.<package name>, which ActivityManager
 * reads when it starts the app's processes.
 */
@Composable
fun ExploitCompatPreference(app: ApplicationInfo, packageInfoPresenter: PackageInfoPresenter) {
    if (app.packageName == "android") return
    SysPropAppSwitchPreference(
        app = app,
        packageInfoPresenter = packageInfoPresenter,
        propPrefix = "persist.security.exploit_compat.",
        titleResId = R.string.exploit_compat_title,
        summaryResId = R.string.exploit_compat_summary,
    )
}

/**
 * Per-app "Allow native debugging" (GrapheneOS ptrace restrictions). Apps are denied ptrace by
 * the kernel unless this is on. Backed by persist.security.native_debug.<package name>, which
 * ActivityManager reads when it starts the app's processes (see Zygote.shouldDenyNativeDebugging).
 * Not offered for system apps, which are always denied native debugging.
 */
@Composable
fun NativeDebuggingPreference(app: ApplicationInfo, packageInfoPresenter: PackageInfoPresenter) {
    if (app.isSystemApp) return
    SysPropAppSwitchPreference(
        app = app,
        packageInfoPresenter = packageInfoPresenter,
        // Keep in sync with Zygote.ALLOW_NATIVE_DEBUGGING_PROP_PREFIX
        propPrefix = "persist.security.native_debug.",
        titleResId = R.string.native_debugging_title,
        summaryResId = R.string.native_debugging_summary,
    )
}

/**
 * A switch backed by the boolean system property <propPrefix><package name>. The setting is
 * applied when the app's processes are started, so changing it force-stops the app, after a
 * confirmation.
 */
@Composable
private fun SysPropAppSwitchPreference(
    app: ApplicationInfo,
    packageInfoPresenter: PackageInfoPresenter,
    propPrefix: String,
    titleResId: Int,
    summaryResId: Int,
) {
    val context = LocalContext.current
    val presenter = remember(app, propPrefix) {
        SysPropAppSwitchPresenter(context, app, packageInfoPresenter, propPrefix + app.packageName)
    }
    val isCheckedState = presenter.isCheckedFlow.collectAsStateWithLifecycle(initialValue = null)
    SwitchPreference(remember(presenter) {
        object : SwitchPreferenceModel {
            override val title = context.getString(titleResId)
            override val summary = { context.getString(summaryResId) }
            override val checked = { isCheckedState.value }
            override val onCheckedChange = presenter::onCheckedChange
        }
    })
}

private class SysPropAppSwitchPresenter(
    private val context: Context,
    private val app: ApplicationInfo,
    private val packageInfoPresenter: PackageInfoPresenter,
    private val propName: String,
) {
    private val isChecked = OverridableFlow(flow {
        emit(SystemProperties.getBoolean(propName, false))
    })

    val isCheckedFlow = isChecked.flow

    fun onCheckedChange(newChecked: Boolean) {
        AlertDialog.Builder(context)
            .setTitle(R.string.stop_app_dlg_title)
            .setMessage(R.string.hardening_app_restart_dlg_text)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.okay) { dialog, _ ->
                apply(newChecked)
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun apply(newChecked: Boolean) {
        try {
            SystemProperties.set(propName, if (newChecked) "true" else "")
        } catch (e: RuntimeException) {
            Log.e(TAG, "unable to set $propName", e)
            return
        }
        isChecked.override(newChecked)
        packageInfoPresenter.stopPackage()
    }

    private companion object {
        const val TAG = "SysPropAppSwitch"
    }
}
