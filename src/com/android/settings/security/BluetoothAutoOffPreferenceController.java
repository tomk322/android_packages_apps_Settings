package com.android.settings.security;

import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;

import com.android.settings.R;

/** Turn off Bluetooth after it has had no connected devices for the selected time (GrapheneOS). */
public class BluetoothAutoOffPreferenceController extends GlobalTimeoutListPreferenceController {

    public BluetoothAutoOffPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey, Settings.Global.BLUETOOTH_AUTO_OFF,
                0 /* off by default */, R.string.bluetooth_auto_off_summary);
    }

    @Override
    public int getAvailabilityStatus() {
        return mContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }
}
