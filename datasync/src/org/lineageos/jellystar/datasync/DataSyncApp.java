/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.jellystar.datasync;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.provider.Settings;
import android.telephony.ServiceState;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * The MediaTek modem keeps its own copy of the data settings, which stock's framework fills
 * through the RIL's syncDataSettingsToMd. Without it, Verizon's modem profile refuses the
 * internet APN (+CME ERROR: 5752) while IMS still connects. The modem forgets the settings on
 * reboot, so send them on every start and on every change.
 */
public class DataSyncApp extends Application {
    private static final String TAG = "JellyStarDataSync";

    private static final String HAL =
            "vendor.mediatek.hardware.mtkradioex.data.IMtkRadioExData";
    // From stock's vendor.mediatek.hardware.mtkradioex.data-V3-ndk.so and librilfusion.so.
    private static final int TRANSACTION_SYNC_DATA_SETTINGS = IBinder.FIRST_CALL_TRANSACTION + 7;
    private static final int CLIENT_ID = 4; // The RIL drops the request for any other value.
    private static final int UNCHANGED = -2;
    // TelephonyIntents.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED, which is not in the API.
    private static final String ACTION_DEFAULT_DATA_CHANGED =
            "android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED";

    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final List<Runnable> mUnregister = new ArrayList<>();
    private final Runnable mSync = this::sync;
    private SubscriptionManager mSubscriptions;
    private int mSerial;

    @Override
    public void onCreate() {
        super.onCreate();
        mSubscriptions = getSystemService(SubscriptionManager.class);
        mSubscriptions.addOnSubscriptionsChangedListener(getMainExecutor(),
                new SubscriptionManager.OnSubscriptionsChangedListener() {
                    @Override
                    public void onSubscriptionsChanged() {
                        watchSubscriptions();
                    }
                });
        registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                schedule();
            }
        }, new IntentFilter(ACTION_DEFAULT_DATA_CHANGED),
                RECEIVER_EXPORTED);
        watchSubscriptions();
    }

    /** Follows the mobile data switch, roaming switch and registration of each SIM. */
    private void watchSubscriptions() {
        mUnregister.forEach(Runnable::run);
        mUnregister.clear();
        for (SubscriptionInfo info : activeSubscriptions()) {
            int subId = info.getSubscriptionId();
            TelephonyManager telephony = getSystemService(TelephonyManager.class)
                    .createForSubscriptionId(subId);
            Callback callback = new Callback();
            telephony.registerTelephonyCallback(getMainExecutor(), callback);
            mUnregister.add(() -> telephony.unregisterTelephonyCallback(callback));

            ContentObserver roaming = new ContentObserver(mHandler) {
                @Override
                public void onChange(boolean selfChange) {
                    schedule();
                }
            };
            for (String key : new String[] {
                    Settings.Global.DATA_ROAMING, Settings.Global.DATA_ROAMING + subId}) {
                getContentResolver().registerContentObserver(
                        Settings.Global.getUriFor(key), false, roaming);
            }
            mUnregister.add(() -> getContentResolver().unregisterContentObserver(roaming));
        }
        schedule();
    }

    private class Callback extends TelephonyCallback
            implements TelephonyCallback.UserMobileDataStateListener,
            TelephonyCallback.ServiceStateListener {
        private int mState = -1;

        @Override
        public void onUserMobileDataStateChanged(boolean enabled) {
            schedule();
        }

        @Override
        public void onServiceStateChanged(ServiceState serviceState) {
            // Also covers a restarted modem or RIL, which loses the settings.
            if (serviceState.getState() != mState) {
                mState = serviceState.getState();
                schedule();
            }
        }
    }

    private List<SubscriptionInfo> activeSubscriptions() {
        List<SubscriptionInfo> list = mSubscriptions.getActiveSubscriptionInfoList();
        return list != null ? list : new ArrayList<>();
    }

    /** Coalesces bursts of callbacks. */
    private void schedule() {
        mHandler.removeCallbacks(mSync);
        mHandler.postDelayed(mSync, 500);
    }

    private void sync() {
        int defaultSlot = SubscriptionManager.getSlotIndex(
                SubscriptionManager.getDefaultDataSubscriptionId());
        if (defaultSlot < 0) {
            return;
        }
        for (SubscriptionInfo info : activeSubscriptions()) {
            TelephonyManager telephony = getSystemService(TelephonyManager.class)
                    .createForSubscriptionId(info.getSubscriptionId());
            boolean dataOn = telephony.isDataEnabledForReason(
                    TelephonyManager.DATA_ENABLED_REASON_USER);
            boolean roamingOn = telephony.isDataRoamingEnabled();
            send(info.getSimSlotIndex(), new int[] {
                    dataOn ? 1 : 0, roamingOn ? 1 : 0, defaultSlot, UNCHANGED, UNCHANGED});
        }
    }

    private void send(int slot, int[] settings) {
        String name = HAL + "/slot" + (slot + 1);
        IBinder binder = ServiceManager.getService(name);
        if (binder == null) {
            Log.w(TAG, name + " is not available");
            return;
        }
        Parcel data = Parcel.obtain();
        try {
            data.writeInterfaceToken(HAL);
            data.writeInt(++mSerial);
            data.writeIntArray(settings);
            data.writeInt(CLIENT_ID);
            binder.transact(TRANSACTION_SYNC_DATA_SETTINGS, data, null, IBinder.FLAG_ONEWAY);
            Log.i(TAG, "Slot " + slot + ": data " + settings[0] + ", roaming " + settings[1]
                    + ", default slot " + settings[2]);
        } catch (RemoteException e) {
            Log.w(TAG, "syncDataSettingsToMd failed", e);
        } finally {
            data.recycle();
        }
    }
}
