# GeoFenceWiFi - Auto WiFi at Home

An Android app that automatically enables WiFi when you arrive at a configured home location (geofence). Designed for elderly users who forget to switch from cellular data to WiFi at home.

## Features

- **Geofence Monitoring**: Uses Google Play Services Geofencing API to detect when you enter/exit a configured location
- **Auto WiFi Enable**: Automatically turns on WiFi when entering the home geofence
- **Persistent Notification**: Shows a notification with one-tap access to Mobile Data settings
- **Works Offline**: GPS-based geofencing works without internet connection
- **Boot Resilience**: Automatically restarts monitoring after device reboot
- **No Google Maps API Key Required**: Home location is pre-configured from 4 corner coordinates

## Pre-configured Home Location

The app comes with your home location hardcoded:
- **Center**: Latitude 21.231138, Longitude 70.398602
- **Radius**: 110.5 meters
- **Computed from 4 corners**:
  - 21.231206, 70.398670
  - 21.231116, 70.398700
  - 21.231075, 70.398532
  - 21.231154, 70.398504

## How It Works

1. Grant location permissions (fine, coarse, background) when first launching
2. Tap "Start Monitoring" to begin geofence monitoring
3. When you arrive home, WiFi automatically turns ON
4. A persistent notification appears - tap "Mobile Data Settings" to easily turn off cellular data
5. The app runs in background and survives reboots

## Important Limitation

**Android does not allow regular apps to toggle mobile data on/off programmatically.** The `MODIFY_PHONE_STATE` permission required for this is restricted to system/privileged apps only. This app provides the best alternative:
- ✅ Auto-enables WiFi when you arrive home
- ✅ One-tap notification button opens Mobile Data settings
- ❌ Cannot auto-disable mobile data (Android restriction)

## Building the APK (No Android Studio Required)

Since you can't run Android Studio locally, use GitHub Actions for cloud builds:

### Option 1: GitHub Actions (Recommended)

1. Create a GitHub repository and push this code:
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git branch -M main
   git remote add origin https://github.com/YOUR_USERNAME/GeoFenceWiFi.git
   git push -u origin main
   ```

2. Go to your repo on GitHub → Actions tab → "Build Android APK" workflow → Run workflow

3. Download the APK from the workflow artifacts:
   - `debug-apk`: app-debug.apk (for testing)
   - `release-apk`: app-release-unsigned.apk (for distribution)

### Option 2: Local Build (if you install JDK + Android SDK)

```bash
# Requires JDK 17 and Android SDK
./gradlew assembleDebug
# APK at: app/build/outputs/apk/debug/app-debug.apk
```

## Installation

1. Download the APK from GitHub Actions artifacts
2. Transfer to your Android device
3. Enable "Install from unknown sources" for your file manager/browser
4. Install the APK
5. Grant all requested permissions (Location, WiFi, Notifications)

## Permissions Required

- `ACCESS_FINE_LOCATION` - Precise GPS for geofencing
- `ACCESS_COARSE_LOCATION` - Backup location
- `ACCESS_BACKGROUND_LOCATION` - Monitor geofences when app is closed
- `CHANGE_WIFI_STATE` - Enable WiFi automatically
- `ACCESS_WIFI_STATE` - Check WiFi status
- `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_LOCATION` - Background monitoring
- `RECEIVE_BOOT_COMPLETED` - Restart monitoring after reboot
- `POST_NOTIFICATIONS` - Show persistent notification (Android 13+)
- `WAKE_LOCK` - Keep CPU awake for geofence checks

## Project Structure

```
app/src/main/
├── java/com/example/geofencewifi/
│   ├── GeoFenceApplication.kt       # Application class
│   ├── MainActivity.kt              # Main UI
│   ├── MainViewModel.kt             # UI state
│   ├── GeofenceMonitoringService.kt # Foreground service
│   ├── GeofenceBroadcastReceiver.kt # Geofence events
│   ├── BootReceiver.kt              # Boot completed handler
│   ├── WiFiStateReceiver.kt         # WiFi state changes
│   ├── data/                        # Room database (GeofenceEntity, Dao, Repository)
│   └── utils/
│       ├── GeofenceHelper.kt        # Geofence logic (hardcoded home)
│       └── LocationHelper.kt        # Location utilities
├── res/
│   ├── layout/activity_main.xml     # Main UI layout
│   ├── values/strings.xml           # Strings
│   ├── drawable/                    # Icons
│   └── xml/                         # Backup rules
└── AndroidManifest.xml              # Permissions & components
```

## Customizing Home Location

Edit `GeofenceHelper.kt` constants:
```kotlin
private const val HOME_LATITUDE = 21.23113775
private const val HOME_LONGITUDE = 70.3986015
private const val HOME_RADIUS_METERS = 110.5f
```

## License

MIT License - Feel free to use and modify for personal use.