# ZAVIO / زافيو — Developer & Operations Guide

## 1. Architecture Overview
- **Platform:** Native Android (Kotlin, Jetpack Compose, Material 3, Navigation Compose with `@Serializable` type-safe routes).
- **Theme & Bilingual UI:** Full Arabic (RTL) and English (LTR) switching via `AppStrings.kt` and `ZavioTheme.colors` (calm light & dark iOS + TapTap inspired palette without heavy drop shadows on bottom navigation).
- **Backend & AI:**
  - **Firebase Auth + Credential Manager:** Exclusive Google Sign-In (`GetSignInWithGoogleOption`).
  - **Cloud Firestore (Named Database):** `ai-studio-android-zavio-d680c964-4a28-482e-bdfb-8eddca1ce4cf`.
  - **Firebase AI Logic (`Firebase.ai`):** Powers ZAVIO Assistant discovery chat, real-time Game Dossier generation, and automatic game icon matching for user-submitted account listings.
  - **Device Persistence (`LocalCatalogAndFavoritesStore`):** Saves AI-generated `GameDossier` records and Favorite/Wishlist IDs offline using `SharedPreferences` + `kotlinx.serialization`, syncing seamlessly with Firestore when authenticated.

---

## 2. Official Developer Recognition (`isDeveloper`)
Developer identity is enforced cleanly on both the client (`GamePulseRepository`, `GamePulseViewModel`) and server (`firestore.rules`):
1. **Verified Developer Emails:** Any authenticated account whose verified Google email matches `34353ygydk@gmail.com` or `abdullahmustafasaab@gmail.com` is recognized as the Official Developer.
2. **Original First-Claim Developer Account (`/app_config/developer`):**
   - `originalDeveloperUid` records the UID of the very first account that claimed `/app_config/developer`.
   - `authorizedUids` stores an append-only / synced allowlist of verified developer UIDs (`34353ygydk@gmail.com` / `abdullahmustafasaab@gmail.com` can add themselves without overwriting `originalDeveloperUid`).
   - Signing in with **either** the original developer account (`originalDeveloperUid`) **or** an authorized developer email preserves full Official Developer privileges across sessions.
   - Use **Settings -> Developer Portal / Recheck** if needed after switching Google accounts to refresh token claims (`FirebaseAuth.getInstance().currentUser?.reload()`).

---

## 3. Core Collections & Zero-Trust Firestore Rules (`firestore.rules`)
- `/app_config/developer`: Public read; claimable on create or self-authorized by verified developer emails while preserving `originalDeveloperUid`.
- `/users/{userId}` & `/users/{userId}/favorites/{gameId}`: Strictly owned by `request.auth.uid == userId`. Favorites use direct `.set()` / `.delete()` writes (`merge` safe) so toggles succeed immediately.
- `/admin_posts/{postId}` (+ `/comments/{commentId}`): Public read; post creation/deletion strictly restricted to `isDeveloper()`; authenticated users can like or post comments.
- `/account_listings/{listingId}` (+ `/private/contact`):
  - Public summary (`gameName`, `gameIconUrl`, `screenshotBase64`, `priceLabel`, `description`, `status`, `sellerUid`) is readable by signed-in users.
  - **Private Seller Contact (`/account_listings/{listingId}/private/contact`)** holds WhatsApp (`https://wa.me/...`) & Facebook links and is readable **exclusively** by the listing seller (`sellerUid`) and Official Developer (`isDeveloper()`).
- `/trade_chats/{chatId}` (+ `/messages/{messageId}` & `/held_pii/{heldId}`):
  - Accessible strictly to `buyerUid`, `sellerUid`, and Official Developer (`isDeveloper()`).
  - Contains `mediatorRequested`, `mediatorJoined`, `status` (`OPEN`, `MEDIATOR_REQUESTED`, `IN_ESCROW`, `COMPLETED`, `CANCELLED`).
  - Automated client moderation (`ChatModerationHelper`) blocks profanity before sending and diverts phone numbers, URLs, or social handles into `/held_pii` until the Official Developer clicks **"Approve & Reveal"** (`اعتماد وإظهار`).
- `/store_offers/{offerId}`, `/support_threads/{threadId}`, `/community_posts/{postId}`: Enforced with strict owner/developer access checks.

---

## 4. Community Marketplace & Mediator Escrow Workflow
1. **Section 1 — Admin Posts (`منشورات الإدارة`):** Official announcements and drops published exclusively by the Official Developer. Users can read, like, and comment.
2. **Section 2 — Player Accounts (`حسابات اللاعبين`):**
   - Players pick a screenshot via zero-permission Android Photo Picker (`ActivityResultContracts.PickVisualMedia`), type the **Game Name** (AI automatically resolves matching game icon from `GlobalGamesCatalog` or `Firebase.ai`), set price, description, and private seller WhatsApp/Facebook contact.
   - Buyers tap **"Chat & Buy"** (`مراسلة وشراء`) to open a private `TradeChatRoomScreen`.
   - Either party can tap **"Request Developer Mediator"** (`طلب المطور كوسيط`) to flag the thread for Developer escrow.
   - Official Developer sees private seller WhatsApp (`https://wa.me/...`), held PII messages, and escrow controls (`انضمام كوسيط`, `اعتماد وإظهار`, `إنهاء وإتمام البيع`, `إنهاء وإلغاء الصفقة`).

---

## 5. Verification Commands
- **Compile Check:** `./gradlew :app:compileDebugKotlin`
- **Firestore Security Rules Emulator Tests:** `FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js`
- **Deploy Firestore Rules:** Uses Firebase RPC `DeployRules` tool (configured for database `ai-studio-android-zavio-d680c964-4a28-482e-bdfb-8eddca1ce4cf`).
