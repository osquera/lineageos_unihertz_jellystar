/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.jellystar.ledbelt;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.UserHandle;

/**
 * Summary of Settings > System > Buttons > Additional buttons ("Red button: Toggle flashlight").
 * LineageParts' RemotePreference asks for it with an ordered broadcast; this is the protocol of
 * lineageos.preference.RemotePreferenceUpdater, which this app doesn't link.
 */
public class RedKeySummary extends BroadcastReceiver {
    private static final String ACTION_UPDATE = "lineageos.intent.action.UPDATE_PREFERENCE";
    private static final String ACTION_REFRESH = "lineageos.intent.action.REFRESH_PREFERENCE";
    private static final String EXTRA_KEY = ":lineage:pref_key";
    private static final String EXTRA_SUMMARY = ":lineage:pref_summary";
    private static final String PERMISSION = "lineageos.permission.MANAGE_REMOTE_PREFERENCES";
    /** The RemotePreference's key in LineageParts' button_settings.xml. */
    private static final String KEY = "additional_buttons";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!isOrderedBroadcast() || !ACTION_UPDATE.equals(intent.getAction())
                || !KEY.equals(intent.getStringExtra(EXTRA_KEY))) {
            return;
        }
        Bundle extras = getResultExtras(true);
        extras.putString(EXTRA_KEY, KEY);
        extras.putString(EXTRA_SUMMARY, context.getString(R.string.redkey_summary,
                context.getString(RedKeyActivity.currentLabel())));
        setResultCode(Activity.RESULT_OK);
    }

    /** Asks an open Buttons page to fetch the summary again. */
    static void notifyChanged(Context context) {
        context.sendBroadcastAsUser(new Intent(ACTION_REFRESH).putExtra(EXTRA_KEY, KEY),
                UserHandle.CURRENT, PERMISSION);
    }
}
