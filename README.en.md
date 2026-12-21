# 咔谱咔立得 · Kap Camera

[![Android CI](https://github.com/lhtakagi/kap_camera/actions/workflows/android.yml/badge.svg)](https://github.com/lhtakagi/kap_camera/actions/workflows/android.yml) [![v1.0.0](https://img.shields.io/badge/release-v1.0.0-176c65)](https://github.com/lhtakagi/kap_camera/releases/tag/v1.0.0) [![APK downloads](https://img.shields.io/github/downloads/lhtakagi/kap_camera/v1.0.0/kap_camera-1.0.apk?label=APK%20downloads)](https://github.com/lhtakagi/kap_camera/releases/tag/v1.0.0)

**[Download v1.0.0 APK](https://github.com/lhtakagi/kap_camera/releases/download/v1.0.0/kap_camera-1.0.apk)** · [中文](README.md) · [Report a bug](https://github.com/lhtakagi/kap_camera/issues/new/choose) · [Changelog](CHANGELOG.md) · [Contributing](CONTRIBUTING.md)

Kap Camera previews a timestamp, address and note before you take a photo. Choose from four watermark styles, then drag the overlay away from the subject. This Android 8+ test build uses a debug signature. Device compatibility testing is still pending.

## Take a photo

1. Grant camera access. Android 8 and 9 also need storage permission to save photos. Location is optional. Type an address manually or hide it if you prefer.
2. Tap to focus, pinch to zoom and long-press the watermark to move it. Tap the watermark to adjust its style. Choose the system clock, a fixed time or a custom starting time that advances with the device clock.
3. Save your settings and tap the shutter. Look in `Pictures/Kapu` in your gallery. Enable the original-photo option before shooting if you also need a clean copy.

## Data and limitations

Photos stay on your device. The app stores address history and favorites privately. System location and geocoding services may use the network. The map fetches tiles for the selected area from [OpenStreetMap contributors](https://www.openstreetmap.org/copyright) via osmdroid. If search or mapping fails, enter the address manually.

The editable overlay cannot certify when or where a photo was taken. The app copies some camera metadata but does not write custom text into EXIF time or GPS fields. Review both visible text and metadata before sharing photos.

## Build

Use JDK 17, Android SDK 35 and Build Tools 35.0.0. Run `bash gradlew :app:testDebugUnitTest :app:assembleDebug` or use `gradlew.bat` on Windows.

Find the debug build in `app/build/outputs/apk/debug/`. CI artifacts expire after seven days and may have different signatures from the published APK.
