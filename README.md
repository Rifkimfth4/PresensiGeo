# 📍 PresensiGeo — Offline-First Geolocation & Face Detection Attendance App

![Kotlin](https://img.shields.io/badge/Kotlin-1.9%2B-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-SDK%2026%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%7C%20Offline--First-orange?style=for-the-badge)

**PresensiGeo** is a native Android attendance application engineered with **Kotlin** and **Jetpack Compose**. Designed for field operations and low-connectivity environments, it combines real-time **GPS Geofencing**, **Mock Location (Fake GPS) detection**, **on-device Face Detection**, and an **offline-first background synchronization pipeline** so attendance records are never lost.

---

## ✨ Key Features

* **GPS Geofencing & Anti-Fraud Validation:** Validates user proximity within a **100-meter radius** of the target coordinates using `FusedLocationProviderClient` and blocks mock/spoofed GPS locations.
* **Smart Selfie Verification (CameraX + ML Kit):** Integrates **CameraX** with **Google ML Kit Face Detection** to ensure a real face is present before enabling capture, complete with automatic image resizing and Base64 compression.
* **Offline-First Storage & Auto-Sync:** Persists check-in and check-out logs locally in **Room Database** with unique `client_uuid` keys for idempotency. **WorkManager** automatically queues and syncs pending records via **Retrofit** once internet connectivity is restored.
* **Visual Attendance History:** Displays real-time sync status badges (`Tersinkron` vs. `Antrean Offline`), timestamps, distance metrics, and circular selfie thumbnails.
* **One-Tap Excel Export (`.csv`):** Generates UTF-8 BOM encoded CSV reports via Android `FileProvider` for instant sharing and clean column formatting in Microsoft Excel or Google Sheets.

---

## 📱 App Preview

| Geofencing & Home Screen | Face Detection Camera | Synced History | Excel (.csv) Export |
| :---: | :---: | :---: | :---: |
| ![Home Screen](screenshots/home.jpeg) | ![Camera Screen](screenshots/camera.jpeg) | ![History](screenshots/history.jpeg) | ![Excel Export](screenshots/excel.jpeg) |

---

## 🛠️ Tech Stack & Architecture

Built following Google's recommended **MVVM (Model-View-ViewModel)** and unidirectional data flow (`StateFlow`) guidelines:

| Layer | Technologies |
| :--- | :--- |
| **UI & Navigation** | Jetpack Compose, Material Design 3, Navigation Compose |
| **Concurrency** | Kotlin Coroutines, StateFlow |
| **Local Persistence** | Room Database (SQLite), SharedPreferences |
| **Background Sync** | WorkManager, Retrofit 2, OkHttp |
| **Hardware & AI** | CameraX, Google ML Kit Face Detection, Play Services Location |
| **File Sharing** | Android `FileProvider` (CSV with UTF-8 BOM) |

---

## 📂 Project Structure

```text
com.rifki.presensigeo
├── data
│   ├── local          # Room Entity, DAO, Database & Preferences
│   ├── remote         # Retrofit Client, API Service & DTOs
│   └── repository     # Single Source of Truth (Offline-First Repository)
├── ui
│   ├── screen         # HomeScreen & CameraScreen (Jetpack Compose)
│   ├── theme          # Material 3 ColorScheme & Typography
│   └── viewmodel      # AttendanceViewModel & State Management
├── util               # LocationHelper, FaceAnalyzer, ImageUtils & CsvExporter
├── worker             # SyncAttendanceWorker (WorkManager)
└── MainActivity.kt    # Navigation Host & Entry Point
```

---

## 🚀 Getting Started

### Option 1: Install Pre-Built APK
1. Go to the **[Releases](https://github.com/Rifkimfth4/PresensiGeo/releases)** section of this repository.
2. Download the latest `PresensiGeo.apk` file onto your Android device (Android 8.0 / API 26 or higher).
3. Allow installation from unknown sources when prompted and grant **Location** and **Camera** permissions.

### Option 2: Build from Source
1. Clone this repository:
   ```bash
   git clone [https://github.com/Rifkimfth4/PresensiGeo.git](https://github.com/Rifkimfth4/PresensiGeo.git)
   ```
2. Open the project in **Android Studio** and let Gradle sync all dependencies.
3. Configure your target geofence coordinates in `util/LocationHelper.kt`:
   ```kotlin
   const val DEFAULT_TARGET_LAT = -6.86642
   const val DEFAULT_TARGET_LNG = 110.73146
   const val MAX_RADIUS_METERS = 100f
   ```
4. Set your backend or webhook endpoint in `data/remote/RetrofitClient.kt`:
   ```kotlin
   private const val BASE_URL = "[https://your-api-endpoint.com/](https://your-api-endpoint.com/)"
   ```
5. Click **Run (`Shift + F10`)** to deploy to a physical device or emulator.

---

## 👤 Author

**Ahmad Rifki Maftuh**  
Informatics Engineering — Universitas Semarang  
* [GitHub](https://github.com/Rifkimfth4)
* [LinkedIn](https://www.linkedin.com/in/rifki-maftuh-912519300 )
