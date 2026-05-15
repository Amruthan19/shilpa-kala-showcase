# 🪨 Shilpa-Kala Showcase
### *Connecting Ancient Art with the Modern Buyer*

> **Project #99 — Android App Development using GenAI**
> National Pride | Heritage Preservation | Artisanal Empowerment

---


## Download App
[Click here to download APK](https://drive.google.com/file/d/1QGhL-ggZ1SAXNsxWisPF0EgsDvO8cbt0/view?usp=sharing)

## 📖 Table of Contents

- [Problem Statement](#-problem-statement)
- [Vision](#-vision)
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Architecture](#-architecture)
- [Firebase Setup](#-firebase-setup)
- [How to Run](#-how-to-run)
- [User Roles & Flow](#-user-roles--flow)
- [Screens Overview](#-screens-overview)
- [Success Criteria](#-success-criteria)
- [Impact Goals](#-impact-goals)

---

## 🧩 Problem Statement

Stone carvers (*Shilpis*) in places like **Shivarapatna, Karnataka** create world-class idols and sculptures, but they have **no digital presence**. International and national buyers don't know how to reach them, and the art is slowly fading as the younger generation sees no modern way to market it.

---

## 💡 Vision

**Shilpa-Kala Showcase** is a *Digital Gallery* for traditional stone and wood carvers. It is a portfolio app where a Shilpi can:

- Upload photos of their **ongoing and finished works**
- Document their **creative process** step by step
- Connect with **national and international buyers**
- Share the **heritage story** behind their carving style

It bridges **Ancient Art** with the **Modern Buyer** by providing a verified platform for master craftsmen.

---

## ✅ Features

### 🎨 For Artists (Shilpis)
| Feature | Description |
|---|---|
| **Publish Artwork** | Upload title, category, image URL, materials, price, description |
| **Process Journey** | Document creation steps with images (Raw Stone → Finished Idol) |
| **Heritage Story** | Add carving style and historical context for each artwork |
| **Edit Artwork** | Update any artwork details after publishing |
| **Delete Artwork** | Remove artwork with confirmation dialog |
| **Portfolio View** | See all published works in one place |
| **Edit Profile** | Update name, specialization, experience, WhatsApp number |
| **Real-time Gallery** | Artworks appear instantly after publishing |

### 🛒 For Collectors (Buyers)
| Feature | Description |
|---|---|
| **Live Gallery** | Browse all artworks in real-time, updates instantly |
| **Category Filter** | Filter by Stone, Wood, Traditional, Modern, Textile, Ceramic, Mixed Media |
| **Process Button** | View the step-by-step creation journey for any artwork |
| **Artwork Detail** | Full detail page with zoom, heritage story, metadata |
| **WhatsApp Inquiry** | One-tap inquiry with pre-filled message including Product ID |
| **Artist Profile** | View artist's full portfolio and background |
| **Edit Profile** | Update collector name |

### 🔐 Authentication
- Google Sign-In via Firebase Auth
- Role selection during onboarding (Artist / Collector)
- Persistent login state

### 🎬 Animations
- Staggered card fade-in on gallery load
- Category chip spring scale animation
- Card press scale effect
- Pull-to-refresh with animated indicator
- Process Journey steps slide in from right
- Empty state fade + slide animation
- Pulsing loading indicator
- Title shimmer animation

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose |
| **Architecture** | MVVM (ViewModel + StateFlow) |
| **Backend** | Firebase Firestore (real-time) |
| **Authentication** | Firebase Auth (Google Sign-In) |
| **Image Loading** | Coil (with crossfade + placeholder) |
| **Image Zoom** | `net.engawapg.lib:zoomable` |
| **Navigation** | Jetpack Navigation Compose |
| **Async** | Kotlin Coroutines + Flow |
| **Build** | Gradle (Kotlin DSL) |

---

## 📁 Project Structure

```
com.example.shilpa_kalashowcase/
│
├── model/
│   ├── Artwork.kt              # Artwork data model
│   ├── TimelineStep.kt         # Process journey step model
│   └── UserProfile.kt          # User profile model
│
├── repository/
│   └── FirebaseRepository.kt   # All Firestore + Auth operations
│
├── viewmodel/
│   ├── AuthViewModel.kt        # Authentication state management
│   └── ArtworkViewModel.kt     # Artwork CRUD + real-time flows
│
├── ui/
│   ├── artist/
│   │   ├── ArtistDashboardScreen.kt   # Artist home + publish + edit/delete
│   │   └── ArtistProfileScreen.kt     # Public artist portfolio view
│   │
│   ├── auth/
│   │   ├── LoginScreen.kt             # Google Sign-In screen
│   │   └── OnboardingScreen.kt        # Role selection screen
│   │
│   ├── details/
│   │   └── ArtworkDetailsScreen.kt    # Full artwork detail with zoom
│   │
│   ├── home/
│   │   └── VisitorHomeScreen.kt       # Collector gallery with animations
│   │
│   └── theme/
│       ├── Color.kt                   # App color palette
│       ├── Theme.kt                   # Material3 theme
│       └── Type.kt                    # Typography (Serif fonts)
│
└── MainActivity.kt             # Navigation host + auth routing
```

---

## 🏗 Architecture

```
┌─────────────────────────────────────────────┐
│                   UI Layer                   │
│  Compose Screens + Dialogs + Animations      │
└────────────────────┬────────────────────────┘
                     │ observes StateFlow
┌────────────────────▼────────────────────────┐
│               ViewModel Layer                │
│  AuthViewModel    ArtworkViewModel           │
│  - authState      - allArtworks (real-time) │
│  - signIn/Out     - artistArtworks          │
│  - updateProfile  - addArtwork              │
│                   - deleteArtwork           │
│                   - updateArtwork           │
└────────────────────┬────────────────────────┘
                     │ suspend functions + flows
┌────────────────────▼────────────────────────┐
│             Repository Layer                 │
│            FirebaseRepository                │
│  - Auth (Google Sign-In)                    │
│  - Firestore CRUD                           │
│  - Real-time Flows (callbackFlow)           │
└────────────────────┬────────────────────────┘
                     │
┌────────────────────▼────────────────────────┐
│              Firebase Backend                │
│  Firestore Database   Firebase Auth         │
└─────────────────────────────────────────────┘
```

---

## 🔥 Firebase Setup

### Firestore Collections

#### `artworks` collection
| Field | Type | Description |
|---|---|---|
| `id` | String | Auto-generated document ID |
| `title` | String | Artwork name |
| `category` | String | Stone / Wood / Traditional / Modern / etc. |
| `description` | String | Artwork description |
| `image` | String | Main image URL |
| `materialsUsed` | Array | Additional view image URLs |
| `materials` | String | Raw material used |
| `price` | Number | Price in INR (0 = On Request) |
| `artistId` | String | UID of the artist |
| `carvingStyle` | String | e.g. Hoysala, Tanjore, Vijayanagara |
| `heritageStory` | String | Historical context of the style |

#### `artworks/{id}/timeline` subcollection
| Field | Type | Description |
|---|---|---|
| `id` | String | Step document ID |
| `artworkId` | String | Parent artwork ID |
| `description` | String | "Step Title: Step Description" |
| `image` | String | Work-in-progress image URL |
| `order` | Number | Step sequence number |

#### `users` collection
| Field | Type | Description |
|---|---|---|
| `id` | String | Firebase Auth UID |
| `name` | String | Display name |
| `email` | String | Google email |
| `role` | String | "Artist" or "Collector" |
| `specialization` | String | e.g. Stone Carving (Artists only) |
| `experience` | String | Years of experience (Artists only) |
| `whatsappNumber` | String | Contact number (Artists only) |

### Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    match /artworks/{artworkId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;

      match /timeline/{stepId} {
        allow read: if request.auth != null;
        allow write: if request.auth != null;
      }
    }

    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null
                   && request.auth.uid == userId;
    }
  }
}
```

---

## 🚀 How to Run

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17+
- Android device / emulator (API 26+)
- Firebase project with Firestore + Auth enabled

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/Amruthan19/shilpa-kala-showcase.git
   cd shilpa-kala-showcase
   ```

2. **Add Firebase config**
   - Go to [Firebase Console](https://console.firebase.google.com)
   - Download `google-services.json`
   - Place it in `/app/google-services.json`

3. **Enable Google Sign-In  and email/password**
   - Firebase Console → Authentication → Sign-in method → Google → Enable
   - Firebase Console → Authentication → Sign-in method → Email/Password → Enable

4. **Set Firestore Rules**
   - Firebase Console → Firestore → Rules → paste the rules above → Publish

5. **Build & Run**
   ```bash
   ./gradlew assembleDebug
   ```
   Or press ▶ in Android Studio

### Dependencies (`app/build.gradle`)
```gradle
// Jetpack Compose
implementation "androidx.compose.ui:ui"
implementation "androidx.compose.material3:material3"
implementation "androidx.navigation:navigation-compose"

// Firebase
implementation "com.google.firebase:firebase-firestore-ktx"
implementation "com.google.firebase:firebase-auth-ktx"
implementation "com.google.android.gms:play-services-auth"

// Image loading
implementation "io.coil-kt:coil-compose"

// Image zoom
implementation "net.engawapg.lib:zoomable:1.5.1"

// Coroutines
implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android"
```

---

## 👥 User Roles & Flow

```
App Launch
    │
    ▼
Google Sign-In
    │
    ├─── New User ──► Onboarding Screen
    │                      │
    │              Select Role
    │              ┌────────────────┐
    │              │                │
    │           Artist           Collector
    │              │                │
    │              ▼                ▼
    │       Fill Profile      Collector Home
    │       (specialization,  (ready to browse)
    │        experience,
    │        WhatsApp)
    │
    ├─── Existing Artist ──► Artist Dashboard
    │                            │
    │                    ┌───────┴────────┐
    │                    │                │
    │             New Collection    My Works List
    │             (Publish form)    (Edit / Delete)
    │                    │
    │             Process Journey
    │             (Step by step)
    │
    └─── Existing Collector ──► Visitor Home
                                     │
                              Browse Gallery
                                     │
                         ┌───────────┴──────────┐
                         │                      │
                   Artwork Detail          Process View
                   (Zoom + Info)          (Creation steps)
                         │
                  WhatsApp Inquiry
                  (Pre-filled message
                   with Product ID)
```

---

## 📱 Screens Overview

| Screen | Role | Description |
|---|---|---|
| `LoginScreen` | Both | Google Sign-In with app branding |
| `OnboardingScreen` | Both | Role selection (Artist/Collector) |
| `ArtistDashboardScreen` | Artist | Portfolio stats, publish, edit, delete |
| `ArtistProfileScreen` | Both | Public portfolio grid view |
| `VisitorHomeScreen` | Collector | Animated gallery with category filters |
| `ArtworkDetailsScreen` | Both | Full detail with zoom, heritage, process |

---

## 🏆 Success Criteria

| Criteria | Status | Implementation |
|---|---|---|
| Handle 20+ high-res images without lag | ✅ | Coil with crossfade, LazyVerticalGrid |
| Inquiry button includes Product ID | ✅ | `artwork.id.take(8).uppercase()` in WhatsApp message |
| Premium minimalist gallery UI | ✅ | Serif fonts, cream palette, card-based layout |
| Zoom feature for sculpture details | ✅ | `net.engawapg.lib:zoomable` on hero image |
| Timeline / Work-in-Progress feature | ✅ | Process Journey with step cards |
| Heritage Story section | ✅ | Dark card with carving style + historical context |
| WhatsApp integration | ✅ | Intent with `wa.me` deep link |

---

## 🌍 Impact Goals

### 🤝 Artisanal Empowerment
Rural master craftsmen get a **global digital window** for their skills. A Shilpi in Shivarapatna can now reach buyers in Mumbai, London, or New York.

### 🇮🇳 Export Potential
Facilitates **Make in India** for high-value traditional crafts. The WhatsApp inquiry flow enables direct artist-to-buyer transactions without middlemen.

### 🏛 Heritage Preservation
Each artwork documents the **carving style, historical context, and step-by-step process**. This creates a living digital archive of rare techniques that might otherwise be lost.

---

## 📸 Sample Artworks Included

The app includes 20 pre-loaded example artworks covering:

| Style | Examples |
|---|---|
| **Hoysala** | Bracket Figure, Chennakeshava Panel |
| **Vijayanagara** | Celestial Nandi, Hampi Chariot Wheel |
| **Chola** | Dancing Nataraja |
| **Pallava** | Durga Mahishasura, Mahabalipuram Shore Relief |
| **Tanjore** | Saraswati Veena |
| **Kalinga** | Konark Sun Wheel |
| **Rajasthani** | Ganesha Blessing, Mahavira Tirthankara |
| **Gandhara** | Buddha Meditation |
| **Kerala** | Kathakali Mask |
| **Tribal** | Naga Warrior Totem |
| **Odisha** | Pattachitra Panel |
| **Bidri** | Bidriware Flower Vase |
| **Channapatna** | Painted Elephant |

---

## 👨‍💻 Developer Notes

- **Real-time updates**: `getAllArtworksFlow()` uses Firestore `addSnapshotListener` — any artwork published by any artist appears on the collector screen instantly without refresh.
- **Role routing**: `MainActivity.kt` reads `user.role` from Firestore and routes to `dashboard` (Artist) or `home` (Collector).
- **Price parsing**: Accepts `₹50,000` or `50000` formats — strips symbols before `toDoubleOrNull()`.
- **Process steps**: Saved as a Firestore subcollection under each artwork document. The step `description` field uses format `"Title: Description"` for easy parsing.
- **Image hosting**: Uses direct image URLs. Recommended hosts: Imgur, Cloudinary, Firebase Storage.

---

## 📄 License

This project was created for educational purposes as part of an Android App Development course using Generative AI tools.

---

*Built with ❤️ to preserve India's stone carving heritage*
*"Every chisel strike is a prayer, every sculpture a legacy"*
