# Jelly Star: hardware and feature status

Tested on hardware with LineageOS 23.2 and 24.0 built from this tree (kernel modules, DTB and DTBO built from source since 2026-11-22). Keep this file up to date when
something is tested or fixed.

## Working

| Area | Feature | Notes |
|---|---|---|
| Display | Screen, touch, backlight | |
| Display | Auto-brightness | Light sensor drives the backlight |
| Display | Auto-rotate | |
| Buttons | Power, volume up/down | |
| Buttons | Capacitive back / home / recents | Haptic feedback via `cap_touch.kl`; declared as hardware keys, so no on-screen navigation by default and LineageOS's Settings > System > Buttons (long-press/double-tap actions, navbar toggle) is available |
| Buttons | Red shortcut key | Settings > System > Buttons > Additional buttons: flashlight, back light, camera, or pass to apps (e.g. Key Mapper). Flashlight and back light also work with the screen off |
| Audio | Speaker, microphone | |
| Audio | Headphone jack (wired headset) | Detected and used for audio. On the test unit it was not detected for a while (on stock too), later it worked with an AUX headset: most likely the plug or headset |
| Audio | FM radio | Tuning works with a wired headset as antenna (tested 2026-10-27). |
| Audio | Bluetooth media audio (A2DP), aptX | Tested with EPOS ADAPT 660 (again on 24.0, 2026-12-01) |
| Audio | Bluetooth headset microphone (HFP) | Works in calls/VoIP; voice recorder apps use the phone mic (normal Android behaviour) |
| Connectivity | Wi-Fi 2.4 and 5 GHz | 802.11ac |
| Connectivity | Wi-Fi hotspot, USB tethering, Bluetooth tethering | Hotspot also tested over 4G mobile data |
| Connectivity | Bluetooth | Factory MAC address kept |
| Connectivity | NFC | Reads bank cards (Metrodroid) and works as a card (an NFC gym check-in app); TMS chip, AOSP NFC stack |
| Connectivity | USB file transfer (MTP) | |
| Connectivity | USB OTG (host mode) | Since 20261203: the phone powers plugged-in devices and switches to host mode. Tested with another phone (recognized as a USB device, with *USB controlled by: This device*) and a mouse charging from the phone. A USB stick or keyboard not tested yet |
| Connectivity | GPS | |
| Storage | microSD card | Tested by a user with a 1 TB card in the SIM tray |
| Camera | Rear (12 MP) and front (8 MP) photo | DMA errors, preview lines and reboots with the source-built kernel fixed in 20261203 (the camera clocks now follow the core voltage like on stock) |
| Camera | 1080p video recording | Hardware H.264 encoder, audio recorded |
| Media | 1080p video playback | Hardware decoder (`c2.mtk.avc.decoder`), smooth; HEVC and VP9 hardware decoders also present |
| Camera | Torch / flash | Both LEDs work; torch uses the cold LED, like stock |
| Sensors | Accelerometer, gyroscope, magnetometer, light, proximity, step counter | |
| Security | Fingerprint | Enroll and unlock |
| Security | File-based encryption, SELinux enforcing | With a PIN, user storage stays locked after reboot until the PIN is entered |
| Lights | Front RGB LED | LineageOS's notification and battery light through the lights HAL (since 2026-11-25): any colour, per-app colours, blinking (mixed colours blink correctly since 2026-11-26). Replaced the app's own front-LED settings |
| Lights | Back LED | Quick Settings tile "Back light" with a brightness slider; pulses for notifications, breathes while charging (screen off), flashes for incoming calls. Toggle broadcast for key remappers |
| Lights | IR blaster | |
| Power | Charging, battery reporting | Wall and USB-PD chargers fixed in 20261129 (before, they could show "Connected, not charging"). USB-PD chargers charge at full speed since 20261204: about 2 A into the battery with a 5 V / 3 A PD contract (before, a PD charger that USB detection saw as a computer port stayed at 500 mA). Battery usage estimates use stock's power profile (2000 mAh, measured component currents) |
| Power | Charging control | Settings > Battery > Charging control (LineageOS's): stops charging at the chosen level and runs the phone from the charger. Replaced our own charge limit on 2026-11-25. Tested on 2026-12-04: above the limit, charging stops and the phone runs from the charger |
| Power | Charging while powered off | About 2 A, as when on: 5 % → 84 % in 45 minutes (2026-12-06), and the battery percentage after booting matched the battery voltage. Power key boots from the charging screen |
| Power | Standby / deep sleep | About 0.6 %/hour overnight (100 % → 94 % in 10 hours) |
| Modem | Firmware, IMEI, network search | Emergency-only camping without a SIM; Danish emergency number list loads |
| Telephony | Calls, SMS, 4G mobile data | Tested with Lycamobile on Telia's network (238-20). This network does not allow VoLTE for the SIM (it reports no IMS voice support), so calls use 2G. The modem reports this MVNO as roaming, so data needs "Roaming" enabled for the SIM |
| Telephony | VoLTE (HD voice over 4G) | Tested with 3 Denmark (238-06): IMS registers over LTE and calls stay on 4G with HD audio. Uses MediaTek's stock `ImsService`. Offered for every SIM (CarrierConfig overlay); it registers wherever the network allows VoLTE for the SIM (not Lycamobile on Telia). Some carriers only allow VoLTE on phones they have approved |
| Telephony | Mobile data on Verizon | Tested on Verizon (311-480), 24.0, 2027-01-01: LTE data, also after a reboot before first unlock and after airplane mode; VoLTE calls both ways, SMS, APN menu. Needs the modem to be told that data is on (`datasync/`), and the VoLTE provisioning requirement off (CarrierConfig overlay) |
| Telephony | Speakerphone | |
| Telephony | MMS | Reported working by a user with RedPocket (AT&T network, USA) on a removable eSIM card.|
| Telephony | Foreign SIMs | Tested with a Faroese Telecom SIM (288-01) roaming on TDC: calls and SMS work. VoLTE does not register while roaming (TDC reports VoLTE support, the modem does not attempt IMS), most likely no VoLTE roaming between the two carriers. Data uses LineageOS's worldwide APN list |
| Install | First install from stock, following the README | Tested 2026-10-16 with the public release files: stock V01.00.04 → flash `boot`, `vendor_boot`, `dtbo`, `vbmeta` with fastboot → Lineage Recovery → format data → `adb sideload` → setup screen. The phone's bootloader was already unlocked, so the unlock confirmation itself was not re-tested |
| Install | A/B OTA updates, `adb sideload` updates | Release-key signed builds via `sign-build.sh` |
| Install | Phones updated to Android 16 by Unihertz's OTA (Android 13 partition layout with `init_boot`) | Fixed in 20261028-2; older releases bootloop there. The bootloader takes the first-stage ramdisk from `init_boot`, whose ramdisk is empty on these phones, and only loads `vendor_boot`'s first ramdisk fragment, so the build (`Android.mk`) puts a copy of the first-stage ramdisk into that fragment, as stock does. Tested 2026-10-28 on the Android 13 layout: normal boot and recovery, with an empty and with an empty-ramdisk `init_boot` |
| Install | Back to stock with SP Flash Tool | Works (Download Only, stock V01.00.04 with blank `misc` and `metadata`). USB timeouts during writing can need a few retries; reconnect in download mode each time |
| Apps | microG | LineageOS's built-in signature spoofing for the official microG apps: install microG Services and Companion as normal apps, Self-Check passes. No special build needed |
| Apps | Public transport and gym check-in | Rejsekort's Rejsebillet app (Danish public transport) and an NFC gym check-in app work. Tested with microG installed and Magisk's DenyList hiding root from them |
| Apps | Root (Magisk, KernelSU) | Each release has `boot-magisk-v*.img` and `boot-kernelsu-v*.img` (KernelSU in LKM mode, since 20261203): flash one to the active slot (`fastboot flash boot_a` or `boot_b`). Or patch this build's `boot.img` in the Magisk app. With Magisk, after each update use "Install to inactive slot" only once the Updater has finished |

## Not working / not supported

| Feature | Reason |
|---|---|
| Play Integrity | No integrity verdict at all (NO_INTEGRITY, even Basic fails), measured with microG and with root hidden from microG by Magisk's DenyList; Device and Strong integrity are not possible. The bootloader has to stay unlocked, and this MediaTek bootloader cannot be relocked with custom signing keys. Apps that require Play Integrity (some banking and payment apps, Google Wallet tap-to-pay) will not work; apps that don't use it are unaffected. This build does not and will not spoof attestation. |
| Face unlock | Not included: stock face unlock is SenseTime's and only works with Unihertz's modified framework. |
| 5G | Not supported by the hardware: the Helio G99 has a 4G modem. |
| Factory sensor test (`*#*#3377#*#*`) | Stock-only app. |
| Stock Unihertz extras | Agui apps, LED belt widget, power management tweaks: replaced by this tree's own Lights app or dropped. |
| Video calling (ViLTE) | Turned off (`rootdir/etc/init.jellystar.ims.rc`): it needs stock's `vtservice` (`media.VTS`), which this tree doesn't ship, and with it on, `ImsService` hangs waiting for that service and VoLTE stays down after the first IMS connection drop. |

## Not tested yet

| Feature | Needs |
|---|---|
| Wi-Fi calling | In progress. MediaTek's Wi-Fi offload service (inside `ImsService`) runs and reports Wi-Fi to the vendor ePDG daemon (`epdg_wod`); stock disables Wi-Fi calling at device level (`config_device_wfc_ims_available`). Being tested with that enabled on 3 Denmark |
| Emergency calls | Not to be tested by calling; number list verified |

