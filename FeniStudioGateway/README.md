# Feni Studio Gateway - Android Project Source

This folder contains the complete source code for the **Feni Studio Gateway** Android application.

## How to use:
1. **Download the project**: Go to **Settings > Export to ZIP** in AI Studio.
2. **Open in Android Studio**: Extract the files and open the project in Android Studio.
3. **Configure Firebase**: 
   - Go to the [Firebase Console](https://console.firebase.google.com/).
   - Create a new project or select an existing one.
   - Add an Android app with the package name: `com.fenistudio.gateway`.
   - Download the `google-services.json` file.
   - Place `google-services.json` in the `/app/` folder of this project.
4. **Build and Run**: Run Gradle sync and install the app on your Android device.

## Features:
- **bKash SMS Gateway**: Automatically detects bKash transaction SMS.
- **Firebase Firestore Integration**: Syncs payment data (Amount, TrxID) to your database.
- **Foreground Service**: Stays active in the background to ensure reliable tracking.
- **Boot Recovery**: Automatically restarts the service when the phone reboots.
