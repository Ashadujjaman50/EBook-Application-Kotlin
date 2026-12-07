# AKHOR (অক্ষর) — Android Book Writing Studio & Library

**নিজের লেখা, নিজের পৃথিবী** — Offline-first Android personal e-book library, rich-text writing studio, and literary reader built with **Kotlin** and **Jetpack Compose (Material Design 3)**, synced live with **AKHOR Backend (PostgreSQL + S3)** and **AKHOR Web Studio**.

- **Backend API:** https://github.com/Ashadujjaman50/EBook-Application-BackEnd
- **Web Frontend:** https://github.com/Ashadujjaman50/EBook-Web-Fontend

---

## Key Features

### 1. Personal Digital Bookshelf & Home
- **Editorial Home Experience:** Sage & Cream / Deep Forest theme with **Continue Reading** progress card, quick creative actions, writing journey stats, recently updated carousel, and personal bookshelf.
- **Library Management:** Filter by status (`All`, `In Progress`, `Draft`, `Completed`, `Archived`, `Private`), toggle **Grid / List** layouts, and sort by recently updated, newest, title, or progress.
- **Custom Book Cover Designer:** Editorial templates (`Classic Spine`, `Editorial Frame`, `Duotone Arch`, `Minimal Type`, `Botanical Print`), curated palettes (`bgHex|titleHex`), 8 built-in literary Default Scenes, or custom cover photos via Android Photo Picker.

### 2. Multi-Mode Writing Studio & Rich Editor
- **Chapter-Based Books, Continuous Stories & Scene Notes:** Organize multi-chapter novels, short stories, poems, journals, or standalone scene notes (and combine notes into a new or existing book).
- **Rich Block Formatting:** Headings, paragraphs, blockquotes, lists, dividers, alignment, bold/italic/underline, ink colors, highlights, and inline images with captions, wrap modes, and resizing.
- **Auto-Save & Offline-First Sync:** Instant local Room persistence with automatic debounced cloud sync (`POST /api/sync/push`, `GET /api/sync/pull`, SSE realtime updates) and media upload (`/api/media/upload`).

### 3. Immersive Literary Reading Mode
- **Full Bengali & English Typography:** Bundled `.ttf` font families (`Noto Serif Bengali`, `Noto Sans Bengali`, `Hind Siliguri`, `Lora`, `Plus Jakarta Sans`, `Playfair Display`).
- **Reading Themes & Controls:** `Paper Light`, `Warm Sepia`, and `Night Ink` themes, live font size/spacing/width controls, chapter drawer, reading progress tracking, and private bookmarks.

### 4. Account, QR Web Linking, Private Lock & Device Management
- **Firebase Google Sign-In:** Seamless multi-device cloud backup and sync.
- **Link Web (QR Scanner):** Scan the QR code on **AKHOR Web Studio** (`Settings → Link Web`) to approve instant web sessions without re-entering credentials.
- **Private Book Lock:** PBKDF2 (`pbkdf2_sha256:120000`) PIN protection for private books synced across Android and Web.
- **Device Management:** View all signed-in Web & Android devices, remotely sign out Web sessions, or revoke other Android devices (with Lock PIN verification when enabled).

### 5. Search, Backup & Export
- **Full-Text Library Search:** Search across book titles, chapters, story blocks, scene notes, and bookmarks.
- **Export & Backup:** Export books to **PDF**, **HTML**, or **TXT**, and export/import complete library backups as **JSON** via Android Storage Access Framework (SAF).

---

## Architecture & Tech Stack

- **Language & UI:** Kotlin + Jetpack Compose + Material Design 3 + Navigation Compose
- **Local Persistence:** Room Database (`books`, `chapters`, `writing_entries`, `image_assets`, `bookmarks`), Preferences DataStore, internal media storage (`LocalMediaManager`)
- **Networking & Sync:** OkHttp / REST sync client + SSE realtime listener + Coil image loading
- **Auth & QR:** Firebase Auth (Google Sign-In) + CameraX / ML Kit QR Scanner
- **Serialization:** `kotlinx.serialization`

---

## Setup, Build & Test

1. **Configure `.env` (in `EBook Android/.env`, never commit):**
   ```env
   AKHOR_API_BASE_URL=https://fs1mdevn97ytaxa1kcqm7zdd.sin.prisma.build/
   ```

2. **Build & Run Tests:**
   ```bash
   ./gradlew :app:assembleDebug       # Build Debug APK
   ./gradlew :app:testDebugUnitTest   # Run unit & Robolectric tests (59/59 passing)
   ```

- **Min SDK:** 24 (Android 7.0) | **Target / Compile SDK:** 36
