#!/bin/bash
#
# SPDX-FileCopyrightText: 2026 The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#
# Makes boot-kernelsu-v<version>.img, the optional KernelSU-rooted boot image for a release:
# boot.img from sign-build.sh's signed-target_files.zip, patched with KernelSU's ksud in LKM mode
# (its kernel module for the android16-6.12 GKI), as the KernelSU app would patch it.
#
# Usage: device/unihertz/jellystar/make-kernelsu-boot.sh [signed-target_files.zip]
# Output goes to the current directory.

set -euo pipefail

KSU_VERSION=3.3.1
KSU_KMI=android16-6.12
KSUD_SHA256=29b50f946a3cc40b04aef3dd587adad227fe0f70edf9c56b02c84479f0b0e954
KSUINIT_SHA256=365c66e5435a9ecdb3dbb23ceda2d9253568defeee3682af95220087094eff5d
LKM_SHA256=7e25d68419d08535d35e3630d9f0ff1a08e97a7026d36e878991eecb13554d9f

target_files=$(realpath "${1:-signed-target_files.zip}")
[ -f "$target_files" ] || { echo "No $target_files, run sign-build.sh first"; exit 1; }

out=$(pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

url="https://github.com/tiann/KernelSU/releases/download/v$KSU_VERSION"
fetch() {
    curl -fsSL -o "$work/$1" "$url/$1"
    echo "$2  $work/$1" | sha256sum -c --quiet
}
# ksud for the build host, KernelSU's init for the phone, and its module for our kernel's KMI.
fetch ksud-x86_64-unknown-linux-musl "$KSUD_SHA256"
fetch ksuinit-aarch64 "$KSUINIT_SHA256"
fetch "lkm-aarch64-${KSU_KMI}_kernelsu.ko" "$LKM_SHA256"
chmod +x "$work/ksud-x86_64-unknown-linux-musl"

unzip -p "$target_files" IMAGES/boot.img > "$work/boot.img"

# boot.img holds the generic ramdisk on this phone; patching vendor_boot doesn't give root.
"$work/ksud-x86_64-unknown-linux-musl" boot-patch -b "$work/boot.img" \
    -m "$work/lkm-aarch64-${KSU_KMI}_kernelsu.ko" -i "$work/ksuinit-aarch64" --kmi "$KSU_KMI" \
    -o "$out" --out-name "boot-kernelsu-v$KSU_VERSION.img" | sed -n 's/^- //p'

echo "KernelSU boot image: $out/boot-kernelsu-v$KSU_VERSION.img"
