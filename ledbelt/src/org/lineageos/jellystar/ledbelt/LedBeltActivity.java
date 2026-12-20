/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.jellystar.ledbelt;

import android.app.Activity;
import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.Switch;

/** Back light settings; opened from Settings and by long-pressing the tile. */
public class LedBeltActivity extends Activity {
    private Switch mOnSwitch;
    private SeekBar mSlider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledbelt);
        Insets.apply(findViewById(android.R.id.content));

        mOnSwitch = findViewById(R.id.light_on);

        // The slider sets the level. While the light is off, it lights up only during dragging
        // as a preview, and goes off again on release.
        mSlider = findViewById(R.id.brightness);
        mSlider.setMin(1);
        mSlider.setMax(LedBelt.MAX);
        mSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                LedBelt.setBrightness(progress);
                LedBelt.saveLevel(LedBeltActivity.this, progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (!mOnSwitch.isChecked()) {
                    LedBelt.setBrightness(0);
                }
            }
        });

        bindSwitch(R.id.fx_notification, LedBeltEffects.KEY_NOTIFICATION);
        bindSwitch(R.id.fx_charging, LedBeltEffects.KEY_CHARGING);
        bindSwitch(R.id.fx_call, LedBeltEffects.KEY_CALL);

    }

    @Override
    protected void onResume() {
        super.onResume();
        // The tile and the red button can switch the light while this screen is in the background.
        mOnSwitch.setOnCheckedChangeListener(null);
        mOnSwitch.setChecked(LedBelt.isOn());
        mOnSwitch.setOnCheckedChangeListener((v, checked) ->
                LedBelt.setBrightness(checked ? LedBelt.getSavedLevel(this) : 0));
        mSlider.setProgress(LedBelt.isOn() ? LedBelt.getBrightness() : LedBelt.getSavedLevel(this));
    }

    private void bindSwitch(int id, String key) {
        Switch view = findViewById(id);
        view.setChecked(LedBelt.isEffectEnabled(this, key));
        view.setOnCheckedChangeListener((v, checked) -> LedBelt.setEffectEnabled(this, key, checked));
    }
}
