# AGENTS.md – Demo Compose Architecture Guide

## Project Overview
**Demo Compose** is a modern Android application using **Jetpack Compose** with **Material3** theming. It serves dual purposes: a showcase of Compose fundamentals and a learning platform for algorithm problems (LeetCode-style).

- **Package**: `com.phat.democompose`
- **Minimum SDK**: 30 | **Target SDK**: 36
- **JVM Target**: 11
- **Kotlin Version**: 2.2.21 | **AGP**: 8.13.1

---

## Essential Architecture

### UI Layer – Jetpack Compose
- **Entry Point**: `MainActivity.kt` extends `ComponentActivity` and calls `setContent { DemoComposeTheme { ... } }`
- **Theme System**: `ui/theme/` (Material3) with color scheme based on device (Android 12+ uses dynamic colors)
  - Light/Dark color schemes defined in `Theme.kt`
  - Typography centralized in `Type.kt` (bodyLarge default, others commented)
  - Colors in `Color.kt` (Purple, PurpleGrey, Pink palette)
- **Layout Pattern**: Scaffold + innerPadding padding pattern (see `MainActivity.Greeting()`)
- **Preview Support**: `@Preview` annotation used for Compose previews (no args = showBackground=true)

### Data Models
- Located inline in activity or test files (not separate domain layer)
- Example: `data class User(id: String, name: String, tags: List<String>, metadata: Map<String, Any>)`
- Use `.copy()` for immutable updates and destructuring where needed

### Testing Architecture
Tests split into two categories:
1. **Unit Tests** (JUnit4): `/test/java/com/phat/democompose/`
   - `ExampleUnitTest.kt` – master test file imports and runs all problem tests
   - LeetCode solutions & tests co-located in same file (e.g., `TwoSum.kt`)
2. **Algorithm Problems** – Each LeetCode problem has:
   - Solution function (e.g., `fun twoSum(nums: IntArray, target: Int): IntArray`)
   - Inline `@Test fun testXxx()` method with assertions
   - 3+ test cases per problem

---

## Developer Workflows

### Building & Running
```bash
# Build debug APK (requires Android SDK)
./gradlew assembleDebug

# Run unit tests
./gradlew testDebug

# Connect device/emulator and install
./gradlew installDebug
```

### Creating LeetCode Lessons (Custom Skill)
Project includes `skill-leetcode` (`.skills/skill-leetcode/SKILL.md`) for generating problem skeletons:
1. Creates solution class template at `/test/java/com/phat/democompose/{ProblemName}.kt`
2. Adds test method stub to `ExampleUnitTest.kt`
3. Uses `TODO("Implement solution")` placeholder

Pattern:
```kotlin
class {ProblemName} {
    fun solution([Parameters]): [ReturnType] {
        TODO("Implement solution")
    }
    
    @Test
    fun test{ProblemName}() {
        val solver = {ProblemName}()
        // assertXxx(expected, solver.solution(input))
    }
}
```

### Compose Previews
- Use `@Preview` annotation on composables in Activity/test files
- No parameters needed; defaults to `showBackground = true`
- Theme wrapping required: `@Composable fun GreetingPreview() { DemoComposeTheme { Greeting(...) } }`

---

## Key Conventions & Patterns

### Gradle & Dependency Management
- **Version Catalog**: `/gradle/libs.versions.toml` – centralized dependency versions
- **Plugin Aliases**: Reference plugins via `libs.plugins.*` (see `build.gradle.kts`)
- **Compose BOM**: Material3 + Compose UI managed through single BOM dependency
- **Non-transitive R Class**: `android.nonTransitiveRClass=true` in `gradle.properties`

### Kotlin Style
- `official` Kotlin code style (see `gradle.properties`)
- Favor data classes with `.copy()` over builders
- Use scope functions (`apply`, `let`) minimally; prefer explicit names
- Inline composables in activities for simple UI (no separate screen/state classes yet)

### Namespace & Packaging
- Single app module (`:app`)
- Activities use `.MainActivity` notation in manifest (package-relative)
- All source code under `com.phat.democompose` namespace

### Compose-Specific
- `enableEdgeToEdge()` called in onCreate (edge-to-edge layout support)
- Material3 components only (no Material2)
- Dynamic color support conditional on `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S`
- Modifiers default to `Modifier` (not omitted)

---

## Integration Points & Dependencies

### Key AndroidX Libraries
- `androidx.activity:activity-compose:1.8.0` – Activity ↔ Compose bridge
- `androidx.compose.*` – Compose framework (2024.09.00 BOM)
- `androidx.lifecycle:lifecycle-runtime-ktx` – Lifecycle awareness
- `androidx.core:core-ktx` – Core Kotlin extensions

### Testing Dependencies
- **JUnit4**: `junit:junit:4.13.2` (unit tests)
- **Espresso**: `androidx.test.espresso:espresso-core:3.7.0` (instrumentation)
- **Compose Test**: `androidx.compose.ui:ui-test-junit4` (Compose previews in tests)

### Android Manifest Integration
- Single launcher activity: `MainActivity` (exported=true)
- Theme applied at app + activity level: `@style/Theme.DemoCompose`
- Backup rules declared (`@xml/backup_rules`, `@xml/data_extraction_rules`)

---

## Critical AI Agent Guidance

**When working on Compose UI:**
- Always wrap previews & runtime UI with `DemoComposeTheme { }`
- Check `Theme.kt` for current color/typography overrides before adding custom styles
- Use `Modifier` parameter pattern for layout flexibility (see `Greeting(modifier: Modifier = Modifier)`)

**When adding LeetCode problems:**
- Follow skeleton pattern: function in dedicated class, test method in same file or ExampleUnitTest
- Include 3+ test cases covering edge cases (empty arrays, duplicates, boundary values)
- Return types match LeetCode (IntArray, List<Int>, etc.); no custom wrappers

**When modifying build config:**
- Update `gradle/libs.versions.toml` for version changes, not build.gradle
- Keep `android.nonTransitiveRClass=true` and `android.useAndroidX=true`
- Test with `./gradlew clean` between major changes

**Testing approach:**
- Unit tests run on JVM (no Android emulator needed)
- Algorithm tests go in `/test/java/` with JUnit4 assertions
- Compose UI tests would use `@Composable` test functions (none currently present)


