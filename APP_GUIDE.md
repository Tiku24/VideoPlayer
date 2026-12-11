# VideoPlayer

An Android video player app for students, developers, and everyday learners that plays videos stored on your device and extracts their compressed audio to send to an AI backend so you can ask questions and learn more about topics discussed in the video.

---

## 1. What is it?

**VideoPlayer** is a native Android application built with Kotlin and Jetpack Compose. It lets you browse videos saved on your phone, watch them in a built-in media player, and tap **"Prepare video for AI"** to pull out only the audio track and upload it to a companion AI server.

Main features currently in the app:
- **Home screen with tabs:** Swipeable `Folders` and `Videos` tabs (`HomeScreen`).
- **Device video library:** Scans videos on the device through Android's media library (`MediaStore`) and lists their metadata (`VideoScreen`).
- **Built-in video playback:** Plays selected videos using Google's Media3 ExoPlayer inside the Compose UI (`ExoplayerUI`).
- **On-device AAC audio extraction:** Copies the compressed AAC audio track from a video into a lightweight `.m4a` file in the app's cache without re-encoding (`AudioExtractor`).
- **Backend audio upload:** Sends the extracted `.m4a` file as a multipart HTTP upload to a companion backend endpoint (`api/video/upload-audio`) so an AI service can process the spoken content.

---

## 2. Why does it exist?

When watching a recorded lecture, tutorial, or technical talk, you often hear a concept you do not fully understand or want to explore further.

**How people manage without the app:**
- Pause the video, manually write down timestamps or terms, and search the web separately.
- Upload an entire multi-hundred-megabyte video file to an AI tool, or convert the video to uncompressed audio (`PCM`/`WAV`), which makes file sizes huge as video length grows and wastes bandwidth and time.

**What improves with VideoPlayer:**
- Playback and AI preparation live in one place: while watching a video, one tap extracts just the audio and sends it to the AI backend.
- Because `AudioExtractor` copies the already-compressed **AAC** (`audio/mp4a-latm`) audio frames directly into an `.m4a` container instead of decoding them into uncompressed `PCM`/`WAV`, the extracted file stays small and finishes quickly even for long videos.

---

## 3. Real-world applications

- **Students reviewing recorded lectures:** A student watching a downloaded class video hears an unfamiliar term, taps **"Prepare video for AI"**, and prepares the lecture audio for follow-up explanations and study notes.
- **Developers learning from conference talks or tutorials:** A developer watching a coding walkthrough on their phone extracts the audio track quickly over mobile or home Wi-Fi without uploading gigabytes of video pixels.
- **Self-learners studying long-form workshops:** Anyone watching long instructional videos avoids massive uncompressed `WAV` files and gets a compact `.m4a` audio file ready for transcription or Q&A.

---

## 4. Tools and why we use them

| Tool | What it is | Why used here | Alternative | Real-life comparison |
|---|---|---|---|---|
| **Kotlin** (`2.0.0`) | Modern programming language for Android | Concise syntax, null safety, and coroutines for background audio/network work | Java (more boilerplate) | A well-organized toolbox where safety locks prevent common mistakes |
| **Jetpack Compose & Material 3** (BOM `2024.04.01`) | Declarative UI toolkit for Android | Builds screens (`HomeScreen`, `VideoScreen`, `ExoplayerUI`) directly in Kotlin with less code and automatic UI updates from state | XML Views (more files and manual view binding) | Describing what a room should look like and having it rearrange automatically when furniture changes |
| **Navigation Compose + Kotlinx Serialization** (`2.8.9` / `1.8.0`) | Screen-to-screen navigation with type-safe routes | Passes `ExoPlayer(videoUri)` safely between `VideoScreen` and `ExoplayerUI` without fragile string URLs | Raw string routes or Fragments | A labeled train ticket with checked fields instead of handwriting an address on paper |
| **Hilt** (`2.51.1`) | Dependency injection library | Automatically wires `Application`, `AudioExtractor`, `Retrofit`, and repositories into ViewModels (`@HiltViewModel`) | Manual factory classes (harder to maintain as screens grow) | A central supply manager delivering the exact tools each workstation asks for |
| **Android MediaStore** | System index of media files on the device | Lists local videos (`_ID`, `TITLE`, `DURATION`, `SIZE`, `RELATIVE_PATH`, etc.) without scanning every folder manually | Walking raw filesystem paths (breaks on modern Android scoped storage) | Asking the library's catalog desk for all video books instead of searching every shelf yourself |
| **Jetpack Media3 ExoPlayer** (`1.3.1`) | Google's official Android media playback engine | Plays local `content://` video URIs reliably with built-in player controls (`PlayerView`) and buffering/error callbacks | Android's basic `VideoView` (fewer controls and less extensible) | A commercial-grade Blu-ray player instead of a basic built-in TV slot |
| **Android `MediaExtractor` & `MediaMuxer`** | Low-level Android media APIs for reading tracks and writing containers | Reads the compressed AAC (`audio/mp4a-latm`) track and writes it straight to `.m4a`, avoiding huge uncompressed `PCM`/`WAV` files | FFmpeg (adds large native binaries) or decoding to `WAV` (huge file size) | Moving a chapter intact into a thinner binder instead of retyping every page on giant poster paper |
| **Retrofit & OkHttp** (`2.11.0` / `4.12.0`) | Type-safe HTTP client and networking engine | Uploads the `.m4a` file as `MultipartBody.Part` to `POST api/video/upload-audio` and parses JSON responses with Gson | `HttpURLConnection` (verbose manual multipart formatting) | A courier service with pre-printed shipping labels |
| **Kotlin Coroutines & `StateFlow`** | Asynchronous tasks and observable state streams | Keeps disk/media/network work off the UI thread (`Dispatchers.IO`, `viewModelScope`) and updates Compose smoothly | Callbacks or `AsyncTask` (deprecated, error-prone) | A kitchen order ticket system: cooks work in the back while the counter updates smoothly |

---

## 5. How it is structured

```mermaid
flowchart TD
    UI["UI Layer (Compose Screens & Navigation)<br/>MainActivity, HomeScreen, FolderScreen, VideoScreen, ExoplayerUI"]
    VM["Presentation Layer (Hilt ViewModels)<br/>VideoViewModel, VideoChatViewModel"]
    DOM["Domain Layer (Repository Interfaces)<br/>VideoPlayerRepo, AudioUploadRepo"]
    DATA["Data Layer (Implementations & Processing)<br/>VideoPlayerRepoImpl, AudioExtractor, AudioUploadRepoImpl"]
    EXT["Platform & External Systems<br/>Android MediaStore | MediaExtractor & MediaMuxer | Retrofit -> Backend API"]
    DI["Dependency Injection (Hilt Modules)<br/>BaseApp, DataModule, NetworkModule"]

    UI --> VM
    VM --> DOM
    DOM --> DATA
    DATA --> EXT
    DI -. provides dependencies .-> VM
    DI -. provides dependencies .-> DATA
```

One line per part:
- **UI Layer (`ui/screens/`, `ui/navigation/`, `MainActivity.kt`):** Draws the tabs, video cards, and ExoPlayer view, and forwards user taps to ViewModels.
- **Presentation Layer (`ui/ViewModel/`):** Holds screen state (`StateFlow`) that survives configuration changes and runs background jobs in `viewModelScope`.
- **Domain Layer (`domain/`):** Defines clean interfaces (`VideoPlayerRepo`, `AudioUploadRepo`) describing *what* data operations exist, separate from *how* they work.
- **Data Layer (`data/`):** Implements video querying (`VideoPlayerRepoImpl`), `.m4a` extraction (`AudioExtractor`), and multipart uploading (`AudioUploadRepoImpl` + `VideoChatApi`).
- **Dependency Injection (`BaseApp.kt`, `data/di/`):** Tells Hilt how to create singletons and repositories (`DataModule`, `NetworkModule`) and inject them where needed.

---

## 6. How data flows

Let's trace what happens from the moment a user taps **"Prepare video for AI"** on the player screen until the screen updates:

1. **User tap (`ExoplayerUI.kt`):** The user taps the `"Prepare video for AI"` button, which calls `chatViewModel.extractAudio(videoUri.toUri())`.
2. **State switches to loading (`VideoChatViewModel.kt`):** Inside `viewModelScope.launch`, `_isExtracting.value` is set to `true` and `_error.value` is cleared to `null`. Compose sees `isExtracting == true` and shows a `CircularProgressIndicator` and `"Extracting audio..."`.
3. **Track discovery & copy (`AudioExtractor.kt`):** Switching to `Dispatchers.IO`, `MediaExtractor` opens `videoUri`, loops through tracks until it finds `"audio/mp4a-latm"` (AAC), and `MediaMuxer` copies the compressed audio samples into `context.cacheDir/extracted_audio_<timestamp>.m4a`.
4. **Local file state updates (`VideoChatViewModel.kt`):** Once `extractToM4a` returns the `File`, `_audioFile.value = file` is emitted.
5. **Network upload (`AudioUploadRepoImpl.kt` & `VideoChatApi.kt`):** `audioUploadRepo.uploadAudio(file)` wraps the `.m4a` file in a `MultipartBody.Part` (`"audio/mp4"`, field `"file"`) and sends `POST api/video/upload-audio` via Retrofit, returning `AudioUploadResponse` (`message`, `filename`, `size_bytes`) which is logged.
6. **Completion or error UI (`ExoplayerUI.kt`):** In `finally`, `_isExtracting.value = false` hides the spinner. Compose reads `audioFile` (displaying file name, existence, and size in bytes) or `error` if extraction or upload threw an exception.

---

## 7. Build it step by step

Follow these steps in order so you can run a working app early and add capabilities chunk by chunk.

### Step 1: Project setup, permissions, and Hilt entry point

- **Goal:** Configure dependencies, permissions, and Hilt so the app compiles and launches.
- **What to do:**
  1. Create an Android project with Jetpack Compose (`minSdk = 24`, `targetSdk = 35`, `compileSdk = 35`).
  2. Add Hilt, Navigation Compose, Kotlinx Serialization, Media3 ExoPlayer (`media3-exoplayer`, `media3-exoplayer-dash`, `media3-ui`), and Retrofit/OkHttp (`retrofit`, `converter-gson`, `okhttp`) to `app/build.gradle.kts`.
  3. Declare `READ_MEDIA_VIDEO` and `INTERNET` permissions and register `BaseApp` in `AndroidManifest.xml`.
- **Key code (`app/src/main/AndroidManifest.xml` & `BaseApp.kt`):**

```xml
<uses-permission android:name="android.permission.READ_MEDIA_VIDEO"/>
<uses-permission android:name="android.permission.INTERNET" />

<application
    android:name=".BaseApp"
    android:usesCleartextTraffic="true" ... >
```

```kotlin
@HiltAndroidApp
class BaseApp : Application()
```

- **Why:** `READ_MEDIA_VIDEO` lets Android 13+ apps read local videos; `INTERNET` enables uploading extracted audio; `usesCleartextTraffic="true"` allows HTTP calls to a local development server (switch to HTTPS for production); `@HiltAndroidApp` initializes Hilt's dependency graph at app startup.
- **How to check it works:** Sync Gradle and run the app on a device or emulator; the empty app should launch without crashing.

---

### Step 2: Navigation routes and tabbed home screen

- **Goal:** Get a runnable UI shell with `Folders` and `Videos` tabs and type-safe navigation.
- **What to do:**
  1. Define `@Serializable` route objects/classes in `ui/navigation/Routes.kt`.
  2. Build `HomeScreen.kt` with a `TabRow` and `HorizontalPager` switching between `FolderScreen` and `VideoScreen`.
  3. Wire `NavHost` in `MainActivity.kt` (`@AndroidEntryPoint`) with `Home` as `startDestination`.
- **Key code (`Routes.kt` & `MainActivity.kt`):**

```kotlin
@Serializable object Videos
@Serializable object Folders
@Serializable object Home
@Serializable data class ExoPlayer(val videoUri: String)
```

```kotlin
NavHost(navController, startDestination = Home) {
    composable<Folders> { FolderScreen(navController) }
    composable<Videos> { VideoScreen(navController = navController) }
    composable<Home> { HomeScreen(navController = navController, modifier = Modifier.padding(innerPadding)) }
    composable<ExoPlayer> {
        val route = it.toRoute<ExoPlayer>()
        ExoplayerUI(videoUri = route.videoUri)
    }
}
```

- **Why:** Type-safe routes avoid manual URL string encoding bugs when passing `videoUri`, and a tabbed `HomeScreen` gives a working skeleton early.
- **How to check it works:** Run the app; you should be able to tap or swipe between the **Folders** and **Videos** tabs.

---

### Step 3: Query device videos with MediaStore

- **Goal:** Read local videos from the device and show them as clickable cards in `VideoScreen`.
- **What to do:**
  1. Create the `VideoFile` data model and `VideoPlayerRepo` interface.
  2. Implement `VideoPlayerRepoImpl` to query `MediaStore.Video.Media.EXTERNAL_CONTENT_URI` via `ContentResolver`.
  3. Provide `VideoPlayerRepo` in `DataModule`, collect it in `VideoViewModel`, and render cards in `VideoScreen`.
- **Key code (`VideoPlayerRepoImpl.kt` & `VideoScreen.kt`):**

```kotlin
val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
val cursor = application.contentResolver.query(uri, projection, null, null, null)
if (cursor != null) {
    while (cursor.moveToNext()) {
        val id = cursor.getString(0)
        // ... read title, size, duration, path, fileName, dateAdded, data
        allVideos.add(VideoFile(id = id, path = path, title = title, /* ... */))
    }
}
cursor?.close()
```

```kotlin
Card(modifier = Modifier.fillMaxWidth().padding(10.dp).clickable {
    val videoUri = ContentUris.withAppendedId(
        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
        requireNotNull(it.id).toLong()
    )
    navController.navigate(ExoPlayer(videoUri.toString()))
}) { /* Text metadata */ }
```

- **Why:** `MediaStore` is the standard scoped-storage-friendly way to query videos across Android versions, and passing a `content://` URI works reliably with both `ExoPlayer` and `MediaExtractor`.
- **How to check it works:** Grant video media permission to the app (in Android App Info/Permissions or via a permission prompt), place a sample `.mp4` video on the emulator/device, and verify it appears in the **Videos** tab.

---

### Step 4: Play selected videos with Media3 ExoPlayer

- **Goal:** Tapping a video card opens `ExoplayerUI` and plays the video with playback controls.
- **What to do:**
  1. Create and `remember` an `ExoPlayer` instance in `ExoplayerUI.kt`, prepare the `MediaItem`, and release it in `DisposableEffect`.
  2. Embed Media3's `PlayerView` inside Compose using `AndroidView` and show a loading indicator while buffering.
- **Key code (`ExoplayerUI.kt`):**

```kotlin
val exoPlayer = remember(context, videoUri) {
    ExoPlayer.Builder(context).build().apply {
        setMediaItem(MediaItem.fromUri(videoUri))
        prepare()
        playWhenReady = true
    }
}
DisposableEffect(exoPlayer) {
    onDispose { exoPlayer.release() }
}
```

- **Why:** `remember(context, videoUri)` keeps the player alive across recompositions, while `DisposableEffect` ensures native decoder/audio resources are freed when leaving the screen.
- **How to check it works:** Tap a video card from the **Videos** tab; the player opens and starts playing with play/pause/seek controls.

---

### Step 5: Extract compressed AAC audio on-device

- **Goal:** Extract the video's audio track into a compact `.m4a` file without converting to huge uncompressed `PCM`/`WAV`.
- **What to do:**
  1. Create `AudioExtractor` (`data/audio/AudioExtractor.kt`) running on `Dispatchers.IO`.
  2. Scan tracks with `MediaExtractor` for `"audio/mp4a-latm"` (AAC), select that track, and copy compressed samples directly into `MediaMuxer` (`MUXER_OUTPUT_MPEG_4`).
  3. Always stop/release `MediaMuxer` and `MediaExtractor` in `finally`, and delete partial output on failure.
- **Key code (`AudioExtractor.kt`):**

```kotlin
for (i in 0 until extractor.trackCount) {
    val format = extractor.getTrackFormat(i)
    if (format.getString(MediaFormat.KEY_MIME) == "audio/mp4a-latm") {
        audioTrackIndex = i
        audioFormat = format
        break
    }
}
extractor.selectTrack(audioTrackIndex)
muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
val outputTrackIndex = muxer.addTrack(audioFormat)
muxer.start()
// Loop extractor.readSampleData(...) -> muxer.writeSampleData(...) -> extractor.advance()
```

- **Why:** Remuxing compressed AAC samples skips decoding/re-encoding completely, keeping CPU usage low and output files small even for long videos.
- **How to check it works:** Tap **"Prepare video for AI"** on a video with AAC audio; the UI displays `"Audio extraction completed!"` along with the `.m4a` filename and byte size.

---

### Step 6: Upload audio to the AI backend

- **Goal:** Send the extracted `.m4a` file to your backend API using Retrofit and track progress/errors in `VideoChatViewModel`.
- **What to do:**
  1. Define `VideoChatApi` (`@Multipart @POST("api/video/upload-audio")`) and `AudioUploadResponse`.
  2. Implement `AudioUploadRepoImpl` to wrap the `.m4a` `File` as `"audio/mp4"` multipart form data (`name = "file"`).
  3. Configure `NetworkModule` with your backend base URL (replace `YOUR_SERVER_IP` with your machine's IP/domain).
  4. Wire `AudioExtractor` and `AudioUploadRepo` in `VideoChatViewModel.extractAudio(videoUri)`.
- **Key code (`NetworkModule.kt`, `VideoChatApi.kt`, `VideoChatViewModel.kt`):**

```kotlin
// NetworkModule.kt
Retrofit.Builder()
    .baseUrl("http://YOUR_SERVER_IP:8000/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()
```

```kotlin
// VideoChatApi.kt
@Multipart
@POST("api/video/upload-audio")
suspend fun uploadAudio(@Part file: MultipartBody.Part): Response<AudioUploadResponse>
```

```kotlin
// VideoChatViewModel.kt
val file = audioExtractor.extractToM4a(videoUri)
_audioFile.value = file
val response = audioUploadRepo.uploadAudio(file)
```

- **Why:** Separating `VideoChatApi` (HTTP contract), `AudioUploadRepo` (multipart packaging & error checking), and `VideoChatViewModel` (UI state) keeps networking testable and easy to extend with chat/Q&A endpoints later.
- **How to check it works:** Run your backend server listening on `POST /api/video/upload-audio`, tap **"Prepare video for AI"**, and check Logcat (`Response`) and server logs for the uploaded `audio.m4a` payload.

---

## 8. Run it

### Requirements
- **Android Studio** (or Android SDK 35 + Java 11 JDK).
- **Android device or emulator** running **Android 7.0 (API 24) or higher** (Android 13+ / API 33+ matches `READ_MEDIA_VIDEO`).
- **Companion backend server** exposing `POST /api/video/upload-audio` (optional for local playback, required for the upload step).

### Setup
1. Clone or open the `VideoPlayer` project in Android Studio.
2. In `app/src/main/java/com/example/videoplayer/data/di/NetworkModule.kt`, set `.baseUrl("http://YOUR_SERVER_IP:8000/")` to your backend server address.
3. Ensure the device/emulator has at least one `.mp4` video with an AAC (`audio/mp4a-latm`) audio track.
4. On Android 13+, grant **Photos and videos** (`READ_MEDIA_VIDEO`) permission to the app in system Settings if not yet prompted in-app.

### Run and test commands

From the project root (with `JAVA_HOME` pointing to a Java 11+ JDK, such as Android Studio's JBR):

```bash
# Build the debug APK
./gradlew assembleDebug

# Run local unit tests
./gradlew testDebugUnitTest

# Run instrumented tests on a connected device/emulator
./gradlew connectedDebugAndroidTest
```

> **Verification note:** In the environment where this guide was written, `./gradlew testDebugUnitTest` could not be executed because no Java Runtime (`JAVA_HOME`) was configured on the shell `PATH`. `assembleDebug`, `testDebugUnitTest`, and `connectedDebugAndroidTest` have not been run from this session.

---

## 9. Problems and fixes

| Symptom | Cause | Fix |
|---|---|---|
| Extracted audio file becomes huge for longer videos | Converting video audio to uncompressed `PCM`/`WAV` stores raw samples instead of compressed frames | Use `MediaExtractor` + `MediaMuxer` in `AudioExtractor` to copy the already-compressed AAC (`audio/mp4a-latm`) track directly into `.m4a` |
| `IllegalStateException: AAC audio track not found in this video` | The video uses a non-AAC audio codec (e.g., MP3, Opus, or AC-3) or has no audio track | Current design expects `"audio/mp4a-latm"`; future improvement is transcoding unsupported codecs or handling silent videos gracefully |
| Empty video list on Android 13+ | `READ_MEDIA_VIDEO` is declared in `AndroidManifest.xml`, but Android requires runtime permission approval from the user | Grant video media permission in system settings or add an in-app runtime permission launcher (`ActivityResultContracts.RequestPermission`) |
| Network upload fails to local `http://` server | Android blocks unencrypted HTTP by default on modern API levels | `android:usesCleartextTraffic="true"` is enabled in `AndroidManifest.xml` for local development; switch to `https://` for production |
| Overwhelmed figuring out where to start | Building playback, storage querying, audio extraction, and AI upload all at once feels too big | Build chunk by chunk: navigation shell -> MediaStore list -> ExoPlayer playback -> local `.m4a` extraction -> Retrofit upload |

---

## 10. Limits and next improvements

Current limits observed in the codebase:
- **Runtime permission UI:** `VideoScreen` calls `loadAllVideos()` directly without prompting the user for `READ_MEDIA_VIDEO` (or `READ_EXTERNAL_STORAGE` on Android 12 and below).
- **Folders tab placeholder:** `FolderScreen.kt` currently renders only `Text("Folder")`, even though `VideoPlayerRepoImpl.getVideosByFolder(...)` is already implemented.
- **AAC-only extraction:** `AudioExtractor` only extracts `"audio/mp4a-latm"` tracks and does not clean up old `.m4a` files in `cacheDir` after upload.
- **AI chat UI & response display:** `VideoChatViewModel` logs `AudioUploadResponse` (`Log.e("Response", ...)`) rather than displaying server responses or a Q&A chat interface on screen.
- **Raw metadata formatting:** `VideoScreen` prints raw millisecond durations, byte sizes, and Unix timestamps directly as text.
- **Unused helper & minimal tests:** `safeApiCall`/`ApiResponse` in `ApiResponse.kt` is ready but unused by `AudioUploadRepoImpl`, and `ExampleUnitTest` only contains the default template test.

Next logical improvements:
1. Add runtime permission handling (`READ_MEDIA_VIDEO` on API 33+, `READ_EXTERNAL_STORAGE` on API 24–32) before querying `MediaStore`.
2. Connect `FolderScreen` to `VideoPlayerRepo.getVideosByFolder(...)` and format durations/file sizes cleanly in `VideoScreen`.
3. Add a question input and AI answer/transcript UI in `ExoplayerUI` backed by `AudioUploadResponse` and a follow-up chat API endpoint.
4. Delete cached `.m4a` files after upload succeeds (or fails) to keep app cache tidy.
5. Add unit tests for `VideoPlayerRepoImpl`, `AudioUploadRepoImpl`, and `VideoChatViewModel`.

---

## 11. Glossary

- **AAC (`audio/mp4a-latm`):** Advanced Audio Coding, a widely used compressed audio format that keeps speech and music small without noticeable quality loss.
- **APK:** Android Package, the installable file built from your Android app code and resources.
- **Compose (`Jetpack Compose`):** Android's modern toolkit for building UI with Kotlin functions (`@Composable`) instead of XML layout files.
- **Coroutine / `Dispatchers.IO`:** Lightweight Kotlin background task mechanism; `Dispatchers.IO` runs file and network operations without freezing the screen.
- **Dependency Injection (Hilt):** A pattern and library that automatically creates and supplies shared objects (like repositories and Retrofit) to ViewModels.
- **ExoPlayer (`Media3`):** Google's extensible media playback library for playing audio and video in Android apps.
- **`M4A` (`MPEG-4 Audio`):** An audio-only container format commonly used to hold compressed AAC audio.
- **`MediaExtractor`:** An Android class that reads media files and separates video and audio tracks into raw compressed packets.
- **`MediaMuxer`:** An Android class that packages elementary audio/video tracks into an output container such as `.mp4` or `.m4a`.
- **`MediaStore`:** Android's built-in database of photos, videos, and audio stored on the device.
- **Multipart Upload (`MultipartBody.Part`):** An HTTP POST format used to upload binary files (like `.m4a` audio) alongside form fields.
- **`PCM` / `WAV`:** Uncompressed raw audio formats whose file sizes grow very large compared to compressed AAC.
- **Retrofit:** An Android/Java library that turns HTTP API endpoints into regular Kotlin interface methods.
- **`StateFlow`:** A reactive Kotlin data holder that notifies the UI whenever its stored value changes.
- **`ViewModel`:** An Android architecture component that holds screen state and survives screen rotations or configuration changes.
