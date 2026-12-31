/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.jellystar.datasync;

/** The argument array of MediaTek's syncDataSettingsToMd. */
final class DataSettings {
    static final int UNCHANGED = -2;

    private DataSettings() {}

    /** Order: data on, roaming on, default data slot, two settings we leave as they are. */
    static int[] build(boolean dataOn, boolean roamingOn, int defaultSlot) {
        return new int[] {
                dataOn ? 1 : 0, roamingOn ? 1 : 0, defaultSlot, UNCHANGED, UNCHANGED};
    }
}
