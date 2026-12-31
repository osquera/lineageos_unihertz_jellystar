/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.jellystar.datasync;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

public class DataSettingsTest {
    @Test
    public void dataOnWithoutRoaming() {
        assertArrayEquals(new int[] {1, 0, 0, -2, -2}, DataSettings.build(true, false, 0));
    }

    @Test
    public void roamingWithDataOff() {
        assertArrayEquals(new int[] {0, 1, 0, -2, -2}, DataSettings.build(false, true, 0));
    }

    @Test
    public void defaultDataOnSecondSlot() {
        assertArrayEquals(new int[] {1, 1, 1, -2, -2}, DataSettings.build(true, true, 1));
    }
}
