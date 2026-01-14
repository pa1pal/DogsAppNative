# Android TV Setup Guide - DogsApp

## Overview
This app has been configured for Android TV compatibility. The app will now appear in the Android TV launcher and is optimized for TV navigation using D-pad/remote control.

## Changes Made

### 1. AndroidManifest.xml
- Added TV feature declarations (`android.software.leanback`, `android.hardware.type.television`)
- Made touchscreen optional (`android:required="false"`)
- Added `LEANBACK_LAUNCHER` category to MainActivity intent filter
- Added TV banner reference (`android:banner="@drawable/tv_banner"`)

### 2. TV Banner Asset
- Created `tv_banner.xml` in `res/drawable/`
- **IMPORTANT**: Replace this placeholder with a proper 320x180dp banner image (PNG/JPEG)
- Recommended: Create `res/drawable-xhdpi/tv_banner.png` at 320x180px

### 3. Dependencies
- Added Leanback library: `androidx.leanback:leanback:1.0.0`

### 4. Layouts
- Created landscape-specific layouts in `res/layout-land/`:
  - `fragment_main.xml` - Added padding for TV screens
  - `item_breed.xml` - Larger text (28sp), increased padding (24dp), min height 80dp
  - `fragment_details.xml` - Horizontal button layout, larger text (48sp for title, 20sp for buttons)

### 5. UI Improvements
- Created `item_focus_selector.xml` for better D-pad navigation visual feedback
- Added TV-specific dimensions in `res/values-television/dimens.xml`
- Updated MainFragment to use GridLayoutManager (2 columns) when running on TV
- Made all interactive items focusable for D-pad navigation

### 6. Code Changes
- `MainFragment.kt`: Added TV detection and GridLayoutManager for TV mode
- `BreedAdapter.kt`: Made list items focusable for TV navigation

## Testing on Android TV

### Option 1: Physical Android TV Device
1. Build the APK: `./gradlew assembleDebug`
2. Install via ADB: `adb connect <TV_IP_ADDRESS>` then `adb install app/build/outputs/apk/debug/app-debug.apk`
3. Find the app in the TV launcher (Apps section)

### Option 2: Android TV Emulator
1. Open Android Studio > Device Manager
2. Create a new Virtual Device
3. Select "TV" category and choose a TV device (e.g., "Android TV (1080p)")
4. Run the app on the TV emulator

## Recommended Next Steps

### 1. Replace the TV Banner
Create a professional banner image:
- Dimensions: 320x180dp (or 1280x720px for xxhdpi)
- Format: PNG with transparency or JPEG
- Content: App logo/name with attractive background
- Save as: `app/src/main/res/drawable-xhdpi/tv_banner.png`

### 2. Test Navigation
- Use D-pad to navigate through dog breed list
- Verify focus indicators are visible
- Test details screen button navigation
- Ensure all interactive elements are reachable via D-pad

### 3. Optional Enhancements
- Add TV-specific themes for better 10-foot UI experience
- Implement search functionality optimized for TV
- Add TV-specific animations for focus changes
- Consider using Leanback library components for a more native TV experience

## TV-Specific Features

### Layout Adaptations
- **Portrait (Mobile)**: Linear list, standard sizing
- **Landscape (TV)**: 2-column grid, larger text and padding

### Navigation
- All items are focusable and respond to D-pad/remote control
- Focus selector provides visual feedback
- GridLayoutManager provides efficient TV navigation

### Responsive Design
- Automatically detects TV mode using `UiModeManager`
- Switches between LinearLayoutManager (mobile) and GridLayoutManager (TV)
- TV-optimized spacing and sizing applied via landscape layouts

## Known Limitations
1. TV banner is currently a placeholder - needs replacement with actual brand asset
2. Some touch-optimized gestures may need additional TV input handling
3. Consider adding voice search support for TV remotes

## Build & Distribution
The app is now ready for:
- Google Play Store (Android TV section)
- Sideloading on Android TV devices
- Amazon Fire TV (with minor adjustments if needed)

## Support
If the app doesn't appear on TV:
1. Verify `LEANBACK_LAUNCHER` category is in manifest
2. Ensure TV banner asset exists
3. Check that features are marked `required="false"`
4. Confirm minSdk is compatible with TV device
