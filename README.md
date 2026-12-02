# Folio — Personal E-book Library & Writing Studio

**Folio** is a private, mobile-first Android personal e-book library and creative writing studio built with **Kotlin** and **Jetpack Compose (Material Design 3)**. It combines an inviting personal digital bookshelf, a structured rich-text writing editor, and a distraction-free literary reading experience designed for novels, short stories, poems, journals, and creative notebooks.

All content is stored privately on-device with no public feeds, social publishing, or external sharing requirements.

---

## Key Features

### 1. Personal Digital Bookshelf & Home
- **Editorial Home Experience**: Curved Indigo-to-Purple welcome header, overlapping **Continue Reading** card with progress indicator, quick creative actions, writing journey stats, recently updated carousel, and a 2-column personal bookshelf.
- **Library Management**: Filter books by status (`All`, `Reading`, `Drafts`, `Completed`, `Archived`), toggle between **Grid** and **List** layouts, and sort by recently updated, newest, title, or reading progress.
- **Custom Book Cover Designer**: Generate literary covers using built-in editorial templates (`Classic Spine`, `Editorial Frame`, `Duotone Arch`, `Minimal Type`, `Botanical Print`), curated bookstore color palettes, or upload a custom cover photo via the zero-permission Android Photo Picker.

### 2. Multi-Mode Writing Studio
Folio supports three flexible creative workflows:
- **Chapter-Based Books** *(Novels & Multi-Chapter Stories)*: Organize manuscripts into reorderable chapters with word counts, chapter renaming, and status tracking.
- **Continuous Stories & Journals** *(Short Stories, Poems, Essays, Personal Journals)*: Write seamlessly in single-flow documents.
- **Standalone Notes & Snippets**: Capture loose story ideas, scenes, or drafts and combine selected entries into a new book whenever you're ready.

### 3. Distraction-Free Rich Writing Editor
- **Block-Based Rich Formatting**: Supports headings, paragraphs, blockquotes, bulleted and numbered lists, dividers, text alignment, bold/italic/underline, ink colors, and soft pastel highlights.
- **Inline Image Insertion**: Embed photos directly inside chapters or notes using the Android Photo Picker, with caption support, resizing/layout controls, and local persistent storage.
- **Auto-Save & History**: Automatic debounced saving with live save status indicator, undo/redo history, and live word & character counts.
- **Calm Writing Canvas**: Warm paper-inspired writing surface designed for long creative sessions.

### 4. Immersive Literary Reading Mode
- **Book-Page Typography**: Clean serif and sans-serif layouts with full **English and Bengali script support** (`Playfair Display`, `Lora`, `Plus Jakarta Sans`, `Noto Serif Bengali`, `Noto Sans Bengali`, `Hind Siliguri`).
- **Reading Themes**: Switch effortlessly between **Paper Light** (warm cream), **Warm Sepia**, and **Night Ink** (deep charcoal).
- **Live Customization**: Adjust font family, font size (interactive slider + quick `A−`/`Reset`/`A+` buttons), line spacing, and reading column width in real time.
- **Tap-to-Toggle Chrome & Progress Tracking**: Tap the reading canvas to show or hide top/bottom controls while keeping a subtle reading progress indicator, chapter table of contents drawer, and instant progress persistence.
- **Private Bookmarks & Reading Notes**: Save favorite passages with percentage position and private reflections, accessible from both the reader and the dedicated Bookmarks screen.

### 5. Search, Backup & Export
- **Private Library Search**: Search across book titles, chapters, story text, standalone entries, and bookmark notes with highlighted result snippets, dismissible recent search chips, and quick book/genre discovery.
- **Local Backup & Export**:
  - Export and import complete library backups as **JSON** via Android Storage Access Framework (SAF).
  - Export individual books to **PDF**, **HTML**, or **TXT**.
  - View local database and stored media usage, restore sample literary books, or start with an empty shelf.

---

## Visual Design & Adaptive UI

- **Palette**: Deep Indigo (`#3448A5`), Royal Purple (`#7552C8`), Soft Lavender (`#EDE7FF`), Warm Coral (`#FF7B72`), Peach (`#FFF0E8`), Golden Amber (`#F4B942`), Soft Mint (`#DDF5E8`), Sky Blue (`#DDEEFF`), and Cream (`#FFF9F0`), paired with a comfortable atmospheric Dark Mode.
- **Adaptive Navigation**: Floating rounded bottom navigation dock on smartphones, automatically adapting to a `NavigationRail` on tablets and wide screens (`>= 600dp`).
- **Edge-to-Edge & Accessibility**: Proper `enableEdgeToEdge()` window inset handling, minimum `48dp` interactive touch targets, meaningful content descriptions, and `testTag` hooks on primary UI controls.

---

## Architecture & Tech Stack

Folio follows a clean, modular **MVVM** architecture with separated domain models, local persistence, services, and Jetpack Compose UI:

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3 + Navigation Compose
- **Persistence**:
  - **Room Database** (`books`, `chapters`, `writing_entries`, `bookmarks`)
  - **Preferences DataStore** (theme mode, author display name, library layout/sort, reading preferences)
  - **Internal App Media Storage** (`LocalMediaManager`) for cover photos and inline chapter images
- **Image Loading**: Coil (`coil-compose`)
- **Serialization**: `kotlinx.serialization` (rich-text block storage and JSON library backup/restore)
- **Bundled Typography**: Local `.ttf` font families in `app/src/main/res/font/` for reliable offline English and Bengali rendering

### Project Structure

```text
app/src/main/java/com/ashadujjaman/akhor/
├── MainActivity.kt                  # App entry point, adaptive navigation & SAF export/import launchers
├── data/
│   ├── FolioContainer.kt            # Lightweight manual dependency container
│   ├── local/                       # Room database, DAOs, entities, DataStore prefs, LocalMediaManager
│   ├── repository/                  # Book, chapter, entry, bookmark & search repository layer
│   ├── sample/                      # Built-in English & Bengali sample literary books
│   └── service/                     # PDF, HTML, TXT & JSON backup export/import service
├── domain/
│   └── model/                       # Pure domain models (Book, Chapter, EditorBlock, Preferences, Stats)
└── ui/
    ├── components/                  # BookCoverView, CoverDesignerSheet, formatting helpers
    ├── screens/                     # Home, Library, BookDetails, CreateEditBook, StudioHub,
    │                                # WritingEditor, ReadingMode, Search, Bookmarks, Settings
    ├── theme/                       # Color.kt, Theme.kt, Type.kt (Material 3 + extended literary tokens)
    └── viewmodel/                   # FolioViewModel & EditorViewModel
```

---

## Building & Running

This is a standard Gradle (Kotlin DSL) Android project:

- **Compile Debug APK**: `gradle :app:assembleDebug`
- **Run Unit / Robolectric Tests**: `gradle :app:testDebugUnitTest`
- **Min SDK**: 24 (Android 7.0) | **Target / Compile SDK**: 36

---

## Privacy

All manuscripts, notes, bookmarks, cover artwork, and inline images stay strictly on the user's device. The app uses the zero-permission Android Photo Picker for image selection and the system Storage Access Framework for user-initiated backups and exports.
