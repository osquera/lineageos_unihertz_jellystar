<div align="center">

# LineageOS for the Unihertz Jelly Star

**Unofficial LineageOS 24.0 (Android 17) for the 3" Unihertz Jelly Star.**<br>
A daily-driver phone without Google's or Unihertz's preinstalled apps.

[![Latest release](https://img.shields.io/github/v/release/osquera/lineageos_unihertz_jellystar?label=release&color=167c80)](https://github.com/osquera/lineageos_unihertz_jellystar/releases/latest)
![LineageOS 24.0](https://img.shields.io/badge/LineageOS-24.0-167c80)
![Android 17](https://img.shields.io/badge/Android-17-3ddc84)
[![Security patch](https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fosquera%2Flineageos_unihertz_jellystar%2Fbadges%2Fsecurity-patch.json&cacheSeconds=600)](https://github.com/osquera/lineageos_unihertz_jellystar/actions/workflows/upstream-check.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)
[![Downloads](https://img.shields.io/github/downloads/osquera/lineageos_unihertz_jellystar/total?color=orange&cacheSeconds=21600)](https://github.com/osquera/lineageos_unihertz_jellystar/releases)

**[⬇ Download](https://github.com/osquera/lineageos_unihertz_jellystar/releases/latest)** ·
[Install guide](#installing) ·
[What works](STATUS.md) ·
[Jelly Star settings](#jelly-star-settings) ·
[Updating](#updating) ·
[Unbrick / back to stock](#going-back-to-stock--unbricking)

<img src="docs/screenshots/lights_1.png" width="180" alt="Lights settings: back LED effects and front notification light">&nbsp;
<img src="docs/screenshots/redkey.png" width="180" alt="Red button settings">

</div>

## Highlights

| ✅ Works | ❌ Doesn't work |
|---|---|
| Calls, SMS, 4G data, **VoLTE** (if your carrier allows it), hotspot | Play Integrity: some banking and payment apps, Google Wallet tap-to-pay |
| Wi-Fi, Bluetooth audio incl. aptX, NFC (reading and as a card), GPS | Wi-Fi calling and video calling (not yet) |
| Fingerprint, both cameras, IR blaster, all sensors | Face unlock |
| Front RGB LED and back LED effects, red button actions, charging control, power on for alarms | |
| Encryption, SELinux enforcing, OTA updates via the Updater app | |

The full list, including what's still untested, is in [STATUS.md](STATUS.md).

## Installing

> [!WARNING]
> - **Installing wipes the phone.** Back up everything first.
> - **Your phone must be running stock Android 16 firmware** (see *What you need*). Installing
>   on top of Android 13 firmware, or a GSI running on it, can leave the phone unable to boot.
>   Use release 20261028-2 or newer: older releases bootloop on phones that got Android 16
>   through Unihertz's own updater.
> - **The bootloader must stay unlocked**, so Play Integrity fails (not even Basic): apps
>   that require it, like some banking and payment apps and Google Wallet tap-to-pay, will not
>   work. This build does not spoof attestation.
> - **Never relock the bootloader with LineageOS installed.** The bootloader only trusts
>   Unihertz's signing key and has no way to add your own (no `avb_custom_key` as on
>   Pixels), so a relocked phone refuses to boot, and unlocking again needs a booting Android.
> - You do this at your own risk. The release contains Unihertz's stock vendor images and
>   firmware, which are not open source.

### What you need

- A Unihertz Jelly Star on **stock Android 16 firmware, V01.00.04 or later**. EEA and non-EEA
  phones both work: the firmware is the same software for both regions (the build was tested on
  an EEA phone). Check *Settings > About phone > Build number*, which should read like
  `Jelly Star_EEA_V01.00.04`.
- **Every Jelly Star shipped with Android 13.** If yours still runs it, update to Android 16
  first, with the stock system updater or SP Flash Tool's **Firmware Upgrade**
  ([see below](#going-back-to-stock--unbricking)), boot it once, then start here. Either way
  works from release 20261028-2 on: Unihertz's updater keeps the Android 13 partition layout
  (with extra `init_boot` partitions), which older releases bootlooped on.
- A computer with [Android platform-tools](https://developer.android.com/tools/releases/platform-tools)
  (`adb` and `fastboot`) and a USB-C data cable. Use the current version: older `fastboot`
  versions stop at `fastboot reboot recovery` with "unknown reboot target recovery". On macOS,
  Homebrew's `fastboot` failed at `fastboot flashing unlock` with `usb_write failed with status
  e00002c0`; Google's platform-tools download (or a Linux computer) worked.
- From the [latest release](https://github.com/osquera/lineageos_unihertz_jellystar/releases/latest):
  `boot.img`, `vendor_boot.img`, `dtbo.img`, `vbmeta.img`, the
  `lineage-24.0-*-UNOFFICIAL-jellystar-signed.zip` and `SHA256SUMS`. Check the downloads:
  ```sh
  sha256sum -c SHA256SUMS
  ```
- Recommended: Unihertz's stock Android 16 firmware for your region, for going back
  ([EEA](https://drive.google.com/drive/folders/1Tqz0NYr2a9XLjOBRl-tcZYJKMoDMSjuE) or [non-EEA](https://drive.google.com/drive/folders/1lbFlSkkFQlNyOaGL8HdICZ0pH1tgte79)).

### Steps

1. **Enable developer options.** Settings > About phone > tap *Build number* seven times.
   Then in Settings > System > Developer options, turn on **OEM unlocking** and
   **USB debugging**. (If the bootloader is already unlocked, *OEM unlocking* is greyed out
   with "Bootloader is already open"; that's fine.)
2. **Unlock the bootloader** (this wipes the phone). Connect the phone, allow USB debugging
   when asked, then:
   ```sh
   adb reboot bootloader
   fastboot flashing unlock
   ```
   Confirm on the phone with **Volume Up**. The prompt only stays up for a few seconds; if you
   miss it, run `fastboot flashing unlock` again.
3. **Flash the boot images** from the release. `vendor_boot` contains Lineage Recovery; the
   four images belong together, so flash all of them:
   ```sh
   fastboot flash boot boot.img
   fastboot flash vendor_boot vendor_boot.img
   fastboot flash dtbo dtbo.img
   fastboot flash vbmeta vbmeta.img
   fastboot reboot recovery
   ```
4. **Format data** in Lineage Recovery: *Factory reset > Format data/factory reset*. Do this
   **before** sideloading.
5. **Install LineageOS:** *Apply update > Apply from ADB*, then on the computer:
   ```sh
   adb sideload lineage-24.0-*-UNOFFICIAL-jellystar-signed.zip
   ```
   The progress on the computer stops at about 47% and then prints `Total xfer: 1.00x`;
   that means it's done.

   If `adb sideload` says *unauthorized* or *no devices*, the phone isn't waiting for the
   package yet: choose *Apply update > Apply from ADB* on the phone and run the command again.

   > [!WARNING]
   > Don't reboot until the computer shows `Total xfer: 1.00x`. Until then the phone has the
   > LineageOS boot images but no system, and rebooting leaves it in a boot loop that only
   > [SP Flash Tool](#going-back-to-stock--unbricking) can get it out of.
6. When the computer shows `Total xfer: 1.00x`, recovery asks **"To install additional
   packages, you need to reboot recovery first. Do you want to reboot to recovery now?"**
   Choose **No** (it's only for add-ons such as [Google apps](#google-apps-optional)), then
   **Reboot system now**. The first boot takes a few minutes and ends on the setup screen.

   Every boot first shows an **"Orange State"** warning ("OS not being verified or Custom
   OS"). That's normal for any phone with an unlocked bootloader: it continues by itself
   after 5 seconds.

> [!NOTE]
> Tested from stock V01.00.04 to the setup screen on 2026-10-16, on a phone whose bootloader
> was already unlocked, so the unlock confirmation itself (step 2) wasn't re-tested. Please
> open an issue if a step doesn't work as described.

### After installing

- **Mobile data on some prepaid SIMs** (e.g. Lycamobile) needs *Roaming* turned on for the
  SIM, because the network reports them as roaming.
- **Apps known to work** (with microG): Rejsekort's Rejsebillet app (Danish public transport)
  and an NFC gym check-in app. Phone-as-a-card NFC works.

### Apps without Google: F-Droid, microG and root (optional)

LineageOS comes without an app store. A common setup without Google's apps:

1. **F-Droid** (app store for open-source apps): download the APK from
   [f-droid.org](https://f-droid.org) on the phone and open it; allow the browser to install
   apps when asked.
2. **microG** (lets apps that need Google services work: push notifications, Google sign-in,
   maps): LineageOS allows the official microG apps to spoof Google's signature, so no
   special build is needed. Use microG *or* [Google apps](#google-apps-optional), not both.
   - In F-Droid: *Settings > Repositories > +*, add `https://microg.org/fdroid/repo`, then
     install **microG Services** and **microG Companion**. (Or download both from
     [microG's releases](https://github.com/microg/GmsCore/releases); not the `-hw` files,
     which are for Huawei phones.)
   - Open **microG Settings > Self-Check** and tap every unticked item to grant what it asks
     for. Turn on *Cloud Messaging* for push notifications, and add a Google account under
     *Accounts* if you need one. Reboot once.
3. **Apps from Google Play**: install **Aurora Store** from F-Droid. It downloads apps from
   Google Play, anonymously or with your account.
4. **Root** (Magisk): releases include `boot-magisk-v*.img`, this release's `boot.img`
   already patched with [Magisk](https://github.com/topjohnwu/Magisk) (the version is in the
   file name).
   - Flash it: `adb reboot bootloader`, `fastboot flash boot boot-magisk-v*.img`,
     `fastboot reboot`.
   - Install the Magisk app of the **same version** from
     [Magisk's releases](https://github.com/topjohnwu/Magisk/releases), open it and accept
     *Requires Additional Setup*; the phone reboots once, then root works. Grant root to apps
     in Magisk's *Superuser* tab.
   - You can also patch `boot.img` in the Magisk app yourself and flash `magisk_patched-*.img`
     the same way.
   - **After each update:** updates replace `boot`, so use Magisk's *Install to inactive slot*
     before rebooting, but only once the Updater has finished *installing* and offers to
     reboot. Magisk also switches to the other slot, and if the update isn't installed there
     yet, the phone bootloops.
   - Apps that refuse to run on rooted phones: enable *Zygisk* and the *DenyList* in Magisk's
     settings and add those apps to it. Apps that require Play Integrity still won't work
     (see [STATUS.md](STATUS.md)).

### Google apps (optional)

LineageOS comes without Google's apps. If you need the Play Store (paid apps, apps Aurora
Store can't download, Google backup), you can add **MindTheGapps** during the install.

> [!IMPORTANT]
> - Only works on releases **after 20261012**. On 20261012 the `product` partition has no free
>   space and MindTheGapps aborts with *"Install completed with status 1"*.
> - Install it **right after LineageOS, before the first boot**. Adding Google apps to a phone
>   that has already been set up usually causes crashes.
> - Use Google apps **or** microG, not both. Switching between them needs a clean install
>   (*Format data*), because both use the package name `com.google.android.gms`.
> - Play Integrity still fails, so apps that require it won't work with Google apps either.

1. Download the latest **MindTheGapps 17.0.0 arm64** zip from
   [MindTheGapps' releases](https://github.com/MindTheGapps/17.0.0-arm64/releases/latest).
   LineageOS 24.0 is Android 17; the 16.0.0 packages don't install on it.
2. Follow the install steps above up to step 5 (sideloading LineageOS).
3. At step 6, when recovery asks *"To install additional packages, you need to reboot recovery
   first"*, choose **Yes**. Recovery restarts.
4. *Apply update > Apply from ADB*, then on the computer:
   ```sh
   adb sideload MindTheGapps-17.0.0-arm64-*.zip
   ```
   If recovery warns that the package's signature can't be verified, choose **Yes** to
   continue (MindTheGapps isn't signed with this build's keys).
5. Choose **No** when asked about more packages, then **Reboot system now**.

Updates through the Updater app keep Google apps: MindTheGapps installs an `addon.d` script
that LineageOS runs after each update.

The Play Store may refuse to sign in on an uncertified device. If so, register the phone at
[google.com/android/uncertified](https://www.google.com/android/uncertified) with its Google
Services Framework ID (shown by apps such as *Device ID*), wait a few minutes, then clear the
Play Store's data and try again.

## Jelly Star settings

The phone's extra hardware is set up in a few places in Settings.

### Lights: back LED and front notification LED

*Settings > Display > Lights*: back light brightness and effects (pulse for notifications,
breathe while charging, flash for incoming calls).

The front RGB LED is LineageOS's notification and battery light: colours (also per app) and
blinking under *Settings > Notifications > Notification light*, battery colours under
*Settings > Battery > Battery light*.

<p>
<img src="docs/screenshots/display_lights.png" width="200" alt="Settings > Display, with the Lights entry at the bottom">
</p>

To switch the back light on and off quickly, add the **Back light** tile to Quick Settings:
pull down Quick Settings, tap the pencil (edit) icon and drag *Back light* in. Long-pressing the
tile opens the Lights screen. Key remapping apps can toggle it with the broadcast
`org.lineageos.jellystar.ledbelt.action.TOGGLE`.

### Red button

*Settings > System > Buttons > Additional buttons* (its summary shows the current action): toggle the flashlight, toggle the back light, open the
camera, or *Let apps decide* to leave the button to an app such as Key Mapper. Flashlight and
back light also work with the screen off; in a pocket the button is ignored.

<p>
<img src="docs/screenshots/buttons_redbutton.png" width="200" alt="Settings > System > Buttons, with Additional buttons under Extras showing the red button's action">
<img src="docs/screenshots/redkey.png" width="200" alt="Red button screen with the four actions">
</p>

### Charging control

*Settings > Battery > Charging control* (LineageOS's own): stop charging at a set level to slow
battery wear. While charging is stopped, the phone runs from the charger.

### Power on and off

*Settings > System > Power on and off*:
- **Power on for alarms** (on by default): if the phone is off when an alarm is due, it turns
  on 2 minutes before, so the alarm rings.
- **Scheduled power off and on**: off and on times and days. A notification a minute before
  powering off lets you cancel; it doesn't power off during a call.

Turning on works with the phone off and while it charges switched off.

## Updating

- **Settings > System > Updater** finds, downloads and installs new releases from this
  repository. Apps and data are kept.
- Or manually: Lineage Recovery > *Apply update > Apply from ADB*, then
  `adb sideload <newer zip>`. Use a zip at least as new as the recovery you are running, or
  recovery stops at a "downgrade" prompt.

### Upgrading from LineageOS 23.2

The Updater doesn't install a new LineageOS version (it says "major LineageOS version upgrades
must be installed manually"). Install the 24.0 zip from recovery instead; apps and data stay,
**don't format data**:

1. Back up anything important, just in case.
2. Settings > System > Developer options > *Advanced restart* on, then hold the power key >
   *Restart* > *Recovery* (or `adb reboot recovery`).
3. *Apply update > Apply from ADB*, then `adb sideload lineage-24.0-*-UNOFFICIAL-jellystar-signed.zip`.
4. Answer **No** to "reboot recovery", then *Reboot system now*.

Magisk users: flash the release's `boot-magisk-v*.img` afterwards (or patch again), since the
update replaces `boot`.

## Going back to stock / unbricking

MediaTek's **SP Flash Tool v6** with Unihertz's stock firmware works even when the phone no
longer boots (tested 2026-10-16). If it fails with a USB timeout while writing, unplug,
reconnect in download mode and run it again; it can take a few attempts. Use **Firmware
Upgrade** (needed to switch partition layouts, e.g. from Android 13 firmware) or **Download
Only**, never *Format All + Download*: it erases the IMEI and calibration data, which the phone
cannot work without. Power the phone off, hold Volume Up + Volume Down and plug in USB.

**Restoring stock with the SP Flash Tool window:**

1. Download the stock **Android 16** firmware for your region (links below) and unzip it.
   Don't use the LineageOS release files here.
2. In SP Flash Tool, choose `download_agent/flash.xml` from the unzipped firmware folder as
   the download XML. Don't edit that file.
3. Select **Download Only** (or Firmware Upgrade, see above), then click **Download**.
4. Plug in the phone: switched off with Volume Up + Volume Down held, or just as it is if it
   boot loops (see below). If SP Flash Tool times out, unplug, click Download again and plug
   back in.

When the flash finishes, the phone boots stock Android. If it lands in stock recovery
instead, choose the factory reset there. To install LineageOS again, start from
[step 1](#steps); if *OEM unlocking* is off again, redo step 2 too.

**If the phone boot loops** and won't stay off, you don't need the button timing: the phone
passes through its *preloader* USB mode for a second on every restart, and SP Flash Tool
can catch it when it's waiting: click Download, then plug in the looping phone. If the
window keeps missing it, on Linux a loop in a **terminal** that keeps restarting SP Flash
Tool catches it (this is the tested way). Run these commands from the unzipped firmware folder (the one with
`download_agent/flash.xml`), with `SPFT` set to where SP Flash Tool is:

```sh
SPFT=$HOME/Downloads/SP_Flash_Tool_v6.2228_Linux
for i in $(seq 1 150); do
  sudo LD_LIBRARY_PATH=$SPFT:$SPFT/lib $SPFT/SPFlashToolV6 -f download_agent/flash.xml -c download > spft_log.txt 2>&1 && break
  grep -q -E 'connect brom successed|enter DA mode START' spft_log.txt && { tail -20 spft_log.txt; break; }
  sleep 2
done
```

Start it, then plug in the looping phone and leave it until the flash finishes (`-c download`
is *Download Only*). Good to know:

- `lsusb` showing **"MediaTek Inc. MT6227"** (`0e8d:0003`) is the chip's BootROM mode, whatever
  the chip; SP Flash Tool v6 doesn't connect there. The mode it needs is the *preloader*
  (`0e8d:2000`).
- If SP Flash Tool fails at once with an empty `error_msg:`, something else has grabbed the
  phone's USB port: stop ModemManager (`sudo systemctl stop ModemManager`) and, on
  Ubuntu/Debian, remove `brltty`.
- If the phone stays dark instead, unplug it and hold **Power + Volume Down for about
  30 seconds**, then plug it in again while the loop runs.

- **Back to stock:** Unihertz's stock Android 16 firmware for your region
  ([EEA](https://drive.google.com/drive/folders/1Tqz0NYr2a9XLjOBRl-tcZYJKMoDMSjuE) or [non-EEA](https://drive.google.com/drive/folders/1lbFlSkkFQlNyOaGL8HdICZ0pH1tgte79)), with blank `misc` and `metadata` images (otherwise the
  phone may keep booting into recovery). Use the **Android 16** firmware, never Android 13.
  Firmware Upgrade can **relock the bootloader** (tested 2026-10-29): to install LineageOS
  again, boot stock, turn on *OEM unlocking* and unlock as in step 2. If `fastboot flashing
  unlock` returns without asking on the phone, run it again.
- **Back to LineageOS without Android booting:** a `super` image made with `lpmake` from the
  signed target files, plus `boot`, `vendor_boot`, `dtbo`, `vbmeta` and blank `misc`,
  `metadata` and `userdata`.

Developers: on Linux use console mode with the `download_agent/flash.xml` wrapper, never the
scatter file directly. Older stock firmware (the original Android 13 releases) cannot be
flashed because of anti-rollback.

---

## For developers

| | |
|---|---|
| **SoC** | MediaTek Helio G99 (MT6789), `ro.board.platform=mt6789` |
| **RAM / Storage** | 8 GB / 256 GB UFS 2.2 |
| **Kernel** | 6.12.69-android16-6 GKI (Google's prebuilt), modules built from source, boot header v4 |
| **Partitions** | Virtual A/B, dynamic partitions, no recovery partition (recovery in `vendor_boot`) |
| **Screen** | 480x854, 3.0", density 220 |
| **Shipped** | Android 13, updated by Unihertz to Android 16 (`ro.product.first_api_level=33`) |

### Layout: vendor built from stock blobs

`vendor` is built from blobs extracted from Unihertz firmware V01.00.04
(`proprietary-files.txt`). The kernel side is described under *Kernel* below.

- SELinux: `device/mediatek/sepolicy_vndr` plus `sepolicy/vendor/` for the services and
  devices it doesn't cover.
- `system_dlkm` is mandatory: the stock first-stage fstab mounts it without `nofail`.
- The OTA zip ships the stock firmware images (`lk`, `tee`, `md1img`, ...) as well.

### What this tree adds

- **Bluetooth audio**: the stock `bluetooth.profile.*.enabled` properties lived in the stock
  system partition; without them only GATT/SAP/Hearing Aid start and headsets drop.
- **NFC**: the NFC feature XMLs must be in `/system/etc/permissions` (not vendor), otherwise
  `NfcNciApex` disables itself at boot. Ships the stock TMS-tuned `libnfc-nci.conf` in
  `/product/etc`.
- **VoLTE**: stock `ImsService` (`com.mediatek.ims`), `mediatek-ims-base` on the boot
  classpath, the video telephony libraries it loads, a compat override for its receivers, and
  a CarrierConfig overlay that offers VoLTE for every SIM (AOSP enables it for few carriers).
- **Lights and keys** (`ledbelt/`, one app replacing Unihertz's, which need their patched
  framework): back LED tile and effects (notifications, charging, incoming calls), red key actions
  (Settings > System > Red button), power on for alarms and on a schedule (Settings > System >
  Power on and off, through MediaTek's RTC power-on alarm). Writes go through init property
  triggers, since apps may not write LED sysfs nodes or open the RTC.
- **Charging control**: LineageOS's health HAL on MediaTek's charger command node.
- **Lights**: LineageOS's lights HAL for the screen backlight and the front RGB LED (MediaTek's
  lights HAL only ever lit one of its colours).
- **Small screen**: capacitive keys declared as hardware keys (no on-screen navigation bar by
  default), stock power profile for battery statistics.

### Bootloader and recovery quirks

- Unihertz's LK needs recovery as a separate vendor ramdisk fragment
  (`BOARD_INCLUDE_RECOVERY_RAMDISK_IN_VENDOR_BOOT`); otherwise every recovery boot halts with
  `ASSERT FAILED at (app/mt_boot/boot_info.c:333): idx < entry_cnt`.
- `init.recovery.mt6789.rc` must sit at the recovery ramdisk root, or recovery never appears
  on USB.
- The LK log of recent boots can be read from Android (root) with
  `dd if=/dev/block/by-name/expdb`.

### Kernel

Unihertz does not publish kernel source for this device. The kernel image is Google's GKI
build `6.12.69-android16-6-g86dc53cfe87f-ab15464463-4k`, unmodified (from the stock boot image;
in the vendor repo with the matching `system_dlkm.img`). Everything else is built from source
by LineageOS's `build_kernel`, as on other MediaTek GKI devices:

| Repository | Content |
|---|---|
| [`android_kernel_unihertz_jellystar_manifest`](https://github.com/osquera/android_kernel_unihertz_jellystar_manifest) | Kernel manifest: Google's kernel and Kleaf pinned to the GKI build above, plus the repos below |
| [`android_kernel_unihertz_jellystar-modules`](https://github.com/osquera/android_kernel_unihertz_jellystar-modules) | MediaTek's `kernel_device_modules-6.12` with the Jelly Star drivers and the device tree (DTB/DTBO) |
| [`android_kernel_unihertz_jellystar-mediatek_modules`](https://github.com/osquera/android_kernel_unihertz_jellystar-mediatek_modules) | MediaTek's vendor modules: Wi-Fi, Bluetooth, GPS, FM, Mali GPU |
| [`android_kernel_build_bazel_mgk_rules`](https://github.com/osquera/android_kernel_build_bazel_mgk_rules) | MediaTek's Kleaf rules for 6.12 (Motorola's), with DTB/DTBO support |
| [`android_device_unihertz_jellystar-kernels`](https://github.com/osquera/android_device_unihertz_jellystar-kernels) | Module load lists; `build_kernel` puts the build output next to them |

The DTB goes into `vendor_boot` in a one-entry DT table whose file size must equal the table's
`total_size`: Unihertz's LK rejects a padded one (`ufdt_apply_overlay(): Bad fdt size!`) and the
phone boot-loops. The kernel build script packages it that way. The tree's structure started
from [`iasnezhkov/android_device_ikko_mindone`](https://github.com/iasnezhkov/android_device_ikko_mindone)
on the same MT6789 platform.

### Building

```sh
repo init -u https://github.com/LineageOS/android.git -b lineage-24.0
repo sync
# device/unihertz/jellystar = this repo
# vendor/unihertz/jellystar = github.com/osquera/proprietary_vendor_unihertz_jellystar
#   (branch lineage-24.0), or run extract-files.py on the stock V01.00.04 firmware
# device/unihertz/jellystar-kernels = github.com/osquera/android_device_unihertz_jellystar-kernels
# apply the patches in patches/ (see patches/README.md)
source build/envsetup.sh
lunch lineage_jellystar-cp2a-userdebug
build_kernel    # see below
mka bacon
# or, for a release-key signed build (keys in ~/.android-certs, see the script):
JOBS=6 device/unihertz/jellystar/sign-build.sh
```

`build_kernel` syncs `LineageOS/android_kernel_unihertz_jellystar_manifest`, which doesn't exist
until the device is official. Until then, set up the kernel source from this account once and
skip that sync:

```sh
mkdir -p out-kernel/unihertz_jellystar && cd out-kernel/unihertz_jellystar
repo init -u https://github.com/osquera/android_kernel_unihertz_jellystar_manifest -b lineage-24.0
repo sync -c && touch .out-dir && cd ../..
SKIP_KERNEL_SYNC=1 build_kernel
```

### Installing a build without the Updater

From Android with root adb: push `payload.bin` and `payload_properties.txt` from the zip to
`/data/ota_package/` and run
`update_engine_client --payload=file:///data/ota_package/payload.bin --headers="$(cat /data/ota_package/payload_properties.txt)" --update`.
Remove an `adb remount` overlay first (`/data/gsi/remount`, `/metadata/gsi/remount`, reboot),
or update_engine refuses with `kOverlayfsenabledError`.
