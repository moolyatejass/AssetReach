---
name: cineguide-project
description: "CineGuide project conventions, architecture rules, Gemini AI integration patterns, and CameraX best practices specific to this filmmaking assistant app."
risk: safe
source: project
---

# CineGuide Project Conventions

Project-specific skill encoding all architectural decisions, coding patterns, and conventions for the CineGuide AI filmmaking assistant.

## When to Use This Skill

- Use when working on any CineGuide module
- Use when adding new features or screens
- Use when integrating with Gemini AI
- Use when modifying the camera or overlay system

## Architecture Rules

### Module Dependencies
```
:app → :feature-camera, :feature-projects, :feature-assistant
:feature-* → :core-data, :core-ai
:core-ai → :core-data
:core-data → (no project dependencies)
```

### Strict Rules
1. **No cross-feature dependencies** — features cannot import from each other
2. **No UI in core modules** — core-data and core-ai must be pure Kotlin/Android (no Compose)
3. **All DB access via repositories** — never use DAOs directly from ViewModels
4. **All AI calls via `:core-ai`** — never call Gemini API directly from feature modules
5. **State as StateFlow** — use MutableStateFlow in ViewModels, expose as StateFlow

### Package Structure
```
com.cineguide.data.*       → :core-data module
com.cineguide.ai.*         → :core-ai module  
com.cineguide.camera.*     → :feature-camera module
com.cineguide.projects.*   → :feature-projects module
com.cineguide.assistant.*  → :feature-assistant module
com.cineguide.*            → :app module
```

## Coding Conventions

### Naming
- Screens: `{Feature}Screen.kt` (e.g., `ProjectListScreen.kt`)
- ViewModels: `{Feature}ViewModel.kt` (e.g., `ProjectViewModel.kt`)
- UI State: `{Feature}UiState` data class
- Entities: singular nouns (e.g., `Project`, `Shot`, `AiMessage`)
- DAOs: `{Entity}Dao` (e.g., `ProjectDao`)
- Repositories: `{Domain}Repository` (e.g., `ProjectRepository`)

### State Pattern
```kotlin
// Every screen follows this pattern:
data class FeatureUiState(
    val isLoading: Boolean = false,
    val data: DataType? = null,
    val error: String? = null
)

class FeatureViewModel @Inject constructor(
    private val repository: Repository
) : ViewModel() {
    private val _uiState = MutableStateFlow(FeatureUiState())
    val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()
}
```

### Composable Pattern
```kotlin
// Stateful wrapper (connects to ViewModel)
@Composable
fun FeatureScreen(viewModel: FeatureViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FeatureContent(uiState = uiState, onAction = viewModel::handleAction)
}

// Stateless content (pure UI, previewable)
@Composable
fun FeatureContent(uiState: FeatureUiState, onAction: (Action) -> Unit) {
    // UI implementation
}
```

## Gemini AI Integration

### API Key
```
AIzaSyBDpGlWFNi1WKJJUwE6PBBXbUq1Te6aSug
```

### Rate Limiting
- Max 10 requests/minute (free tier Gemini 2.0 Flash)
- Use exponential backoff on 429 errors
- Queue requests when limit is reached

### Context Building
Every AI request includes:
1. System prompt (role: cinematography AI assistant)
2. Device profile (camera specs, resolution, storage)
3. Project context (title, platform, story, shot list)
4. Last 20 chat messages (for conversation continuity)
5. Platform-specific guidelines (YouTube vs Instagram vs TikTok)

### Prompt Output Format
Always request JSON output for structured data:
```
Return your response as JSON with this structure:
{
  "shots": [
    {
      "orderIndex": 1,
      "description": "...",
      "shotType": "WIDE|MEDIUM|CLOSE_UP|EXTREME_CU|INSERT",
      "compositionRule": "RULE_OF_THIRDS|GOLDEN_RATIO|SYMMETRY|...",
      "cameraAngle": "EYE_LEVEL|LOW|HIGH|BIRDS_EYE|DUTCH",
      "notes": "..."
    }
  ]
}
```

## Camera & Overlay System

### CameraX Setup
- Use `Preview` + `VideoCapture` use cases bound together
- Always check `CameraInfo.hasTransform` before applying
- Use `CameraSelector.DEFAULT_BACK_CAMERA` as default
- Save recordings to `context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)`

### Overlay Types (Canvas-based)
1. Rule of Thirds — 3x3 grid
2. Golden Ratio — phi-based grid (1:1.618)
3. Golden Spiral — Fibonacci spiral overlay
4. Symmetry — vertical + horizontal center lines
5. Diagonal — corner-to-corner X lines
6. Center — crosshair at center point

### Recording
- FileOutputOptions for saving to external storage
- Link video path back to Shot entity when recording completes
- Show recording timer during active recording

## Theme
- **Primary:** Dark background (#0D0D0D)
- **Surface:** Slightly lighter (#1A1A1A)
- **Accent:** Amber/Gold (#FFB800) — inspired by Blackmagic
- **Text:** White (#FFFFFF) with 87% opacity for body text  
- **Icons:** White with 60% opacity
- **Typography:** Sans-serif (Roboto or Inter)
