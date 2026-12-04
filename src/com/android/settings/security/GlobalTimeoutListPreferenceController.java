package com.android.settings.security;

import android.content.Context;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

/**
 * A ListPreference backed by a Settings.Global integer timeout in milliseconds (0 = off).
 * Used by the hardening features ported from GrapheneOS.
 */
public abstract class GlobalTimeoutListPreferenceController extends BasePreferenceController
        implements Preference.OnPreferenceChangeListener {

    private final String mSettingKey;
    private final int mDefaultValue;
    private final int mSummaryResId;

    protected GlobalTimeoutListPreferenceController(Context context, String preferenceKey,
            String settingKey, int defaultValue, int summaryResId) {
        super(context, preferenceKey);
        mSettingKey = settingKey;
        mDefaultValue = defaultValue;
        mSummaryResId = summaryResId;
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    private int getValue() {
        return Settings.Global.getInt(mContext.getContentResolver(), mSettingKey, mDefaultValue);
    }

    @Override
    public void updateState(Preference preference) {
        super.updateState(preference);
        if (!(preference instanceof ListPreference)) {
            return;
        }
        final ListPreference listPreference = (ListPreference) preference;
        final int value = getValue();
        final int index = listPreference.findIndexOfValue(String.valueOf(value));
        if (index >= 0) {
            listPreference.setValueIndex(index);
        }

        final CharSequence summary;
        if (value <= 0) {
            summary = mContext.getString(R.string.hardening_timeout_off);
        } else if (index >= 0) {
            summary = mContext.getString(mSummaryResId,
                    listPreference.getEntries()[index].toString());
        } else {
            summary = mContext.getString(R.string.hardening_timeout_custom, value / 1000);
        }
        listPreference.setSummary(summary);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final int value;
        try {
            value = Integer.parseInt((String) newValue);
        } catch (NumberFormatException e) {
            return false;
        }
        Settings.Global.putInt(mContext.getContentResolver(), mSettingKey, value);
        updateState(preference);
        return true;
    }
}
