# Halli-Santhe Digital 🏪
### Android App — Hyper-Local Artisan Marketplace

---

## Project Structure

```
HalliSanthe/
├── app/
│   ├── src/main/
│   │   ├── java/com/halliSanthe/
│   │   │   ├── activities/
│   │   │   │   ├── SplashActivity.kt       — Branded launch screen
│   │   │   │   ├── MainActivity.kt         — Home: product grid + search + categories
│   │   │   │   ├── MainViewModel.kt        — LiveData + Firestore flow for products
│   │   │   │   ├── ProductDetailActivity.kt— Full product view + Check Stock CTA
│   │   │   │   ├── UploadProductActivity.kt— Artisan upload form + image compression
│   │   │   │   ├── MessagesActivity.kt     — Inbox from sellers
│   │   │   │   └── ProfileActivity.kt      — User/seller profile setup
│   │   │   ├── adapters/
│   │   │   │   ├── ProductAdapter.kt       — RecyclerView + GridLayoutManager adapter
│   │   │   │   └── MessageAdapter.kt       — Messages list adapter
│   │   │   ├── models/
│   │   │   │   ├── Product.kt              — Firestore-mapped Parcelable data class
│   │   │   │   ├── Message.kt              — Message + Conversation models
│   │   │   │   └── User.kt                 — User profile model
│   │   │   ├── repository/
│   │   │   │   ├── ProductRepository.kt    — Firestore CRUD + Storage upload
│   │   │   │   └── MessageRepository.kt    — Real-time message flows
│   │   │   └── utils/
│   │   │       ├── Resource.kt             — Success/Error/Loading sealed class
│   │   │       └── Extensions.kt           — Kotlin extensions + PrefsHelper
│   │   ├── res/
│   │   │   ├── layout/                     — All XML layouts
│   │   │   ├── drawable/                   — Vector icons + shape backgrounds
│   │   │   ├── values/                     — Colors, strings, themes
│   │   │   ├── anim/                       — Splash animations
│   │   │   ├── menu/                       — Bottom navigation menu
│   │   │   ├── font/                       — Poppins font family
│   │   │   └── xml/                        — FileProvider paths
│   │   └── AndroidManifest.xml
│   ├── build.gradle
│   ├── google-services.json                ← REPLACE THIS
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## Setup Instructions

### Step 1: Firebase Setup (Required)

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create project: **HalliSanthe**
3. Add Android app with package: `com.halliSanthe`
4. Download `google-services.json` → replace `app/google-services.json`
5. Enable in Firebase Console:
   - **Firestore Database** → Start in test mode
   - **Firebase Storage** → Start in test mode

### Step 2: Add Poppins Fonts

Download from [Google Fonts](https://fonts.google.com/specimen/Poppins):
- `Poppins-Regular.ttf` → rename to `poppins_regular.ttf`
- `Poppins-SemiBold.ttf` → rename to `poppins_semibold.ttf`
- `Poppins-Bold.ttf` → rename to `poppins_bold.ttf`

Place all three in: `app/src/main/res/font/`

**OR** (quick workaround): Open `Find & Replace` in Android Studio, replace `@font/poppins_regular` / `@font/poppins_semibold` / `@font/poppins_bold` with `sans-serif` to use system fonts.

### Step 3: Open in Android Studio

1. Open Android Studio → **Open an existing project**
2. Select the `HalliSanthe/` folder
3. Wait for Gradle sync to complete
4. Run on emulator or device (minSdk 24 = Android 7.0+)

---

## Firestore Data Model

### `products` collection
```
{
  id: string (auto),
  name: string,
  description: string,
  price: number,
  category: string,          // "Toys" | "Textiles" | "Pottery" | "Jewellery" | "Food" | "Other"
  sellerName: string,
  sellerId: string,
  village: string,
  imageUrl: string,          // Firebase Storage URL
  stockCount: number,
  isAvailable: boolean,
  createdAt: long            // epoch ms
}
```

### `messages` collection
```
{
  id: string (auto),
  senderId: string,
  receiverId: string,
  productId: string,
  productName: string,
  message: string,
  senderName: string,
  receiverName: string,
  timestamp: long,
  isRead: boolean
}
```

---

## Features Implemented

| Feature | Status |
|---|---|
| Product grid (2-col RecyclerView + GridLayoutManager) | ✅ |
| Category filter chips | ✅ |
| Live search (client-side filter) | ✅ |
| Product detail view with collapsing toolbar | ✅ |
| Check Stock CTA (WhatsApp/SMS deep link) | ✅ |
| Artisan upload form | ✅ |
| Image picker (camera + gallery) | ✅ |
| Image compression (Compressor library) | ✅ |
| Firebase Firestore real-time sync | ✅ |
| Firebase Storage for images | ✅ |
| Empty state handling | ✅ |
| Stock badge (In Stock / Low / Out of Stock) | ✅ |
| Messages inbox | ✅ |
| Profile setup (name, village, seller toggle) | ✅ |
| Splash screen with animation | ✅ |
| Pull-to-refresh | ✅ |
| Share product intent | ✅ |
| Saffron + Indigo traditional market theme | ✅ |

---

## Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM + Repository pattern
- **UI**: XML layouts + ViewBinding + Material Components
- **Database**: Firebase Firestore (real-time)
- **Storage**: Firebase Storage
- **Image Loading**: Glide 4.16
- **Image Compression**: Compressor 3.0
- **Async**: Kotlin Coroutines + Flow + LiveData
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
