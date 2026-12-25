# PetFirstAid (Native Android App)

Offline-first emergency pet first-aid Android application built with **Kotlin**, **Jetpack Compose (Material 3)**, **Room Database**, **Navigation Compose**, **Google Play Services Location**, **OSMDroid (OpenStreetMap)**, and **Overpass API**.

## Features Implemented

1. **Emergency First Aid Guide** (`Choking`, `Snake Bites`, `Heatstroke`, `Poisoning`, `Wounds`)
   - Emergency warning signs, numbered step-by-step guidance, safe immediate actions, actions to avoid (explicitly warning against dangerous home treatments), when to call a vet, and bundled offline vector illustrations.
2. **Offline First Aid Library**
   - All guides and vector illustrations are bundled inside the APK and stored locally in Room Database.
   - Instant local search across titles, warning signs, steps, safe actions, actions to avoid, and vet criteria.
   - Live Online / Offline status indicator via `ConnectivityManager.NetworkCallback`.
3. **Nearby Veterinary Finder**
   - Runtime location permission request with rationale dialog and graceful denial/settings handling.
   - Current location via `FusedLocationProviderClient` (with `LocationManager` fallback).
   - Live veterinary clinic search via free OpenStreetMap Overpass API (no API key required) + interactive OSMDroid map.
   - One-tap phone dialer with confirmation dialog + Google Maps turn-by-turn navigation.
   - Save live clinics or manually add/edit/delete offline emergency vet contacts in Room.
4. **Pet Profile Management**
   - Add, edit, and delete Dog or Cat profiles (name, species, age, breed, allergies, medical conditions, emergency notes).
   - Save owner emergency information offline in Room (`user_settings`).
5. **Emergency SOS & Checklist**
   - Large SOS button linked to your primary saved emergency vet with mandatory confirmation before opening the dialer (supports optional `CALL_PHONE` permission with safe `ACTION_DIAL` fallback).
   - Offline pet summary to read aloud to the vet + guide shortcuts + universal offline emergency steps.
   - Emergency checklist across 4 categories (`First-Aid Kit`, `Emergency Vet Contacts`, `Pet Medical Info`, `Preparation Tasks`) with progress bar, custom items, reset all, and automatic Room persistence.

## Building the Release APK

This workspace machine does not currently have **JDK 17**, **Android Studio**, or the **Android SDK** installed. Follow these steps on a machine with Android Studio (Koala or newer) or JDK 17 + Android SDK Platform 35:

### Option A — Android Studio (Recommended)
1. Open **Android Studio** -> **Open** -> select the `PetFirstAid` folder.
2. Let Gradle sync automatically (Android Studio downloads Gradle 8.9 and dependencies).
3. Run unit tests: right-click `app/src/test` -> **Run Tests**.
4. Build the release APK: **Build** -> **Generate App Bundles or APKs** -> **Generate APKs** (or **Generate Signed Bundle / APK...** for a production keystore).
5. Output location:
   `PetFirstAid/app/build/outputs/apk/release/app-release.apk`

### Option B — Command Line (with JDK 17 & Android SDK installed)
```powershell
cd PetFirstAid
gradle :app:testDebugUnitTest
gradle :app:assembleRelease
```
(If you prefer Gradle Wrapper, run `gradle wrapper --gradle-version 8.9` once to generate `gradlew` and `gradle-wrapper.jar`.)

### Optional Production Signing Key
To sign the release APK with your own keystore instead of the default debug fallback, create `PetFirstAid/keystore.properties` (gitignored):
```properties
storeFile=path/to/your-release-key.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```

## Installing & Testing on a Real Android Phone

### Install via USB (`adb`)
1. Enable **Developer options** and **USB debugging** on your Android phone.
2. Connect the phone via USB and run:
   ```powershell
   adb install -r PetFirstAid\app\build\outputs\apk\release\app-release.apk
   ```

### Install directly on phone
1. Copy `app-release.apk` to your phone (USB, Drive, or email).
2. Tap the APK file and allow **Install unknown apps** if prompted.
3. Tap **Install** and open **PetFirstAid**.

### Real-Device Test Checklist
- **Offline test**: Turn ON Airplane Mode (Wi-Fi & mobile data OFF). Confirm status pill says **Offline**, all 5 guides + illustrations open, search works, pet profiles & checklist persist after closing/reopening the app, and saved vet contacts are visible.
- **Database persistence**: Add a dog/cat profile, save a primary emergency vet, check off checklist items, swipe-close the app from Recents, reopen, and verify all data remains saved.
- **Location permission**: Tap **Nearby Vet -> Find Nearby Vets**. Test denying permission (verify friendly explanation + Open App Settings button + saved offline contacts still usable), then allow permission and confirm map + nearby clinics load when online.
- **Phone dialer**: Tap **SOS** -> large red SOS button -> verify confirmation dialog appears BEFORE the phone dialer opens. Test both **Open Dialer** and **Direct Call**.
- **Navigation**: Verify all 5 bottom bar tabs (**Home**, **First Aid**, **Nearby Vet**, **Pet Profile**, **Checklist**), guide detail back arrow, SOS back arrow, and Android system back button.
