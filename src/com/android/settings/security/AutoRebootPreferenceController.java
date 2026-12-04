package com.android.settings.security;

import android.content.Context;
import android.provider.Settings;

import com.android.settings.R;

/** Auto reboot after the device has stayed locked for the selected time (GrapheneOS). */
public class AutoRebootPreferenceController extends GlobalTimeoutListPreferenceController {

    // Must match the default in frameworks/base AutoReboot: 18 hours
    private static final int DEFAULT_TIMEOUT_MILLIS = 18 * 60 * 60 * 1000;

    public AutoRebootPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey, Settings.Global.AUTO_REBOOT_TIMEOUT,
                DEFAULT_TIMEOUT_MILLIS, R.string.auto_reboot_summary);
    }
}
