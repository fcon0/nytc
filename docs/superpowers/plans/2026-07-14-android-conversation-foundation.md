# Android Conversation Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build an installable Android walking skeleton that conducts a deterministic guided evening conversation, produces an editable in-memory diary entry, and exposes the five approved application destinations.

**Architecture:** A single Android application module is organized by feature, with pure Kotlin domain contracts at its center. A `SessionOrchestrator` owns the conversation state machine and calls a replaceable `ConversationProvider`; the first provider is deterministic and local, while repositories are deliberately in-memory so this increment cannot persist sensitive plaintext before encrypted storage exists.

**Tech Stack:** Android Gradle Plugin 9.1.1, Gradle 9.3.1, JDK 17, built-in Kotlin, Kotlin Compose compiler plugin 2.3.21, Jetpack Compose BOM 2026.06.00, Material 3, Lifecycle 2.11.0, coroutines 1.10.2, JUnit 4.13.2, AndroidX Test 1.7.0.

## Global Constraints

- Application ID and namespace are `com.nytc.app`.
- Use `minSdk = 23`, `compileSdk = 36`, and `targetSdk = 36`; API 23 is the current AndroidX default floor and API 36 is installed in the development environment.
- Build with JDK 17, AGP 9.1.1, and Gradle 9.3.1.
- Use AGP built-in Kotlin; do not apply `org.jetbrains.kotlin.android`.
- Support Italian and English from the first screen; every user-visible string lives in Android resources.
- Ask one conversational question at a time and never present the flow as a questionnaire.
- The diary output is a natural, editable narrative and remains separate from the transcript.
- Do not add network access, Firebase, Gemini, audio recording, calendar, location, Timeline import, notifications, analytics, account, backup, Room, SQLCipher, or Android Keystore in this plan.
- Do not persist conversation, diary, memory, or context data to disk in this plan; process death may clear the demo content until the encrypted-persistence plan lands.
- Do not reproduce Warhol or Lou Reed artwork, photography, lyrics, or likenesses; this plan uses typography and color tokens only.

---

## Delivery Sequence

This is plan 1 of 4. It must be merged before these separately reviewed plans are written and executed:

1. **Local data and context:** SQLCipher/Keystore persistence, calendar, Timeline JSON, memory, follow-ups, and evening notifications.
2. **Gemini and voice:** Firebase authentication/App Check, Gemini provider, structured output, recording/transcription, local text-to-speech, safety content, and bilingual AI evaluations.
3. **Drive backup and release hardening:** Google sign-in, passphrase encryption, Drive synchronization, restore, privacy telemetry, and final end-to-end verification.

## File Map

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`: reproducible build configuration.
- `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`: application module and entry point.
- `app/src/main/java/com/nytc/app/MainActivity.kt`: Android activity only.
- `app/src/main/java/com/nytc/app/domain/session/SessionModels.kt`: immutable session and diary value types.
- `app/src/main/java/com/nytc/app/domain/session/ConversationProvider.kt`: provider boundary used later by Gemini.
- `app/src/main/java/com/nytc/app/domain/session/SessionOrchestrator.kt`: guided state machine with no Android dependencies.
- `app/src/main/java/com/nytc/app/data/InMemoryJournalRepository.kt`: non-persistent demo repository.
- `app/src/main/java/com/nytc/app/data/LocalGuidedProvider.kt`: deterministic Italian/English provider.
- `app/src/main/java/com/nytc/app/ui/NytcViewModel.kt`: UI state and application actions.
- `app/src/main/java/com/nytc/app/ui/NytcApp.kt`: top-level Compose navigation shell.
- `app/src/main/java/com/nytc/app/ui/theme/NytcTheme.kt`: original NYTC color and typography tokens.
- `app/src/main/java/com/nytc/app/feature/*/*Screen.kt`: focused screens for Today, Conversation, Diary, Archive, and Settings.
- `app/src/main/res/values/strings.xml`, `app/src/main/res/values-it/strings.xml`: English and Italian UI copy.
- `app/src/test/...`: pure JVM tests for the domain, repository, provider, and view model.
- `app/src/androidTest/...`: Compose navigation and journey tests.

### Task 1: Reproducible Android Project Skeleton

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`
- Create: `gradle.properties`
- Create: `gradle/libs.versions.toml`
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `gradle/wrapper/gradle-wrapper.jar`
- Create: `gradlew`
- Create: `gradlew.bat`
- Create: `app/build.gradle.kts`
- Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/nytc/app/MainActivity.kt`
- Create: `app/src/main/java/com/nytc/app/ui/NytcApp.kt`
- Create: `app/src/main/java/com/nytc/app/ui/theme/NytcTheme.kt`
- Create: `app/src/main/res/values/strings.xml`
- Create: `app/src/main/res/values-it/strings.xml`
- Create: `app/src/main/res/values/themes.xml`
- Test: `app/src/androidTest/java/com/nytc/app/AppLaunchTest.kt`

**Interfaces:**
- Consumes: Android SDK 36 at `$ANDROID_HOME` and JDK 17.
- Produces: `NytcApp()` as the root composable and a working `./gradlew` wrapper.

- [ ] **Step 1: Bootstrap the Gradle wrapper**

Run:

```bash
curl -L https://services.gradle.org/distributions/gradle-9.3.1-bin.zip -o /tmp/gradle-9.3.1-bin.zip
unzip -q /tmp/gradle-9.3.1-bin.zip -d /tmp/nytc-gradle
/tmp/nytc-gradle/gradle-9.3.1/bin/gradle wrapper --gradle-version 9.3.1
```

Expected: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, and `gradle/wrapper/gradle-wrapper.properties` exist; the wrapper properties contain `distributionUrl=https\://services.gradle.org/distributions/gradle-9.3.1-bin.zip`.

- [ ] **Step 2: Create exact build configuration**

Create `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "NYTC"
include(":app")
```

Create `build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
}
```

Create `gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.configuration-cache=true
android.useAndroidX=true
android.nonTransitiveRClass=true
```

Create `gradle/libs.versions.toml`:

```toml
[versions]
agp = "9.1.1"
kotlin = "2.3.21"
compose-bom = "2026.06.00"
activity = "1.13.0"
lifecycle = "2.11.0"
coroutines = "1.10.2"
junit = "4.13.2"
androidx-test-ext = "1.3.0"
espresso = "3.7.0"

[libraries]
compose-bom = { module = "androidx.compose:compose-bom", version.ref = "compose-bom" }
compose-ui = { module = "androidx.compose.ui:ui" }
compose-ui-tooling = { module = "androidx.compose.ui:ui-tooling" }
compose-ui-tooling-preview = { module = "androidx.compose.ui:ui-tooling-preview" }
compose-ui-test = { module = "androidx.compose.ui:ui-test-junit4" }
compose-ui-test-manifest = { module = "androidx.compose.ui:ui-test-manifest" }
compose-material3 = { module = "androidx.compose.material3:material3" }
compose-material-icons = { module = "androidx.compose.material:material-icons-extended" }
activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activity" }
lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
lifecycle-runtime-compose = { module = "androidx.lifecycle:lifecycle-runtime-compose", version.ref = "lifecycle" }
coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }
coroutines-test = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-test", version.ref = "coroutines" }
junit = { module = "junit:junit", version.ref = "junit" }
androidx-test-ext-junit = { module = "androidx.test.ext:junit", version.ref = "androidx-test-ext" }
espresso-core = { module = "androidx.test.espresso:espresso-core", version.ref = "espresso" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
compose-compiler = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
```

Create `app/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.nytc.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.nytc.app"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.espresso.core)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
}
```

- [ ] **Step 3: Write the launch test before the application UI**

Create `app/src/androidTest/java/com/nytc/app/AppLaunchTest.kt`:

```kotlin
package com.nytc.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class AppLaunchTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchesOnToday() {
        compose.onNodeWithText("Today").assertIsDisplayed()
        compose.onNodeWithText("Start conversation").assertIsDisplayed()
    }
}
```

- [ ] **Step 4: Run the test compilation and observe the failure**

Run: `./gradlew :app:compileDebugAndroidTestKotlin`

Expected: FAIL because `MainActivity` is not defined.

- [ ] **Step 5: Add the minimal activity, theme, resources, and root UI**

Create `app/src/main/AndroidManifest.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:allowBackup="false"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.NYTC">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

Create `app/src/main/java/com/nytc/app/MainActivity.kt`:

```kotlin
package com.nytc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.nytc.app.ui.NytcApp
import com.nytc.app.ui.theme.NytcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NytcTheme { NytcApp() } }
    }
}
```

Create `app/src/main/java/com/nytc/app/ui/NytcApp.kt`:

```kotlin
package com.nytc.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nytc.app.R

@Composable
fun NytcApp() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.today_title))
        Button(onClick = {}) { Text(stringResource(R.string.start_conversation)) }
    }
}
```

Create `app/src/main/java/com/nytc/app/ui/theme/NytcTheme.kt`:

```kotlin
package com.nytc.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFB42318),
    secondary = Color(0xFF006D77),
    tertiary = Color(0xFFF2C14E),
    background = Color(0xFFFAFAF8),
    surface = Color(0xFFFFFFFF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4A9),
    secondary = Color(0xFF83D3DB),
    tertiary = Color(0xFFFFDF8A),
    background = Color(0xFF141413),
    surface = Color(0xFF1E1E1C),
)

@Composable
fun NytcTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
```

Create `app/src/main/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">NYTC</string>
    <string name="today_title">Today</string>
    <string name="start_conversation">Start conversation</string>
</resources>
```

Create `app/src/main/res/values-it/strings.xml`:

```xml
<resources>
    <string name="app_name">NYTC</string>
    <string name="today_title">Oggi</string>
    <string name="start_conversation">Inizia la conversazione</string>
</resources>
```

Create `app/src/main/res/values/themes.xml`:

```xml
<resources>
    <style name="Theme.NYTC" parent="android:style/Theme.Material.Light.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowLightStatusBar">true</item>
    </style>
</resources>
```

- [ ] **Step 6: Verify build and tests compile**

Run: `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest`

Expected: BUILD SUCCESSFUL and APKs under `app/build/outputs/apk/`.

- [ ] **Step 7: Run the launch test on a connected emulator or device**

Run: `./gradlew :app:connectedDebugAndroidTest`

Expected: PASS for `AppLaunchTest.launchesOnToday` in an English device locale.

- [ ] **Step 8: Commit**

```bash
git add settings.gradle.kts build.gradle.kts gradle.properties gradle gradlew gradlew.bat app
git commit -m "build: scaffold NYTC Android app"
```

### Task 2: Pure Conversation Domain And State Machine

**Files:**
- Create: `app/src/main/java/com/nytc/app/domain/session/SessionModels.kt`
- Create: `app/src/main/java/com/nytc/app/domain/session/ConversationProvider.kt`
- Create: `app/src/main/java/com/nytc/app/domain/session/SessionOrchestrator.kt`
- Test: `app/src/test/java/com/nytc/app/domain/session/SessionOrchestratorTest.kt`

**Interfaces:**
- Consumes: Kotlin coroutines only.
- Produces: `ConversationProvider.respond(ProviderRequest): ProviderTurn`, `SessionOrchestrator.start(localeTag)`, `SessionOrchestrator.send(text)`, `SessionOrchestrator.finish()`.

- [ ] **Step 1: Write failing state-machine tests**

Create `app/src/test/java/com/nytc/app/domain/session/SessionOrchestratorTest.kt`:

```kotlin
package com.nytc.app.domain.session

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionOrchestratorTest {
    private val provider = object : ConversationProvider {
        override suspend fun respond(request: ProviderRequest) = ProviderTurn(
            reply = "What mattered most?",
            nextPhase = SessionPhase.DEEPEN,
            journalMaterial = "A demanding afternoon.",
        )
    }

    @Test
    fun `start creates one assistant message in reconstruct phase`() = runTest {
        val snapshot = SessionOrchestrator(provider, now = { 10L }).start("en")
        assertEquals(SessionPhase.RECONSTRUCT, snapshot.phase)
        assertEquals(MessageAuthor.ASSISTANT, snapshot.messages.single().author)
    }

    @Test
    fun `send appends user and provider messages and advances phase`() = runTest {
        val orchestrator = SessionOrchestrator(provider, now = { 10L })
        orchestrator.start("en")
        val snapshot = orchestrator.send("Work was intense")
        assertEquals(SessionPhase.DEEPEN, snapshot.phase)
        assertEquals(3, snapshot.messages.size)
        assertEquals("A demanding afternoon.", snapshot.journalMaterial.single())
    }

    @Test
    fun `blank messages are rejected without calling provider`() = runTest {
        val orchestrator = SessionOrchestrator(provider)
        orchestrator.start("en")
        var rejected = false
        try {
            orchestrator.send("   ")
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue(rejected)
    }

    @Test
    fun `finish creates a separate editable diary draft`() = runTest {
        val orchestrator = SessionOrchestrator(provider)
        orchestrator.start("en")
        orchestrator.send("Work was intense")
        val snapshot = orchestrator.finish()
        assertEquals(SessionPhase.COMPLETE, snapshot.phase)
        assertEquals("A demanding afternoon.", snapshot.draft?.body)
    }
}
```

- [ ] **Step 2: Run the tests and verify RED**

Run: `./gradlew :app:testDebugUnitTest --tests '*SessionOrchestratorTest'`

Expected: FAIL with unresolved references to `SessionOrchestrator`, `ConversationProvider`, and the session models.

- [ ] **Step 3: Implement immutable models and provider contract**

Create `app/src/main/java/com/nytc/app/domain/session/SessionModels.kt`:

```kotlin
package com.nytc.app.domain.session

enum class SessionPhase { RECONSTRUCT, DEEPEN, REFLECT, CONCLUDE, COMPLETE }
enum class MessageAuthor { USER, ASSISTANT }

data class ConversationMessage(
    val id: String,
    val author: MessageAuthor,
    val text: String,
    val createdAtEpochMillis: Long,
)

data class JournalDraft(val body: String, val localeTag: String)

data class SessionSnapshot(
    val sessionId: String,
    val localeTag: String,
    val phase: SessionPhase,
    val messages: List<ConversationMessage>,
    val journalMaterial: List<String>,
    val draft: JournalDraft? = null,
)

data class ProviderRequest(
    val sessionId: String,
    val localeTag: String,
    val phase: SessionPhase,
    val messages: List<ConversationMessage>,
)

data class ProviderTurn(
    val reply: String,
    val nextPhase: SessionPhase,
    val journalMaterial: String? = null,
)
```

Create `app/src/main/java/com/nytc/app/domain/session/ConversationProvider.kt`:

```kotlin
package com.nytc.app.domain.session

fun interface ConversationProvider {
    suspend fun respond(request: ProviderRequest): ProviderTurn
}
```

- [ ] **Step 4: Implement the minimal orchestrator**

Create `app/src/main/java/com/nytc/app/domain/session/SessionOrchestrator.kt`:

```kotlin
package com.nytc.app.domain.session

import java.util.UUID

class SessionOrchestrator(
    private val provider: ConversationProvider,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private var current: SessionSnapshot? = null

    suspend fun start(localeTag: String): SessionSnapshot {
        val greeting = if (localeTag.startsWith("it"))
            "Com'è andata la tua giornata?"
        else
            "How did your day go?"
        return SessionSnapshot(
            sessionId = newId(),
            localeTag = localeTag,
            phase = SessionPhase.RECONSTRUCT,
            messages = listOf(message(MessageAuthor.ASSISTANT, greeting)),
            journalMaterial = emptyList(),
        ).also { current = it }
    }

    suspend fun send(text: String): SessionSnapshot {
        require(text.isNotBlank()) { "Message must not be blank" }
        val active = checkNotNull(current) { "Session has not started" }
        check(active.phase != SessionPhase.COMPLETE) { "Session is complete" }
        val withUser = active.copy(
            messages = active.messages + message(MessageAuthor.USER, text.trim()),
        )
        val turn = provider.respond(
            ProviderRequest(
                sessionId = withUser.sessionId,
                localeTag = withUser.localeTag,
                phase = withUser.phase,
                messages = withUser.messages,
            ),
        )
        return withUser.copy(
            phase = turn.nextPhase,
            messages = withUser.messages + message(MessageAuthor.ASSISTANT, turn.reply),
            journalMaterial = withUser.journalMaterial + listOfNotNull(turn.journalMaterial),
        ).also { current = it }
    }

    fun finish(): SessionSnapshot {
        val active = checkNotNull(current) { "Session has not started" }
        val fallback = active.messages
            .filter { it.author == MessageAuthor.USER }
            .joinToString(" ") { it.text }
        val body = active.journalMaterial.joinToString(" ").ifBlank { fallback }
        return active.copy(
            phase = SessionPhase.COMPLETE,
            draft = JournalDraft(body = body, localeTag = active.localeTag),
        ).also { current = it }
    }

    fun snapshot(): SessionSnapshot? = current

    private fun message(author: MessageAuthor, text: String) = ConversationMessage(
        id = newId(),
        author = author,
        text = text,
        createdAtEpochMillis = now(),
    )
}
```

- [ ] **Step 5: Run tests and verify GREEN**

Run: `./gradlew :app:testDebugUnitTest --tests '*SessionOrchestratorTest'`

Expected: four tests PASS.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/nytc/app/domain app/src/test/java/com/nytc/app/domain
git commit -m "feat: add guided session domain"
```

### Task 3: Deterministic Bilingual Provider And In-Memory Journal

**Files:**
- Create: `app/src/main/java/com/nytc/app/data/LocalGuidedProvider.kt`
- Create: `app/src/main/java/com/nytc/app/data/InMemoryJournalRepository.kt`
- Test: `app/src/test/java/com/nytc/app/data/LocalGuidedProviderTest.kt`
- Test: `app/src/test/java/com/nytc/app/data/InMemoryJournalRepositoryTest.kt`

**Interfaces:**
- Consumes: `ConversationProvider`, `ProviderRequest`, `ProviderTurn`, and `JournalDraft` from Task 2.
- Produces: `LocalGuidedProvider`, `JournalEntry`, and `InMemoryJournalRepository.save/update/entries`.

- [ ] **Step 1: Write failing provider and repository tests**

Create `app/src/test/java/com/nytc/app/data/LocalGuidedProviderTest.kt` with tests that assert the first Italian response contains `momento` and advances to `DEEPEN`, while the third English response advances to `CONCLUDE` and contains `ready`.

```kotlin
package com.nytc.app.data

import com.nytc.app.domain.session.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalGuidedProviderTest {
    @Test
    fun `first Italian turn asks about a meaningful moment`() = runTest {
        val turn = LocalGuidedProvider().respond(request("it", 1, SessionPhase.RECONSTRUCT))
        assertTrue(turn.reply.contains("momento"))
        assertEquals(SessionPhase.DEEPEN, turn.nextPhase)
    }

    @Test
    fun `third English turn offers to prepare the diary`() = runTest {
        val turn = LocalGuidedProvider().respond(request("en", 3, SessionPhase.REFLECT))
        assertTrue(turn.reply.contains("ready", ignoreCase = true))
        assertEquals(SessionPhase.CONCLUDE, turn.nextPhase)
    }

    private fun request(locale: String, userMessages: Int, phase: SessionPhase): ProviderRequest {
        val messages = (1..userMessages).map {
            ConversationMessage("$it", MessageAuthor.USER, "message $it", it.toLong())
        }
        return ProviderRequest("session", locale, phase, messages)
    }
}
```

Create `app/src/test/java/com/nytc/app/data/InMemoryJournalRepositoryTest.kt`:

```kotlin
package com.nytc.app.data

import com.nytc.app.domain.session.JournalDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class InMemoryJournalRepositoryTest {
    @Test
    fun `saved drafts can be edited without changing their id`() {
        val repository = InMemoryJournalRepository(now = { 42L }, newId = { "entry-1" })
        val saved = repository.save(JournalDraft("First", "en"))
        repository.update(saved.id, "Revised")
        assertEquals("entry-1", repository.entries().single().id)
        assertEquals("Revised", repository.entries().single().body)
    }
}
```

- [ ] **Step 2: Run tests and verify RED**

Run: `./gradlew :app:testDebugUnitTest --tests '*LocalGuidedProviderTest' --tests '*InMemoryJournalRepositoryTest'`

Expected: FAIL because both concrete classes are missing.

- [ ] **Step 3: Implement provider and repository**

Create `app/src/main/java/com/nytc/app/data/LocalGuidedProvider.kt`:

```kotlin
package com.nytc.app.data

import com.nytc.app.domain.session.*

class LocalGuidedProvider : ConversationProvider {
    override suspend fun respond(request: ProviderRequest): ProviderTurn {
        val userMessages = request.messages.count { it.author == MessageAuthor.USER }
        val italian = request.localeTag.startsWith("it")
        val latest = request.messages.last { it.author == MessageAuthor.USER }.text
        return when (userMessages) {
            1 -> ProviderTurn(
                reply = if (italian)
                    "Quale momento di questa giornata ti è rimasto più impresso?"
                else
                    "Which moment from today stayed with you most?",
                nextPhase = SessionPhase.DEEPEN,
                journalMaterial = latest,
            )
            2 -> ProviderTurn(
                reply = if (italian)
                    "Che cosa hai provato in quel momento?"
                else
                    "What did you feel in that moment?",
                nextPhase = SessionPhase.REFLECT,
                journalMaterial = latest,
            )
            else -> ProviderTurn(
                reply = if (italian)
                    "Mi sembra di avere abbastanza per il diario. Vuoi prepararlo ora?"
                else
                    "I think we're ready to prepare your diary. Shall we do that now?",
                nextPhase = SessionPhase.CONCLUDE,
                journalMaterial = latest,
            )
        }
    }
}
```

Create `app/src/main/java/com/nytc/app/data/InMemoryJournalRepository.kt`:

```kotlin
package com.nytc.app.data

import com.nytc.app.domain.session.JournalDraft
import java.util.UUID

data class JournalEntry(
    val id: String,
    val body: String,
    val localeTag: String,
    val updatedAtEpochMillis: Long,
)

class InMemoryJournalRepository(
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private val stored = linkedMapOf<String, JournalEntry>()

    fun save(draft: JournalDraft): JournalEntry = JournalEntry(
        id = newId(),
        body = draft.body,
        localeTag = draft.localeTag,
        updatedAtEpochMillis = now(),
    ).also { stored[it.id] = it }

    fun update(id: String, body: String): JournalEntry {
        val current = checkNotNull(stored[id]) { "Unknown journal entry: $id" }
        return current.copy(body = body, updatedAtEpochMillis = now())
            .also { stored[id] = it }
    }

    fun entries(): List<JournalEntry> = stored.values.sortedByDescending { it.updatedAtEpochMillis }
}
```

- [ ] **Step 4: Run tests and verify GREEN**

Run: `./gradlew :app:testDebugUnitTest --tests '*LocalGuidedProviderTest' --tests '*InMemoryJournalRepositoryTest'`

Expected: three tests PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/nytc/app/data app/src/test/java/com/nytc/app/data
git commit -m "feat: add local guided provider and journal store"
```

### Task 4: Application View Model

**Files:**
- Create: `app/src/main/java/com/nytc/app/ui/NytcViewModel.kt`
- Test: `app/src/test/java/com/nytc/app/ui/NytcViewModelTest.kt`

**Interfaces:**
- Consumes: `SessionOrchestrator`, `LocalGuidedProvider`, and `InMemoryJournalRepository`.
- Produces: `NytcUiState`, `startSession`, `sendMessage`, `finishSession`, and `updateDiary`.

- [ ] **Step 1: Write a failing end-to-end view-model test**

Create `app/src/test/java/com/nytc/app/ui/NytcViewModelTest.kt` that starts an Italian session, sends three messages, finishes, edits the generated entry, and asserts the archive contains the edited body.

```kotlin
package com.nytc.app.ui

import com.nytc.app.data.InMemoryJournalRepository
import com.nytc.app.data.LocalGuidedProvider
import com.nytc.app.domain.session.SessionOrchestrator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class NytcViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `conversation produces an editable archive entry`() = runTest(dispatcher) {
        val repository = InMemoryJournalRepository(newId = { "entry" })
        val viewModel = NytcViewModel(
            orchestrator = SessionOrchestrator(LocalGuidedProvider()),
            repository = repository,
        )
        viewModel.startSession("it")
        advanceUntilIdle()
        viewModel.sendMessage("Ho lavorato molto")
        advanceUntilIdle()
        viewModel.sendMessage("La riunione del pomeriggio")
        advanceUntilIdle()
        viewModel.sendMessage("Ero soddisfatto")
        advanceUntilIdle()
        viewModel.finishSession()
        viewModel.updateDiary("Un pomeriggio impegnativo ma soddisfacente.")
        assertEquals("Un pomeriggio impegnativo ma soddisfacente.", viewModel.state.value.entries.single().body)
    }
}
```

- [ ] **Step 2: Run test and verify RED**

Run: `./gradlew :app:testDebugUnitTest --tests '*NytcViewModelTest'`

Expected: FAIL because `NytcViewModel` is missing.

- [ ] **Step 3: Implement the view model**

Create `app/src/main/java/com/nytc/app/ui/NytcViewModel.kt` with this public state and behavior:

```kotlin
package com.nytc.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nytc.app.data.*
import com.nytc.app.domain.session.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NytcUiState(
    val session: SessionSnapshot? = null,
    val activeEntry: JournalEntry? = null,
    val entries: List<JournalEntry> = emptyList(),
    val isWorking: Boolean = false,
    val error: String? = null,
)

class NytcViewModel(
    private val orchestrator: SessionOrchestrator = SessionOrchestrator(LocalGuidedProvider()),
    private val repository: InMemoryJournalRepository = InMemoryJournalRepository(),
) : ViewModel() {
    private val mutableState = MutableStateFlow(NytcUiState())
    val state: StateFlow<NytcUiState> = mutableState.asStateFlow()

    fun startSession(localeTag: String) = launchAction {
        mutableState.value = mutableState.value.copy(session = orchestrator.start(localeTag))
    }

    fun sendMessage(text: String) = launchAction {
        mutableState.value = mutableState.value.copy(session = orchestrator.send(text))
    }

    fun finishSession() {
        val snapshot = orchestrator.finish()
        val entry = repository.save(checkNotNull(snapshot.draft))
        mutableState.value = mutableState.value.copy(
            session = snapshot,
            activeEntry = entry,
            entries = repository.entries(),
        )
    }

    fun updateDiary(body: String) {
        val active = checkNotNull(mutableState.value.activeEntry)
        val updated = repository.update(active.id, body)
        mutableState.value = mutableState.value.copy(
            activeEntry = updated,
            entries = repository.entries(),
        )
    }

    private fun launchAction(block: suspend () -> Unit) {
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(isWorking = true, error = null)
            runCatching { block() }
                .onFailure { mutableState.value = mutableState.value.copy(error = it.message) }
            mutableState.value = mutableState.value.copy(isWorking = false)
        }
    }
}
```

- [ ] **Step 4: Run test and verify GREEN**

Run: `./gradlew :app:testDebugUnitTest --tests '*NytcViewModelTest'`

Expected: one test PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/nytc/app/ui/NytcViewModel.kt app/src/test/java/com/nytc/app/ui
git commit -m "feat: connect conversation to diary state"
```

### Task 5: Five-Destination Compose Shell

**Files:**
- Modify: `app/src/main/java/com/nytc/app/ui/NytcApp.kt`
- Create: `app/src/main/java/com/nytc/app/feature/today/TodayScreen.kt`
- Create: `app/src/main/java/com/nytc/app/feature/conversation/ConversationScreen.kt`
- Create: `app/src/main/java/com/nytc/app/feature/diary/DiaryScreen.kt`
- Create: `app/src/main/java/com/nytc/app/feature/archive/ArchiveScreen.kt`
- Create: `app/src/main/java/com/nytc/app/feature/settings/SettingsScreen.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/main/res/values-it/strings.xml`
- Test: `app/src/androidTest/java/com/nytc/app/NavigationTest.kt`

**Interfaces:**
- Consumes: `NytcViewModel` and `NytcUiState` from Task 4.
- Produces: accessible navigation between Today, Conversation, Diary, Archive, and Settings.

- [ ] **Step 1: Write failing navigation test**

Create `app/src/androidTest/java/com/nytc/app/NavigationTest.kt`:

```kotlin
package com.nytc.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationReachesArchiveAndSettings() {
        compose.onNodeWithContentDescription("Archive").performClick()
        compose.onNodeWithText("Your diary").assertIsDisplayed()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Settings and data").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Compile test and verify RED**

Run: `./gradlew :app:compileDebugAndroidTestKotlin`

Expected: compilation succeeds, but `connectedDebugAndroidTest` fails because Archive and Settings nodes do not exist.

- [ ] **Step 3: Implement focused screens**

Create `app/src/main/java/com/nytc/app/feature/today/TodayScreen.kt`:

```kotlin
package com.nytc.app.feature.today

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nytc.app.R

@Composable
fun TodayScreen(hasDraft: Boolean, onStart: () -> Unit, onOpenDiary: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.today_title), style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onStart) { Text(stringResource(R.string.start_conversation)) }
        if (hasDraft) TextButton(onClick = onOpenDiary) { Text(stringResource(R.string.open_diary)) }
    }
}
```

Create `app/src/main/java/com/nytc/app/feature/conversation/ConversationScreen.kt`:

```kotlin
package com.nytc.app.feature.conversation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nytc.app.R
import com.nytc.app.domain.session.*

@Composable
fun ConversationScreen(
    messages: List<ConversationMessage>,
    isWorking: Boolean,
    onSend: (String) -> Unit,
    onFinish: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages, key = { it.id }) { message ->
                val user = message.author == MessageAuthor.USER
                Box(Modifier.fillMaxWidth(), contentAlignment = if (user) Alignment.CenterEnd else Alignment.CenterStart) {
                    Text(
                        text = message.text,
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .background(if (user) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.message_label)) },
                enabled = !isWorking,
            )
            IconButton(
                enabled = input.isNotBlank() && !isWorking,
                onClick = { onSend(input); input = "" },
            ) {
                Icon(Icons.Default.Send, contentDescription = stringResource(R.string.send))
            }
        }
        if (messages.any { it.author == MessageAuthor.USER }) {
            TextButton(onClick = onFinish, enabled = !isWorking, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.prepare_diary))
            }
        }
    }
}
```

Create `app/src/main/java/com/nytc/app/feature/diary/DiaryScreen.kt`:

```kotlin
package com.nytc.app.feature.diary

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nytc.app.R

@Composable
fun DiaryScreen(body: String?, onBodyChange: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.diary_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        if (body == null) {
            Text(stringResource(R.string.empty_diary))
        } else {
            OutlinedTextField(
                value = body,
                onValueChange = onBodyChange,
                modifier = Modifier.fillMaxSize(),
                label = { Text(stringResource(R.string.diary_text)) },
                minLines = 12,
            )
        }
    }
}
```

Create `app/src/main/java/com/nytc/app/feature/archive/ArchiveScreen.kt`:

```kotlin
package com.nytc.app.feature.archive

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nytc.app.R
import com.nytc.app.data.JournalEntry

@Composable
fun ArchiveScreen(entries: List<JournalEntry>, onEntryClick: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.archive_heading), style = MaterialTheme.typography.headlineMedium)
        if (entries.isEmpty()) {
            Text(stringResource(R.string.empty_archive), modifier = Modifier.padding(top = 24.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries, key = { it.id }) { entry ->
                    ListItem(
                        headlineContent = { Text(entry.body, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.clickable { onEntryClick(entry.id) },
                    )
                }
            }
        }
    }
}
```

Create `app/src/main/java/com/nytc/app/feature/settings/SettingsScreen.kt`:

```kotlin
package com.nytc.app.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nytc.app.R

@Composable
fun SettingsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.settings_heading), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.settings_foundation_note), modifier = Modifier.padding(top = 16.dp))
    }
}
```

- [ ] **Step 4: Add archive selection and the navigation shell**

Add to `InMemoryJournalRepository`:

```kotlin
fun entry(id: String): JournalEntry? = stored[id]
```

Add to `NytcViewModel`:

```kotlin
fun openEntry(id: String) {
    mutableState.value = mutableState.value.copy(activeEntry = repository.entry(id))
}
```

Replace `app/src/main/java/com/nytc/app/ui/NytcApp.kt`:

```kotlin
package com.nytc.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nytc.app.R
import com.nytc.app.feature.archive.ArchiveScreen
import com.nytc.app.feature.conversation.ConversationScreen
import com.nytc.app.feature.diary.DiaryScreen
import com.nytc.app.feature.settings.SettingsScreen
import com.nytc.app.feature.today.TodayScreen
import java.util.Locale

private enum class Destination(@StringRes val label: Int, val icon: ImageVector) {
    TODAY(R.string.today_title, Icons.Default.Home),
    CONVERSATION(R.string.conversation_title, Icons.Default.Chat),
    DIARY(R.string.diary_title, Icons.Default.Edit),
    ARCHIVE(R.string.archive_title, Icons.Default.Book),
    SETTINGS(R.string.settings_title, Icons.Default.Settings),
}

@Composable
fun NytcApp(viewModel: NytcViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var destination by rememberSaveable { mutableStateOf(Destination.TODAY) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { item ->
                    val label = stringResource(item.label)
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destination = item },
                        icon = { Icon(item.icon, contentDescription = label) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { padding ->
        Surface(modifier = Modifier.padding(padding)) {
            when (destination) {
                Destination.TODAY -> TodayScreen(
                    hasDraft = state.activeEntry != null,
                    onStart = { viewModel.startSession(Locale.getDefault().toLanguageTag()); destination = Destination.CONVERSATION },
                    onOpenDiary = { destination = Destination.DIARY },
                )
                Destination.CONVERSATION -> ConversationScreen(
                    messages = state.session?.messages.orEmpty(),
                    isWorking = state.isWorking,
                    onSend = viewModel::sendMessage,
                    onFinish = { viewModel.finishSession(); destination = Destination.DIARY },
                )
                Destination.DIARY -> DiaryScreen(
                    body = state.activeEntry?.body,
                    onBodyChange = viewModel::updateDiary,
                )
                Destination.ARCHIVE -> ArchiveScreen(state.entries) { id ->
                    viewModel.openEntry(id)
                    destination = Destination.DIARY
                }
                Destination.SETTINGS -> SettingsScreen()
            }
        }
    }
}
```

- [ ] **Step 5: Replace English and Italian copy exactly**

Replace `app/src/main/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">NYTC</string>
    <string name="today_title">Today</string>
    <string name="conversation_title">Conversation</string>
    <string name="diary_title">Diary</string>
    <string name="archive_title">Archive</string>
    <string name="settings_title">Settings</string>
    <string name="start_conversation">Start conversation</string>
    <string name="open_diary">Open today\'s diary</string>
    <string name="message_label">Message</string>
    <string name="send">Send</string>
    <string name="prepare_diary">Prepare diary</string>
    <string name="diary_text">Diary text</string>
    <string name="empty_diary">Complete a conversation to create today\'s diary.</string>
    <string name="archive_heading">Your diary</string>
    <string name="empty_archive">Your completed entries will appear here.</string>
    <string name="settings_heading">Settings and data</string>
    <string name="settings_foundation_note">Calendar, movement context, voice, and encrypted backup will be added in later increments.</string>
</resources>
```

Replace `app/src/main/res/values-it/strings.xml`:

```xml
<resources>
    <string name="app_name">NYTC</string>
    <string name="today_title">Oggi</string>
    <string name="conversation_title">Conversazione</string>
    <string name="diary_title">Diario</string>
    <string name="archive_title">Archivio</string>
    <string name="settings_title">Impostazioni</string>
    <string name="start_conversation">Inizia la conversazione</string>
    <string name="open_diary">Apri il diario di oggi</string>
    <string name="message_label">Messaggio</string>
    <string name="send">Invia</string>
    <string name="prepare_diary">Prepara il diario</string>
    <string name="diary_text">Testo del diario</string>
    <string name="empty_diary">Completa una conversazione per creare il diario di oggi.</string>
    <string name="archive_heading">Il tuo diario</string>
    <string name="empty_archive">Le voci completate appariranno qui.</string>
    <string name="settings_heading">Impostazioni e dati</string>
    <string name="settings_foundation_note">Calendario, spostamenti, voce e backup cifrato saranno aggiunti nei prossimi incrementi.</string>
</resources>
```

Verify resource parity:

```bash
comm -3 \
  <(rg -o 'name="[^"]+' app/src/main/res/values/strings.xml | sort) \
  <(rg -o 'name="[^"]+' app/src/main/res/values-it/strings.xml | sort)
```

Expected: no output.

- [ ] **Step 6: Run navigation and unit tests**

Run: `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest`

Expected: all JVM tests PASS; `NavigationTest` and `AppLaunchTest` PASS.

- [ ] **Step 7: Commit**

```bash
git add app/src/main/java/com/nytc/app/feature app/src/main/java/com/nytc/app/ui/NytcApp.kt app/src/main/res app/src/androidTest
git commit -m "feat: add NYTC application shell"
```

### Task 6: Full Evening Journey And Accessibility Gate

**Files:**
- Modify: `app/src/main/java/com/nytc/app/ui/NytcViewModel.kt`
- Modify: `app/src/main/java/com/nytc/app/ui/NytcApp.kt`
- Test: `app/src/androidTest/java/com/nytc/app/EveningJourneyTest.kt`
- Test: `app/src/androidTest/java/com/nytc/app/ErrorPresentationTest.kt`
- Create: `docs/testing/android-foundation.md`

**Interfaces:**
- Consumes: all public interfaces from Tasks 1-5.
- Produces: a verified Today-to-conversation-to-editable-diary journey and documented local commands.

- [ ] **Step 1: Write journey and failing error-presentation tests**

Create `app/src/androidTest/java/com/nytc/app/EveningJourneyTest.kt`:

```kotlin
package com.nytc.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class EveningJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun conversationCreatesEditableDiary() {
        compose.onNodeWithText("Start conversation").performClick()
        listOf("Work was intense", "The afternoon meeting", "I felt proud").forEach { answer ->
            compose.onNodeWithText("Message").performTextInput(answer)
            compose.onNodeWithContentDescription("Send").performClick()
            compose.waitForIdle()
        }
        compose.onNodeWithText("Prepare diary").performClick()
        compose.onNodeWithText("Diary text").assertIsDisplayed().performTextReplacement("A demanding but satisfying afternoon.")
        compose.onNodeWithContentDescription("Archive").performClick()
        compose.onNodeWithText("A demanding but satisfying afternoon.").assertIsDisplayed()
    }
}
```

Create `app/src/androidTest/java/com/nytc/app/ErrorPresentationTest.kt`:

```kotlin
package com.nytc.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.nytc.app.data.InMemoryJournalRepository
import com.nytc.app.domain.session.ConversationProvider
import com.nytc.app.domain.session.SessionOrchestrator
import com.nytc.app.ui.NytcApp
import com.nytc.app.ui.NytcViewModel
import com.nytc.app.ui.theme.NytcTheme
import org.junit.Rule
import org.junit.Test

class ErrorPresentationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun providerFailureAppearsInSnackbar() {
        val provider = ConversationProvider { error("Provider unavailable") }
        val viewModel = NytcViewModel(
            orchestrator = SessionOrchestrator(provider),
            repository = InMemoryJournalRepository(),
        )
        compose.setContent { NytcTheme { NytcApp(viewModel) } }
        compose.onNodeWithText("Start conversation").performClick()
        compose.waitUntil { compose.onAllNodesWithText("How did your day go?").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Message").performTextInput("A long day")
        compose.onNodeWithContentDescription("Send").performClick()
        compose.waitUntil { compose.onAllNodesWithText("Provider unavailable").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Provider unavailable").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run instrumentation tests and verify RED**

Run: `./gradlew :app:connectedDebugAndroidTest`

Expected: `EveningJourneyTest` passes and `ErrorPresentationTest` FAILS because no snackbar renders `state.error`.

- [ ] **Step 3: Render and consume application errors**

Add to `NytcViewModel`:

```kotlin
fun dismissError() {
    mutableState.value = mutableState.value.copy(error = null)
}
```

In `NytcApp`, add immediately after collecting `state`:

```kotlin
val snackbarHostState = remember { SnackbarHostState() }
LaunchedEffect(state.error) {
    state.error?.let { message ->
        snackbarHostState.showSnackbar(message)
        viewModel.dismissError()
    }
}
```

Add this argument to the existing `Scaffold` call:

```kotlin
snackbarHost = { SnackbarHost(snackbarHostState) },
```

Run: `./gradlew :app:connectedDebugAndroidTest`

Expected: both tests PASS.

- [ ] **Step 4: Run the complete verification matrix**

Run:

```bash
./gradlew clean lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest connectedDebugAndroidTest
```

Expected: BUILD SUCCESSFUL, zero lint errors, all JVM and instrumentation tests PASS.

- [ ] **Step 5: Record reproducible developer commands**

Create `docs/testing/android-foundation.md`:

````markdown
# Android Foundation Verification

Prerequisites: JDK 17, Android SDK platform 36, and one API 36 emulator or device for instrumentation tests.

```bash
./gradlew lintDebug testDebugUnitTest assembleDebug
./gradlew connectedDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The foundation deliberately keeps all journal content in memory. Closing the process clears it until encrypted persistence is implemented.
````

- [ ] **Step 6: Commit**

```bash
git add app docs/testing/android-foundation.md
git commit -m "test: verify evening journaling journey"
```

## Plan Completion Gate

Before beginning the local-data-and-context plan, verify:

```bash
git status --short
./gradlew lintDebug testDebugUnitTest assembleDebug connectedDebugAndroidTest
```

Expected: clean worktree, BUILD SUCCESSFUL, and an installable debug APK. Manually confirm on both an English and Italian emulator that the full journey works and that force-stopping the app clears demo content rather than writing sensitive plaintext.
