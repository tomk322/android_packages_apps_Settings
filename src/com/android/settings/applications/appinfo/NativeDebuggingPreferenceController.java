package com.android.settings.applications.appinfo;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.preference.TwoStatePreference;

import com.android.settings.core.BasePreferenceController;

/**
 * Per-app "Allow native debugging" (GrapheneOS ptrace restrictions). Apps are denied ptrace by
 * the kernel unless this is on. Backed by persist.security.native_debug.<package name>, which
 * ActivityManager reads when it starts the app's processes (see Zygote.shouldDenyNativeDebugging).
 * Not offered for system apps, which are always denied native debugging.
 */
public class NativeDebuggingPreferenceController extends BasePreferenceController
        implements Preference.OnPreferenceChangeListener {
    private static final String TAG = "NativeDebuggingPref";
    // Keep in sync with Zygote.ALLOW_NATIVE_DEBUGGING_PROP_PREFIX
    private static final String PROP_PREFIX = "persist.security.native_debug.";

    private String mPackageName;

    public NativeDebuggingPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    void setPackage(@NonNull String packageName) {
        mPackageName = packageName;
    }

    @Override
    public int getAvailabilityStatus() {
        if (TextUtils.isEmpty(mPackageName) || isSystemApp()) {
            return CONDITIONALLY_UNAVAILABLE;
        }
        return AVAILABLE;
    }

    private boolean isSystemApp() {
        try {
            ApplicationInfo ai = mContext.getPackageManager().getApplicationInfo(
                    mPackageName, PackageManager.MATCH_ANY_USER);
            return ai.isSystemApp();
        } catch (PackageManager.NameNotFoundException e) {
            return true;
        }
    }

    private String getPropName() {
        return PROP_PREFIX + mPackageName;
    }

    @Override
    public void updateState(Preference preference) {
        super.updateState(preference);
        ((TwoStatePreference) preference).setChecked(
                SystemProperties.getBoolean(getPropName(), false));
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final boolean enabled = (Boolean) newValue;
        try {
            SystemProperties.set(getPropName(), enabled ? "true" : "");
        } catch (RuntimeException e) {
            Log.e(TAG, "unable to set " + getPropName(), e);
            return false;
        }
        // The setting is applied when the app's processes are started, so restart it
        mContext.getSystemService(ActivityManager.class).forceStopPackage(mPackageName);
        return true;
    }
}
