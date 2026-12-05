package com.android.settings.security;

import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;

import com.android.settings.R;

/** Turn off Wi-Fi after it has not been connected for the selected time (GrapheneOS). */
public class WifiAutoOffPreferenceController extends GlobalTimeoutListPreferenceController {

    public WifiAutoOffPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey, Settings.Global.WIFI_AUTO_OFF,
                0 /* off by default */, R.string.wifi_auto_off_summary);
    }

    @Override
    public int getAvailabilityStatus() {
        return mContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_WIFI)
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }
}
