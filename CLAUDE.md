# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

KTAK is a Kotlin library for developing ATAK (Android Tactical Assault Kit) plugins with modern Android development patterns, especially Jetpack Compose. It provides utilities, UI components, and frameworks that abstract ATAK's plugin system into familiar patterns.

## Build Commands

In descending priority order, where each can be run on root (as below) or on each module:

```bash
./gradlew compileAll # Compile kotlin sources
./gradlew assemble # Assemble without tests
./gradlew build # Build all modules - don't do this without asking
```

## Check Commands

Each can be run on root (as below) or on each module:

```bash
./gradlew detektCheck # Run detekt (static analysis)
./scripts/ktlintCheck.sh # Run ktlint (code formatting check)
./scripts/ktlintFormat.sh # Format code with ktlint
./gradlew clean # Clean build outputs
./gradlew publish # Publish to Maven Central (requires credentials)
```

## Code Architecture

### Module Structure

The project is a multi-module Gradle build with 11 modules organized by concern:

**Core ATAK Integration:**

- `ktak-core`: Foundation utilities (AppContext, PluginContext wrappers, toast utilities)
- `ktak-plugin`: Base plugin classes (TakPlugin, native library loader, dropdown extensions)
- `ktak-ui`: Legacy UI utilities for pre-Compose plugins (TakViewModel, alert dialogs)
- `ktak-res`: Android resources (strings, dimensions, colors)

**Compose Framework (5 modules):**

- `ktak-compose-core`: Core Compose integration (TakComposeContext, TakComposeFragment, TakComposeDropDownReceiver, TakTheme, CompositionLocals)
- `ktak-compose-navigation`: Stack-based navigation (TakNavigationDropDownReceiver, TakScreen, TakScreenNavigator)
- `ktak-compose-components`: UI component library (buttons, sliders, dialogs, text inputs, toggles, toolbars)
- `ktak-compose-icons`: Icon assets for components (ImageVector)
- `ktak-compose-preview`: Preview utilities for Compose development

**Other:**

- `ktak-di`: Framework-agnostic DI utilities (TakGraph, TakViewModelFactory using javax.inject.Provider)
- `ktak-poolingcontainer`: AndroidX PoolingContainer workaround for ATAK runtime compatibility

### Key Architectural Patterns

#### 1. Context Management

ATAK requires dual-context handling for resource loading:

```kotlin
AppContext      // Wraps ATAK app context (non-resource operations)
PluginContext   // Wraps plugin context (resource loading)
TakContexts     // Container holding both contexts
```

The Compose framework extends this with `TakComposeContext` which ensures font resolution and other Compose-specific needs work correctly.

#### 2. DropDown UI Pattern

ATAK uses `DropDownReceiver` for modal UI panels. KTAK wraps this:

```
TakComposeDropDownReceiver
├── Manages ViewModelStore lifecycle
├── Uses TakComposeFragment to render Compose content
└── Provides showDropDown() with dimension presets (HalfScreen, FullScreen)

TakNavigationDropDownReceiver (extends above)
├── Implements stack-based navigation with ArrayDeque<TakScreen>
├── TakScreenNavigator interface (navigateForward/Replace/Back)
└── Handles back button to pop stack or close dropdown
```

#### 3. CompositionLocal Injection

ATAK-specific dependencies are injected into Compose tree via CompositionLocals:

- `LocalMapView`: Direct access to ATAK's MapView
- `LocalTakContexts`: AppContext + PluginContext pair
- `LocalTakComposeContext`: Compose-specific context wrapper
- `LocalViewModelFactory`: Custom ViewModel factory

Access in Compose:

```kotlin
val mapView = LocalMapView.current
val contexts = LocalTakContexts.current
val vm = takViewModel<MyViewModel>()
```

#### 4. Material 3 Theming

Uses Material3 with ATAK-specific color palette:

- Custom `TakColorScheme` (Sand, Cyber, Ink, Charcoal, Ash, Stone, Cloud)
- `TakTheme` composable wraps MaterialTheme
- Components follow Material 3 design patterns

#### 5. Dependency Injection

Provider-based pattern using javax.inject:

```kotlin
interface TakGraph {
  val vmFactory: ViewModelProvider.Factory
}

// ViewModels created via takViewModel() composable
// Factory looks up Provider<ViewModel> from map
```

### Build Configuration

Uses Gradle build-logic conventions (composite build):

- Convention plugins in `build-logic/` directory
- Shared configuration via `libs.versions.toml` catalog
- Each module applies conventions (e.g., `id("ktak.module.android")`)

Key build settings:

- Min SDK: 23
- Compile SDK: 36
- Java Version: 17
- Kotlin: 2.2.0
- Configuration cache enabled
- Parallel execution enabled

### Publishing

Published to Maven Central as `dev.jonpoulton.ktak:<module>:<version>`. Version managed in `gradle.properties` (VERSION_NAME). Release workflow verifies git tag matches gradle version before publishing.

### Code Style

- ktlint for formatting (version 1.8.0)
- detekt for static analysis
- EditorConfig enforces:
  - 2-space indentation
  - 120 char line length
  - No star imports (threshold 9999)
  - Composable functions exempt from naming rules

### Module Dependencies Flow

```
ktak-compose-components
└── ktak-compose-core, ktak-compose-icons

ktak-compose-navigation
└── ktak-compose-core

ktak-compose-core
└── ktak-core, ktak-plugin, ktak-res

ktak-plugin
└── ktak-core

ktak-ui
└── ktak-core
```

Compose modules build on core ATAK integration. DI and poolingcontainer are standalone.

## ATAK Integration Notes

**What is ATAK?**
Android Tactical Assault Kit - a military/government mapping platform with plugin architecture.

**Key Integration Points:**

1. Plugins extend `IPlugin` (use `TakPlugin` base class)
1. Access ATAK services via `IServiceController` and `PluginContextProvider`
1. Modal UI uses `DropDownReceiver` broadcast pattern
1. Resources must be loaded from plugin context, not app context
1. Native libraries require validated absolute paths (see `TakNativeLoader`)

**Common ATAK Classes Used:**

- `DropDownReceiver`: Base for modal UI panels
- `MapView`: The map rendering view
- `PluginContextProvider`: Provides plugin-specific Android context

## Development Workflow

1. Changes to public API require running `./gradlew apiDump` to update baseline
1. Changes to dependencies require running `./gradlew dependencyGuardBaseline` to update baseline
1. ktlint must pass before committing (CI enforces)
1. detekt runs as part of `check` task
1. Version bumps require updating `VERSION_NAME` in `gradle.properties`
1. Git tags must match gradle version for releases
1. Compose previews can be developed using `ktak-compose-preview` module
