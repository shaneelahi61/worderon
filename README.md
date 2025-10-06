# Word Counter Android Application

A fully functional, single-activity Android application built in Kotlin that provides comprehensive text analysis and card management features.

## Features

### 🏠 Dashboard Fragment (Card Management)
- **Grid Layout**: Responsive RecyclerView with 1-3 columns based on screen size
- **Search Functionality**: Real-time filtering of cards by title
- **Floating Action Button**: Create new cards with custom titles
- **Card Management**: Rename and delete cards with confirmation dialogs
- **Empty State**: Shows "No cards yet. Click + to add." when no cards exist

### ✏️ Editor Fragment (Text Analysis)
- **Auto-Save**: Continuously saves text as you type
- **Live Statistics**: Real-time display of letters, words, and sentences count
- **Search & Highlight**: Find and highlight text with yellow background
- **Undo/Redo**: Full undo/redo functionality with 500+ history states
- **Function Buttons**: Copy, Undo, Redo, and Advance buttons
- **Share & Export**: Share text via any app or export to PDF

### 📊 Advanced Statistics Fragment
- **Comprehensive Analytics**: Letters, words, sentences, paragraphs, and whitespace counts
- **Top 10 Frequent Words**: Ordered list with frequency counts
- **Frequency Checker**: Real-time word/letter/sentence frequency analysis
- **Modern Design**: Green background with white text for visual distinction

## Technical Implementation

### Architecture
- **Single Activity**: MainActivity manages all fragment navigation
- **MVVM Pattern**: ViewModel with LiveData for reactive UI updates
- **Room Database**: Local SQLite database for persistent data storage
- **Fragment-based**: Three interconnected fragments for different screens

### Data Management
- **Room Database**: Automatic data persistence without file permissions
- **Repository Pattern**: Clean separation of data access logic
- **LiveData**: Reactive UI updates when data changes
- **Auto-save**: Continuous saving without manual intervention

### Key Components

#### Data Layer
- `Card.kt`: Entity with id, title, content, and timestamp
- `CardDao.kt`: Data Access Object with CRUD operations
- `AppDatabase.kt`: Room database configuration
- `CardRepository.kt`: Repository for data operations

#### ViewModel
- `WordCounterViewModel.kt`: Manages app state and data operations
- Handles card creation, updates, deletion, and search
- Provides LiveData for reactive UI updates

#### Fragments
- `DashboardFragment.kt`: Card management and search
- `EditorFragment.kt`: Text editing with live stats and search
- `AdvanceStatsFragment.kt`: Advanced analytics and frequency analysis

#### Utilities
- `TextAnalyzer.kt`: Comprehensive text analysis functions
- `UndoRedoManager.kt`: Undo/redo functionality with history management
- `PDFExporter.kt`: PDF generation and export functionality

### UI/UX Features

#### Modern Design
- **Color Scheme**: Blue (#007bff) primary, Green (#28a745) success
- **Responsive Layout**: ConstraintLayout for all screen sizes
- **Card Design**: Material Design cards with shadows and rounded corners
- **Typography**: Clear hierarchy with appropriate font sizes and weights

#### Navigation
- **Back Button Handling**: Proper navigation flow between fragments
- **Toolbar Navigation**: Back buttons in Editor and Advance Stats screens
- **System Back Button**: Handles device back button correctly

#### User Experience
- **Real-time Updates**: Live statistics and search highlighting
- **Auto-save**: No manual save required
- **Confirmation Dialogs**: Safe deletion and renaming operations
- **Toast Messages**: User feedback for actions

## Dependencies

```kotlin
// Room database
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")

// ViewModel and LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
implementation("androidx.fragment:fragment-ktx:1.6.2")

// RecyclerView
implementation("androidx.recyclerview:recyclerview:1.3.2")

// PDF generation
implementation("com.itextpdf:itext7-core:7.2.5")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
```

## Installation & Setup

1. **Clone the repository**
2. **Open in Android Studio**
3. **Sync Gradle files**
4. **Build and run** on device or emulator

## Usage

### Creating Cards
1. Tap the "+" floating action button
2. Enter a title (default: "Untitled")
3. Tap "Create" to create and open the card

### Editing Text
1. Type or paste text in the main text area
2. View live statistics (letters, words, sentences)
3. Use search to find and highlight specific text
4. Use undo/redo for text editing history

### Advanced Analytics
1. Tap "Advance" button from the editor
2. View comprehensive statistics
3. Check top 10 frequent words
4. Use frequency checker for specific queries

### Sharing & Export
1. **Share**: Tap "Share" to send text via any installed app
2. **Export PDF**: Tap "Export PDF" to generate and view PDF

## File Structure

```
app/src/main/
├── java/com/royalchain/myapplication/
│   ├── data/
│   │   ├── Card.kt
│   │   ├── CardDao.kt
│   │   ├── AppDatabase.kt
│   │   └── CardRepository.kt
│   ├── fragments/
│   │   ├── DashboardFragment.kt
│   │   ├── EditorFragment.kt
│   │   └── AdvanceStatsFragment.kt
│   ├── adapters/
│   │   ├── CardAdapter.kt
│   │   └── WordFrequencyAdapter.kt
│   ├── viewmodel/
│   │   └── WordCounterViewModel.kt
│   ├── utils/
│   │   ├── TextAnalyzer.kt
│   │   ├── UndoRedoManager.kt
│   │   └── PDFExporter.kt
│   └── MainActivity.kt
└── res/
    ├── layout/
    │   ├── activity_main.xml
    │   ├── fragment_dashboard.xml
    │   ├── fragment_editor.xml
    │   ├── fragment_advance_stats.xml
    │   ├── item_card.xml
    │   └── item_word_frequency.xml
    ├── drawable/
    │   ├── button_background.xml
    │   ├── button_background_green.xml
    │   ├── search_background.xml
    │   ├── edit_text_background.xml
    │   └── stats_background.xml
    ├── menu/
    │   └── card_menu.xml
    └── values/
        ├── colors.xml
        └── strings.xml
```

## Key Features Summary

✅ **Single Activity Architecture**  
✅ **Three Interconnected Fragments**  
✅ **Room Database with Auto-save**  
✅ **Real-time Text Analytics**  
✅ **Search & Highlight Functionality**  
✅ **Undo/Redo with 500+ History States**  
✅ **PDF Export & Share Functionality**  
✅ **Responsive Grid Layout**  
✅ **Modern Material Design**  
✅ **Proper Back Button Navigation**  
✅ **No File Permissions Required**  

## Requirements

- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 36 (Android 14)
- **Language**: Kotlin
- **Architecture**: MVVM with Room Database
- **UI**: Traditional Android Views (no Jetpack Compose)

The application is fully functional and ready for use, providing a comprehensive text analysis and card management experience with modern Android development practices.
