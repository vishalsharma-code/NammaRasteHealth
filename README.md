# Namma Raste Health 🛣️

**Namma Raste Health** is a modern Android application designed to track and improve road quality. It empowers users to report road damages, view road health scores, and access essential road-side assistance. The app features a premium, nature-inspired UI with a focus on ease of use and real-time data visualization.

---

## 🌟 Key Features

### 1. **Road Health Dashboard**
*   View a curated list of recent road health status.
*   **Modern UI**: High-contrast Material 3 cards with "Glassmorphism" effects.
*   **Health Pills**: Visual health scores for quick identification.

### 2. **Interactive Map & "Digital Life Book"**
*   **Dynamic Polylines**: Roads are drawn as thick, rounded lines on the map.
*   **Color-Coded Status**:
    *   🟢 **Green (>80)**: Good Condition.
    *   🟡 **Yellow (50-80)**: Fair Condition.
    *   🔴 **Red (<50)**: Poor Condition (requires attention).
*   **Life Book Bottom Sheet**: Tap any road to see the contractor name, warranty countdown, and last maintenance date.

### 3. **Smart Damage Reporting**
*   **CameraX Integration**: Capture high-quality images of road issues directly in the app.
*   **GPS Auto-Capture**: Automatically attaches precise Latitude/Longitude to every report.
*   **Visual Feedback**: Instant "flash" effect and progress tracking during submission.

### 4. **User Personalization**
*   **Secure Auth**: Firebase Email/Password login and registration.
*   **Custom Profile**: Add your name, phone number, and a profile photo.
*   **Persistent Storage**: Profile photos are stored in app-private storage for 100% reliability.
*   **Gamification**: Earn "Contribution Points" and level up as you help the community.

### 5. **Essential Utilities**
*   **Emergency Contacts**: One-tap access to Highway assistance (1033), Police (100), Ambulance (108), and more.
*   **Offline Maps**: Capability to view road data without an active internet connection.
*   **Dark Mode**: Instant theme switching from the professional sidebar.

---

## 🛠️ Tech Stack

| Layer | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | 1.9.22 |
| **Architecture** | MVVM (ViewModel, LiveData) | Latest |
| **UI Framework** | Android Views + XML + ViewBinding | SDK 34 |
| **Database** | Room (SQLite Abstraction) | 2.6.1 |
| **Navigation** | Navigation Component (NavGraph) | 2.7.6 |
| **Auth** | Firebase Authentication | 32.7.0 |
| **Maps** | Google Maps SDK for Android | 18.2.0 |
| **Camera** | CameraX | 1.3.1 |
| **Image Loading** | Glide | 4.16.0 |

---

## 🚀 Setup Instructions

### 1. Prerequisites
*   Android Studio Hedgehog or later.
*   A Google Cloud Project with **Maps SDK for Android** enabled.
*   A Firebase Project with **Auth (Email/Password)** enabled.

### 2. Google Maps API Key
1.  Open `app/src/main/AndroidManifest.xml`.
2.  Locate the `com.google.android.geo.API_KEY` meta-data tag.
3.  Replace the value with your actual API key:
    ```xml
    <meta-data
        android:name="com.google.android.geo.API_KEY"
        android:value="YOUR_REAL_API_KEY" />
    ```

### 3. Firebase Configuration
*   Ensure `app/google-services.json` is present in the project. (Note: A template is provided in the repository).

---

## 📱 User Flow Demo
1.  **Login**: Create an account or sign in.
2.  **Dashboard**: Tap "Report Damage".
3.  **Report**: Snap a photo, add a description, and save.
4.  **Recalculate**: Watch the road's health score drop in real-time.
5.  **Map**: Tap the road line to see the updated "Digital Life Book".

---

## 🤝 Contribution
Contributions are welcome! Help us make the roads of our city safer and smoother.

---

**Developed with ❤️ for Namma Raste.**
