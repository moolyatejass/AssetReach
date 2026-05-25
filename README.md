# 📦 AssetReach — Smart Lost & Found Management

> A modern Android application that digitizes and streamlines the lost & found process within organizations — colleges, corporates, and institutions.

![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Firestore%20%7C%20Auth%20%7C%20FCM-FFCA28?logo=firebase&logoColor=black)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-green)
![DI](https://img.shields.io/badge/DI-Hilt%20%2F%20Dagger-orange)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26-brightgreen)
![Target SDK](https://img.shields.io/badge/Target%20SDK-35-blue)

---

## 🚀 About The Project

Traditional lost & found management relies on notice boards, WhatsApp groups, and word-of-mouth — leading to unclaimed items, privacy issues, and zero accountability. **AssetReach** solves this by providing a **dedicated, organization-scoped digital platform** where users can:

- 📝 **Report** lost or found items with detailed descriptions
- 🔍 **Search & browse** a real-time inventory of active items
- 🤝 **Submit claims** with a secure, admin-verified approval workflow
- 🔔 **Get notified** in real-time via push notifications

All within a beautifully crafted, Material 3 interface.

---

## ✨ Key Features

### 🏢 Organization-Scoped Environments
Users are segregated into organizations using **unique invite codes**, ensuring item feeds are private and relevant to their specific community (e.g., a college campus or corporate office).

### 📋 Dual Reporting Streams
Dedicated workflows for reporting both **"Lost"** and **"Found"** items with name, description, category, and location details.

### 🔒 Secure Claim Verification
A structured claim flow where:
1. Users submit formal claims on found items
2. Claims are reviewed by an **Admin** on a dedicated dashboard
3. Contact information is revealed **only after Admin approval** — protecting privacy

### 🛡️ Role-Based Access Control
- **Users** — Report items, browse inventory, submit claims
- **Admins** — Full dashboard to manage items, verify claims, oversee organization

### 🔔 Push Notifications (FCM)
Real-time notifications for claim updates, approvals, and important alerts via Firebase Cloud Messaging.

### 🔐 Complete Auth Flow
Secure authentication with **Login**, **Registration**, and **Forgot Password** flows powered by Firebase Authentication.

---

## 🏗️ Architecture & Tech Stack

```
┌──────────────────────────────────────────────────┐
│                   UI Layer                        │
│       Jetpack Compose + Material 3 Design         │
├──────────────────────────────────────────────────┤
│                ViewModel Layer                    │
│     MVVM Pattern • Kotlin Coroutines & Flow       │
├──────────────────────────────────────────────────┤
│               Repository Layer                    │
│        AuthRepo • ItemRepo • OrgRepo              │
├──────────────────────────────────────────────────┤
│                Data Sources                       │
│   Firebase Auth • Firestore • Cloud Messaging     │
└──────────────────────────────────────────────────┘
```

| Category | Technology |
|---|---|
| **Language** | Kotlin 2.0 |
| **UI Framework** | Jetpack Compose (Material 3) |
| **Architecture** | MVVM (Model-View-ViewModel) |
| **Dependency Injection** | Hilt / Dagger |
| **Database** | Firebase Firestore (NoSQL) |
| **Authentication** | Firebase Authentication |
| **Push Notifications** | Firebase Cloud Messaging (FCM) |
| **Image Loading** | Coil |
| **Navigation** | Jetpack Navigation Compose (Type-safe) |
| **Async** | Kotlin Coroutines & StateFlow |
| **Serialization** | Kotlinx Serialization |
| **Build System** | Gradle (Kotlin DSL) with Version Catalogs |

---

## 📂 Project Structure

```
com.tejas.assetreach/
├── data/
│   ├── model/              # Data classes (Item, User, Organization, ClaimRequest)
│   ├── repository/         # AuthRepository, ItemRepository, OrgRepository
│   └── notification/       # FCM Messaging Service
├── di/                     # Hilt dependency injection modules
├── feature/
│   ├── auth/               # Login, Register, ForgotPassword screens + ViewModel
│   ├── home/               # Home dashboard with item feed
│   ├── admin/              # Admin dashboard for claim management
│   ├── org/                # Organization setup (Create / Join)
│   ├── detail/             # Item detail & claim submission
│   ├── myitems/            # User's reported items
│   ├── search/             # Search & filter functionality
│   ├── report/             # Report lost/found item form
│   └── profile/            # User profile management
├── navigation/             # Type-safe navigation graph & screen routes
├── ui/theme/               # Material 3 theme, colors, typography
├── util/                   # Utility functions & extensions
├── MainActivity.kt
└── AssetReachApp.kt        # Hilt Application class
```

---

## 📱 App Flow

```
Login / Register
       │
       ▼
 Organization Setup
  ┌────┴────┐
  │         │
Create    Join
  Org     (Invite Code)
  │         │
  └────┬────┘
       ▼
  Home Dashboard
  (Lost & Found Feed)
       │
  ┌────┼────────┐
  │    │        │
Report  Search  My Items
Item    Items
       │
       ▼
  Item Detail
       │
       ▼
  Submit Claim
       │
       ▼
  Admin Reviews
       │
  ┌────┴────┐
  │         │
Approve   Reject
  │
  ▼
Contact Info Revealed
(Item Returned ✅)
```

---

## 🛠️ Getting Started

### Prerequisites
- Android Studio Hedgehog (2024.1+) or later
- JDK 11+
- A Firebase project with Firestore, Auth, and FCM enabled

### Setup
1. **Clone the repository**
   ```bash
   git clone https://github.com/moolyatejass/AssetReach.git
   ```
2. **Open** the project in Android Studio
3. **Add your** `google-services.json` to the `app/` directory
4. **Sync** Gradle and **Run** on an emulator or physical device (API 26+)

---

## 📄 License

This project is developed as an academic/capstone project.

---

## 👤 Author

**Tejas** — Android Developer

[![GitHub](https://img.shields.io/badge/GitHub-moolyatejass-181717?logo=github&logoColor=white)](https://github.com/moolyatejass)

---

<p align="center">
  Built with ❤️ using Kotlin & Jetpack Compose
</p>
