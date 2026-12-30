# MyJournal 📖

<p align="center">
  <img src="UI/myjournal_app_icon.jpeg" alt="MyJournal App Icon" width="120" />
</p>

<h3 align="center">Your thoughts. Your memories. Your private space.</h3>

<p align="center">
  A private, offline-first Android journaling app for capturing life's moments, attaching media, organizing memories, and reflecting on your personal journey.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/Storage-Offline%20First-245B45" />
  <a href="https://github.com/apdiaziiiiz/myJournal-app/releases/latest">
    <img src="https://img.shields.io/github/v/release/apdiaziiiiz/myJournal-app?label=Latest%20Release&color=D6B56D" />
  </a>
</p>

---

## 📑 Table of Contents

- [Overview](#-overview)
- [Installation](#-installation)
- [Features](#-features)
- [App Navigation](#-app-navigation)
- [Screenshots](#-screenshots)
- [Technology Stack](#-technology-stack)
- [Architecture](#-architecture)
- [Privacy and Security](#-privacy-and-security)
- [Project Structure](#-project-structure)
- [Future Improvements](#-future-improvements)
- [Contributing](#-contributing)
- [Releases](#-releases)
- [License](#-license)

---

## 🌿 Overview

**MyJournal** is a personal journaling application built for people who want a calm, private, and organized space to document everyday life.

Write down your thoughts, record how you feel, attach photos, videos, and voice notes, and revisit your memories anytime.

Everything is stored locally on your device. No account or internet connection is required.

## 🚀 Installation

### Requirements

- Android device running **Android 8.0 (API 26)** or newer.
- MyJournal APK from the GitHub Releases page.

### Download

<p align="center">
  <a href="https://github.com/apdiaziiiiz/myJournal-app/releases/latest">
    <img src="https://img.shields.io/badge/Download-Latest%20Release-245B45?style=for-the-badge&logo=android&logoColor=white" />
  </a>
</p>

- 📦 [**Download the Latest Release**](https://github.com/apdiaziiiiz/myJournal-app/releases/latest)
- 📚 [**Browse All Releases**](https://github.com/apdiaziiiiz/myJournal-app/releases)

### Install the Application

1. Open the latest release page.
2. Download the APK file attached to the release.
3. Open the downloaded APK on your Android device.
4. Allow **Install unknown apps** from your browser or file manager if prompted.
5. If Google Play Protect displays a warning, review its scan options before proceeding.
6. Install and open MyJournal.
7. Complete your profile and PIN setup.

## ✨ Features

### 🔐 Privacy and Setup

- First-launch setup with personal name, optional profile photo, and 4-digit or 6-digit PIN.
- Dedicated PIN unlock screen with circular keypad and dot indicators.
- Persistent local app preferences.
- Journal lock and biometric unlock preferences.
- Personal profile management.

### 🛡️ Automatic Lock Behavior

Choose when MyJournal should automatically lock:

- **Immediately:** Lock the app when you leave it or switch to another application.
- **When App Closes:** Keep the app unlocked when temporarily switching between applications.
- **This Session:** Keep the app unlocked during the current session.
- Save your preferred lock behavior.
- Require PIN or biometric authentication when the configured lock condition is reached.

### 📝 Personal Journaling (Memories)

- Create, view, edit, favorite, and delete memories.
- Separate **View** and **Edit** modes.
- Live word count and timestamps.
- 8 colorful moods to describe how you feel.
- Write and organize personal memories in one place.

### ✍️ Rich-Text Editor

- Custom formatting toolbar displayed directly above the Android keyboard.
- **Bold:** Emphasize important text.
- **Underline:** Underline selected text.
- **Highlight:** Highlight important words and sentences.
- **Bulleted Lists:** Organize thoughts using bullet points.
- **Checklists:** Create and manage checklist items.
- **Headers:** Organize writing with different heading styles.
- **Text Colors:** Customize text colors.
- **Font Types:** Choose different font families.
- Keep the formatting toolbar available while writing without replacing the Android keyboard.
- Preserve formatted content when saving and reopening memories.

### 📎 Media Attachments

- Select existing photos, videos, and audio files from your device.
- Capture photos directly inside the app.
- Record videos and voice notes.
- Attach multiple media files to a memory.
- WhatsApp-style two-column media grid.
- Full-screen photo preview.
- Built-in audio playback.
- Store attached media in app-private storage for offline access.

### 🏠 Home

- Personalized dashboard with your profile name.
- Quick action to create a new memory.
- Recent memories and journal summary statistics.
- Quick lock toggle and archive shortcut.

### 📅 Calendar

- Browse memories using a monthly calendar.
- Navigate between months.
- Easily identify dates with recorded memories.
- Select a date to view its memories.

### 📚 History

- Search memories by text.
- Filter memories by mood or favorites.
- Sort and manage previous memories.
- Quickly find memories from your journal.

### 📊 Insights

- Total memories and writing streaks.
- Writing activity chart for the last 7 days.
- Mood distribution and mood calendar.
- Media memories summary.
- Personal milestones and writing habits.
- Explore your activity over time.

### 🎨 Themes and Appearance

- Dedicated Themes screen accessible through Settings.
- Seven original color themes:
  - Light
  - Black
  - Forest
  - Ocean
  - Lavender
  - Rose
  - Sand
- Expanded visual theme options, including:
  - Textured backgrounds.
  - Nature-inspired backgrounds.
  - Cartoon illustrations.
  - Gradient backgrounds.
- Color palette previews.
- Instantly apply a selected theme.
- Save theme preferences automatically.
- Restore the selected theme after restarting the app.
- Consistent appearance across the application.

### ⚙️ Settings and Data Management

- **Profile:** Update your display name and profile photo.
- **Security:** Manage PIN, biometric preferences, and automatic lock behavior.
- **Appearance:** Open the dedicated Themes screen and customize the app.
- **Data Management:**
  - Export journal data as a JSON backup.
  - Import an existing JSON backup.
  - Export memories as plain text.
  - Delete all application data.
- **About:** View application version, privacy information, and developer credit.

## 🧭 App Navigation

| Section | Purpose |
|---|---|
| **Home** | Personal dashboard and recent memories. |
| **Calendar** | Explore memories by date. |
| **History** | Search, filter, and manage memories. |
| **Insights** | Explore writing activity, moods, and milestones. |
| **Settings** | Manage profile, security, themes, and backups. |

## 📱 Screenshots

<p align="center">
  <b>Explore the MyJournal interface</b>
</p>

<p align="center">
  <a href="screenshots/home.jpg">Home Dashboard</a> &nbsp;•&nbsp;
  <a href="screenshots/calendar.jpg">Calendar View</a> &nbsp;•&nbsp;
  <a href="UI/pinpage.jpeg">PIN Unlock</a> &nbsp;•&nbsp;
  <a href="UI/setting.jpeg">Settings</a> &nbsp;•&nbsp;
  <a href="UI/writing-memory.jpeg">Writing Memory</a> &nbsp;•&nbsp;
  <a href="UI/themes.jpeg">Themes Collection</a>
</p>

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Modern declarative UI |
| Material 3 | UI components and design system |
| Room Database | Local database for memories and media |
| Hilt | Dependency injection |
| DataStore | Persistent application preferences |
| Navigation Compose | Multi-screen navigation |
| Kotlin Coroutines & Flow | Asynchronous operations and reactive state |
| Android Photo Picker | Selecting media from the device |
| MediaRecorder & MediaPlayer | Recording and playing audio |
| FileProvider | Secure file sharing and camera capture |

## 🏗️ Architecture

MyJournal follows a layered Android architecture:

- **UI Layer:** Jetpack Compose screens, reusable components, and themes (`ui/`).
- **ViewModel Layer:** Reactive state management using ViewModels and StateFlow.
- **Domain Layer:** Business logic, models, and repository interfaces (`domain/`).
- **Data Layer:** Room database, DAOs, entities, and repositories (`data/`).
- **DI Layer:** Dependency injection configuration using Hilt (`di/`).

## 🔒 Privacy and Security

- Works offline without requiring an internet connection or account.
- Memories and attached media are stored locally on your device.
- Profile information and application preferences are stored locally.
- No cloud synchronization or third-party tracking is required.

**Important:** Your journal data is stored on your device. Uninstalling the application or losing your device may result in data loss. Make regular backups using:

**Settings → Data Management → Export Journal Backup (JSON)**

Keep your backup file somewhere safe.

## 📂 Project Structure

```text
myJournal-app/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/myjournal/
│           │   ├── data/
│           │   ├── di/
│           │   ├── domain/
│           │   └── ui/
│           ├── res/
│           └── AndroidManifest.xml
├── gradle/
├── releases/               # Local APK builds
├── UI/                     # App icon and design images
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## 🔮 Future Improvements

- Stronger database and backup encryption.
- PDF export support.
- Home-screen widgets.
- Daily writing reminders.
- Additional personalization options.
- More organization tools and custom themes.

## 🤝 Contributing

Contributions, suggestions, and bug reports are welcome.

1. Fork this repository.
2. Create a new branch.
3. Make your changes.
4. Submit a pull request.

## 📦 Releases

MyJournal releases are published on GitHub.

- 🚀 [**Latest Release**](https://github.com/apdiaziiiiz/myJournal-app/releases/latest) — Download the newest version.
- 📚 [**All Releases**](https://github.com/apdiaziiiiz/myJournal-app/releases) — Browse previous versions, release notes, and APK files.

## 📄 License

This project is distributed under the MIT License. See the `LICENSE` file for more information.

---

<p align="center">
  Made with ❤️ by Abdiasiis using Kotlin and Jetpack Compose.
</p>

<p align="center">
  <b>MyJournal — Every memory deserves a place.</b>
</p>