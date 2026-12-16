# VideoPlayer

An Android video player app for students, developers, and everyday learners that plays local videos, extracts their compressed audio, transcribes spoken content via an AI backend, and saves timestamped transcripts locally on the device for future Q&A and study.

---

## 1. What is it?

**VideoPlayer** is a native Android application built with Kotlin and Jetpack Compose. It lets you browse videos saved on your phone, watch them in a built-in media player, and tap **"Prepare video for AI"** to extract the audio track, upload it to a companion backend, generate a timestamped transcript, and store that transcript on your device using a local database.

Main features currently in the app:
- **Home screen with tabs:** Swipeable `Folders` and `Videos` tabs (`HomeScreen`).
- **Device video library:** Scans videos on the device through Android's media library (`MediaStore`) and lists their metadata (`VideoScreen`).
- **Built-in video playback:** Plays selected videos using Google's Media3 ExoPlayer inside the Compose UI (`ExoplayerUI`).
- **On-device AAC audio extraction:** Copies the compressed AAC audio track from a video into a lightweight `.m4a` file in the app's cache without re-encoding (`AudioExtractor`).
- **Backend audio upload & transcription:** Uploads the `.m4a` file (`POST api/video/upload-audio`) and triggers server-side speech transcription (`POST api/video/transcribe/{filename}`) returning the full text, detected language, and timestamped segments.
- **Offline transcript persistence (Room):** Saves the transcript and its timestamped segments in a local SQLite database (`video_player_database`) keyed by `videoUri`, and reads them back for verification in Logcat (`ROOM_TEST`).

---

## 2. Why does it exist?

When watching a recorded lecture, tutorial, or technical talk, you often hear a concept you do not fully understand or want to explore further.

**How people manage without the app:**
- Pause the video, manually write down timestamps or terms, and search the web separately.
- Upload an entire multi-hundred-megabyte video file to an AI tool, or convert the video to uncompressed audio (`PCM`/`WAV`), which makes file sizes huge as video length grows and wastes bandwidth and time.
- Re-upload or lose transcripts whenever the app closes or you switch videos.

**What improves with VideoPlayer:**
- Playback, audio extraction, transcription, and storage live in one workflow: while watching a video, one tap extracts the audio, uploads it, requests a transcript, and saves the result on the device.
- `AudioExtractor` copies the already-compressed **AAC** (`audio/mp4a-latm`) audio frames directly into an `.m4a` container instead of decoding them into uncompressed `PCM`/`WAV`, keeping the extracted file small and fast even for long videos.
- Saving both the full transcript and `start`/`end` timestamped segments in **Room** keeps the spoken text on your phone so future features (like jumping to a timestamp or asking AI questions) do not have to re-transcribe the video.

---

## 3. Real-world applications

- **Students reviewing recorded lectures:** A student watching a downloaded class video taps **"Prepare video for AI"**, producing a locally stored transcript with timestamps ready for revision and follow-up Q&A.
- **Developers learning from conference talks or tutorials:** A developer watching a coding walkthrough on their phone extracts the compact `.m4a` audio quickly over Wi-Fi without uploading gigabytes of video pixels.
- **Self-learners studying long-form workshops:** Anyone watching long instructional videos gets timestamped text segments saved in Room (`video_player_database`), laying the foundation for searching or jumping to exact moments later.

---

## 4. Tools and why we use them

| Tool | What it is | Why used here | Alternative | Real-life comparison |
|---|---|---|---|---|
| **Kotlin** (`2.0.0`) | Modern programming language for Android | Concise syntax, null safety, and coroutines for background audio, network, and database work | Java (more boilerplate) | A well-organized toolbox where safety locks prevent common mistakes |
| **Jetpack Compose & Material 3** (BOM `2024.04.01`) | Declarative UI toolkit for Android | Builds screens (`HomeScreen`, `VideoScreen`, `ExoplayerUI`) directly in Kotlin with less code and automatic UI updates from state | XML Views (more files and manual view binding) | Describing what a room should look like and having it rearrange automatically when furniture changes |
| **Navigation Compose + Kotlinx Serialization** (`2.8.9` / `1.8.0`) | Screen-to-screen navigation with type-safe routes | Passes `ExoPlayer(videoUri)` safely between `VideoScreen` and `ExoplayerUI` without fragile string URLs | Raw string routes or Fragments | A labeled train ticket with checked fields instead of handwriting an address on paper |
| **Hilt** (`2.56.2`) | Dependency injection library | Automatically wires `Application`, `AudioExtractor`, `Retrofit`, `VideoDatabase`, and repositories into ViewModels (`@HiltViewModel`) | Manual factory classes (harder to maintain as screens grow) | A central supply manager delivering the exact tools each workstation asks for |
| **KSP** (`2.0.0-1.0.24`) | Kotlin Symbol Processing annotation processor | Generates Hilt and Room code faster at compile time than legacy `kapt` | `kotlin-kapt` (slower, being phased out for Kotlin 2.0+) | A modern CNC printer replacing a slow hand-tracing machine when building blueprints |
| **Android MediaStore** | System index of media files on the device | Lists local videos (`_ID`, `TITLE`, `DURATION`, `SIZE`, `RELATIVE_PATH`, etc.) without scanning every folder manually | Walking raw filesystem paths (breaks on modern Android scoped storage) | Asking the library's catalog desk for all video books instead of searching every shelf yourself |
| **Jetpack Media3 ExoPlayer** (`1.3.1`) | Google's official Android media playback engine | Plays local `content://` video URIs reliably with built-in player controls (`PlayerView`) and buffering/error callbacks | Android's basic `VideoView` (fewer controls and less extensible) | A commercial-grade Blu-ray player instead of a basic built-in TV slot |
| **Android `MediaExtractor` & `MediaMuxer`** | Low-level Android media APIs for reading tracks and writing containers | Reads the compressed AAC (`audio/mp4a-latm`) track and writes it straight to `.m4a`, avoiding huge uncompressed `PCM`/`WAV` files | FFmpeg (adds large native binaries) or decoding to `WAV` (huge file size) | Moving a chapter intact into a thinner binder instead of retyping every page on giant poster paper |
| **Retrofit & OkHttp** (`2.11.0` / `4.12.0`) | Type-safe HTTP client and networking engine | Uploads the `.m4a` file (`POST api/video/upload-audio`) and fetches the transcript (`POST api/video/transcribe/{filename}`) with Gson JSON parsing | `HttpURLConnection` (verbose manual multipart & JSON handling) | A courier service with pre-printed shipping labels and return receipts |
| **Room** (`2.8.4`) | Jetpack's SQLite object-mapping library | Persists full transcripts (`video_transcripts`) and timestamped segments (`transcript_segments`) on-device with compile-time checked SQL | Raw `SQLiteOpenHelper` (boilerplate cursors, no compile-time query checks) | A filing cabinet with labeled drawers and automatic index cards instead of loose paper stacks |
| **Kotlin Coroutines & `StateFlow`** | Asynchronous tasks and observable state streams | Keeps disk/media/network/database work off the UI thread (`Dispatchers.IO`, `viewModelScope`) and updates Compose smoothly | Callbacks or `AsyncTask` (deprecated, error-prone) | A kitchen order ticket system: cooks work in the back while the counter updates smoothly |

---

## 5. How it is structured

```mermaid
flowchart TD
    UI["UI Layer (Compose Screens & Navigation)<br/>MainActivity, HomeScreen, FolderScreen, VideoScreen, ExoplayerUI"]
    VM["Presentation Layer (Hilt ViewModels)<br/>VideoViewModel, VideoChatViewModel"]
    DOM["Domain Layer (Repository Interfaces)<br/>VideoPlayerRepo, AudioUploadRepo, TranscriptRepo"]
    DATA["Data Layer (Implementations & Processing)<br/>VideoPlayerRepoImpl, AudioExtractor, AudioUploadRepoImpl, TranscriptRepoImpl"]
    LOCAL["Local Storage (Room)<br/>VideoDatabase, TranscriptDao, VideoTranscriptEntity, TranscriptSegmentEntity"]
    EXT["Platform & External Systems<br/>Android MediaStore | MediaExtractor & MediaMuxer | Retrofit (upload + transcribe)"]
    DI["Dependency Injection (Hilt Modules)<br/>BaseApp, DataModule, NetworkModule, DatabaseModule"]

    UI --> VM
    VM --> DOM
    DOM --> DATA
    DATA --> LOCAL
    DATA --> EXT
    DI -. provides dependencies .-> VM
    DI -. provides dependencies .-> DATA
    DI -. provides dependencies .-> LOCAL
```

One line per part:
- **UI Layer (`ui/screens/`, `ui/navigation/`, `MainActivity.kt`):** Draws the tabs, video cards, and ExoPlayer view, and forwards user taps to ViewModels.
- **Presentation Layer (`ui/ViewModel/`):** Holds screen state (`StateFlow`) that survives configuration changes and orchestrates extraction, upload, transcription, and database saves in `viewModelScope`.
- **Domain Layer (`domain/`):** Defines clean interfaces (`VideoPlayerRepo`, `AudioUploadRepo`, `TranscriptRepo`) describing *what* operations exist, separate from *how* they are implemented.
- **Data Layer (`data/`):** Implements video querying (`VideoPlayerRepoImpl`), `.m4a` extraction (`AudioExtractor`), HTTP upload & transcription (`AudioUploadRepoImpl` + `VideoChatApi`), and local transcript persistence (`TranscriptRepoImpl`).
- **Local Database (`data/local/`):** Defines Room entities (`VideoTranscriptEntity`, `TranscriptSegmentEntity`), SQL queries (`TranscriptDao`), and the database class (`VideoDatabase`).
- **Dependency Injection (`BaseApp.kt`, `data/di/`):** Tells Hilt how to create singletons and repositories (`DataModule`, `NetworkModule`, `DatabaseModule`) and inject them where needed.

---

## 6. How data flows

Let's trace what happens from the moment a user taps **"Prepare video for AI"** on the player screen until the transcript is saved on-device:

1. **User tap (`ExoplayerUI.kt`):** The user taps the `"Prepare video for AI"` button, which calls `chatViewModel.extractAudio(videoUri.toUri())`.
2. **State switches to loading (`VideoChatViewModel.kt`):** Inside `viewModelScope.launch`, `_isExtracting.value` is set to `true` and `_error.value` is cleared to `null`. Compose sees `isExtracting == true` and shows a `CircularProgressIndicator` and `"Extracting audio..."`.
3. **Track discovery & copy (`AudioExtractor.kt`):** Switching to `Dispatchers.IO`, `MediaExtractor` opens `videoUri`, scans tracks for `"audio/mp4a-latm"` (AAC), and `MediaMuxer` copies the compressed audio samples into `context.cacheDir/extracted_audio_<timestamp>.m4a`.
4. **Local file state & upload (`VideoChatViewModel.kt` & `AudioUploadRepoImpl.kt`):** Once `extractToM4a` returns the `File`, `_audioFile.value = file` is emitted. `audioUploadRepo.uploadAudio(file)` wraps the `.m4a` file in a `MultipartBody.Part` (`"audio/mp4"`, field `"file"`) and sends `POST api/video/upload-audio`, returning `AudioUploadResponse` (`message`, `filename`, `size_bytes`).
5. **Trigger transcription (`VideoChatViewModel.kt` & `VideoChatApi.kt`):** `extractAudio` calls `transcribeAudio(filename = response.filename, videoUri = videoUri.toString())` (which launches its own coroutine on `viewModelScope`, while `extractAudio`'s `finally` sets `_isExtracting.value = false`). `audioUploadRepo.transcribeAudio(filename)` sends `POST api/video/transcribe/{filename}` and receives `TranscriptionResponse` (`language`, `message`, `segments`, `transcript`).
6. **Persist to Room (`TranscriptRepoImpl.kt` & `TranscriptDao.kt`):** `transcriptRepo.saveTranscript(videoUri, response)` converts the response into a `VideoTranscriptEntity` and a list of `TranscriptSegmentEntity` rows, upserts the parent transcript, clears any previous segments for that `videoUri` (`deleteSegments`), and inserts the new segments (`insertSegments`).
7. **Verification readback (`VideoChatViewModel.kt`):** `transcribeAudio` reads back `transcriptRepo.getTranscript(videoUri)` and `transcriptRepo.getSegments(videoUri)` and logs the transcript, language, segment count, and each `start - end: text` line under `Log.d("ROOM_TEST", ...)`. If any step throws an exception, `_error.value` is updated so `ExoplayerUI` displays the error message.

---

## 7. Build it step by step

Follow these steps in order so you can run a working app early and add capabilities chunk by chunk.

### Step 1: Project setup, permissions, and Hilt entry point

- **Goal:** Configure dependencies (including KSP, Hilt, Media3, Retrofit, and Room), permissions, and Hilt so the app compiles and launches.
- **What to do:**
  1. Create an Android project with Jetpack Compose (`minSdk = 24`, `targetSdk = 35`, `compileSdk = 35`), AGP `9.2.0` (with Gradle `9.4.1`), and Kotlin `2.0.0`.
  2. Because AGP `9.2.0` is paired with Kotlin Gradle plugin `2.0.0`, keep `android.builtInKotlin=false` and `android.newDsl=false` in `gradle.properties`.
  3. Add **KSP** (`2.0.0-1.0.24`), **Hilt** (`2.56.2`), Navigation Compose, Kotlinx Serialization, Media3 ExoPlayer (`media3-exoplayer`, `media3-exoplayer-dash`, `media3-ui`), Retrofit/OkHttp (`retrofit`, `converter-gson`, `okhttp`), and **Room** (`2.8.4`: `room-runtime`, `room-ktx`, `room-compiler` via `ksp`) to `gradle/libs.versions.toml` and `app/build.gradle.kts`.
  4. Declare `READ_MEDIA_VIDEO` and `INTERNET` permissions and register `BaseApp` in `AndroidManifest.xml`.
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

- **Why:** `READ_MEDIA_VIDEO` lets Android 13+ apps read local videos; `INTERNET` enables uploading extracted audio and fetching transcripts; `usesCleartextTraffic="true"` allows HTTP calls to a local development server (switch to HTTPS for production); `@HiltAndroidApp` initializes Hilt's dependency graph at startup; KSP replaces `kapt` for faster Hilt and Room code generation.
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

### Step 6: Upload audio and fetch the transcript from the AI backend

- **Goal:** Send the extracted `.m4a` file to your backend API using Retrofit, then request the speech-to-text transcript for that uploaded filename.
- **What to do:**
  1. Define `AudioUploadResponse`, `TranscriptionResponse`, `Segment`, and `VideoChatApi` (`POST api/video/upload-audio` and `POST api/video/transcribe/{filename}`).
  2. Implement `AudioUploadRepoImpl` to wrap the `.m4a` `File` as `"audio/mp4"` multipart form data (`name = "file"`) and call both endpoints with HTTP status checks.
  3. Configure `NetworkModule` with your backend base URL (replace `YOUR_SERVER_IP` with your machine's IP/domain).
- **Key code (`NetworkModule.kt`, `VideoChatApi.kt`, `TranscriptionResponse.kt`):**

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

@POST("api/video/transcribe/{filename}")
suspend fun transcribeAudio(@Path("filename") filename: String): Response<TranscriptionResponse>
```

```kotlin
// data/remote/model/TranscriptionResponse.kt & Segment.kt
data class TranscriptionResponse(
    val language: String,
    val message: String,
    val segments: List<Segment>,
    val transcript: String
)
data class Segment(val end: Double, val start: Double, val text: String)
```

- **Why:** Splitting upload and transcription into separate API methods keeps each network step focused and matches the backend pipeline (upload first, then transcribe by returned `filename`).
- **How to check it works:** Run your backend server listening on both endpoints, tap **"Prepare video for AI"**, and watch Logcat (`Response` and `VideoChatViewModel`) for the upload confirmation and JSON `TranscriptionResponse`.

---

### Step 7: Persist transcripts and timestamped segments locally with Room

- **Goal:** Save the backend's transcript and timestamped segments in a local SQLite database so they stay available offline on the device.
- **What to do:**
  1. Define two Room entities in `data/local/entity.kt`: `VideoTranscriptEntity` (`video_transcripts`, keyed by `videoUri`) and `TranscriptSegmentEntity` (`transcript_segments`, linked by a `CASCADE` foreign key on `videoUri` with an `Index`).
  2. Create `TranscriptDao` (`data/local/dao/TranscriptDao.kt`) with `@Upsert`, `@Insert`, and `@Query` methods for reading and deleting transcripts and segments.
  3. Create `VideoDatabase` (`data/local/VideoDatabase.kt`) and provide `VideoDatabase`, `TranscriptDao`, and `TranscriptRepo` as singletons in `DatabaseModule`.
  4. Implement `TranscriptRepoImpl` (`data/TranscriptRepoImpl.kt`) to map `TranscriptionResponse` into entities, upsert the transcript, clear old segments for that `videoUri`, and insert the new segments.
  5. Inject `TranscriptRepo` into `VideoChatViewModel` and call `saveTranscript` after `transcribeAudio` succeeds.
- **Key code (`entity.kt`, `TranscriptDao.kt`, `TranscriptRepoImpl.kt`, `VideoChatViewModel.kt`):**

```kotlin
// data/local/entity.kt
@Entity(tableName = "video_transcripts")
data class VideoTranscriptEntity(
    @PrimaryKey val videoUri: String,
    val transcript: String,
    val language: String?,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transcript_segments",
    foreignKeys = [ForeignKey(
        entity = VideoTranscriptEntity::class,
        parentColumns = ["videoUri"],
        childColumns = ["videoUri"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("videoUri")]
)
data class TranscriptSegmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoUri: String, val start: Double, val end: Double, val text: String
)
```

```kotlin
// data/TranscriptRepoImpl.kt
transcriptDao.upsertTranscript(transcriptEntity)
transcriptDao.deleteSegments(videoUri)
if (segmentEntities.isNotEmpty()) {
    transcriptDao.insertSegments(segmentEntities)
}
```

```kotlin
// ui/ViewModel/VideoChatViewModel.kt
val response = audioUploadRepo.transcribeAudio(filename)
transcriptRepo.saveTranscript(videoUri = videoUri, response = response)
val savedTranscript = transcriptRepo.getTranscript(videoUri)
val savedSegments = transcriptRepo.getSegments(videoUri)
```

- **Why:** Storing `VideoTranscriptEntity` separately from `TranscriptSegmentEntity` avoids duplicating the full transcript text on every segment row, while `ORDER BY start ASC` lets future UI screens render timed captions or jump straight to a spoken moment. Calling `deleteSegments(videoUri)` before `insertSegments` prevents duplicate segment rows if the same video is re-transcribed (likely reason: `@Upsert` updates the parent row in place without firing `CASCADE` delete).
- **How to check it works:** Tap **"Prepare video for AI"** on a video while connected to the backend, then filter Logcat by `ROOM_TEST`; you should see the saved transcript, detected language, total segment count, and each `start - end: text` line read back from Room.

---

## 8. Run it

### Requirements
- **Android Studio** (or Android SDK 35 + Java 11+ JDK; Gradle wrapper `9.4.1`, AGP `9.2.0`).
- **Android device or emulator** running **Android 7.0 (API 24) or higher** (Android 13+ / API 33+ matches `READ_MEDIA_VIDEO`).
- **Companion backend server** exposing `POST /api/video/upload-audio` and `POST /api/video/transcribe/{filename}` (optional for local playback, required for upload and transcription).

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

> **Verification note:** In the environment where this guide was updated, no Java Runtime (`JAVA_HOME`) was configured on the shell `PATH` and Gradle had no network access inside the sandbox, so `assembleDebug`, `testDebugUnitTest`, and `connectedDebugAndroidTest` were not executed from this session.

---

## 9. Problems and fixes

| Symptom | Cause | Fix |
|---|---|---|
| Extracted audio file becomes huge for longer videos | Converting video audio to uncompressed `PCM`/`WAV` stores raw samples instead of compressed frames | Use `MediaExtractor` + `MediaMuxer` in `AudioExtractor` to copy the already-compressed AAC (`audio/mp4a-latm`) track directly into `.m4a` |
| `IllegalStateException: AAC audio track not found in this video` | The video uses a non-AAC audio codec (e.g., MP3, Opus, or AC-3) or has no audio track | Current design expects `"audio/mp4a-latm"`; future improvement is transcoding unsupported codecs or handling silent videos gracefully |
| Empty video list on Android 13+ | `READ_MEDIA_VIDEO` is declared in `AndroidManifest.xml`, but Android requires runtime permission approval from the user | Grant video media permission in system settings or add an in-app runtime permission launcher (`ActivityResultContracts.RequestPermission`) |
| Network upload fails to local `http://` server | Android blocks unencrypted HTTP by default on modern API levels | `android:usesCleartextTraffic="true"` is enabled in `AndroidManifest.xml` for local development; switch to `https://` for production |
| Re-transcribing a video would duplicate timestamped segments | `@Upsert` updates `video_transcripts` without deleting child rows in `transcript_segments` | `TranscriptRepoImpl.saveTranscript` calls `transcriptDao.deleteSegments(videoUri)` before `insertSegments(segmentEntities)` |
| AGP `9.2.0` fails with Kotlin `2.0.0` / legacy DSL or slow `kapt` annotation processing | AGP 9 defaults to built-in Kotlin and new DSL, while `kapt` lags behind Kotlin 2.0 | Replace `kotlin-kapt` with **KSP** (`2.0.0-1.0.24`) for Hilt & Room, and set `android.builtInKotlin=false` and `android.newDsl=false` in `gradle.properties` |

---

## 10. Limits and next improvements

Current limits observed in the codebase:
- **Transcript & AI chat UI not yet on screen:** `VideoChatViewModel` fetches `TranscriptionResponse`, saves it to Room, and logs the readback under `ROOM_TEST`, rather than displaying the transcript, clickable timestamp segments, or a Q&A chat panel in `ExoplayerUI`.
- **Separate coroutine for transcription:** `extractAudio` starts `transcribeAudio(...)` in a new `viewModelScope.launch` coroutine and clears `isExtracting` in its `finally` block right away, so there is no dedicated loading indicator while transcription and Room saving are still running.
- **Non-atomic save sequence:** `TranscriptRepoImpl.saveTranscript` executes `upsertTranscript`, `deleteSegments`, and `insertSegments` as three separate calls without Room's `@Transaction` annotation.
- **No cache check before re-uploading:** Tapping **"Prepare video for AI"** always extracts and uploads again rather than checking `transcriptRepo.getTranscript(videoUri)` first.
- **Runtime permission UI:** `VideoScreen` calls `loadAllVideos()` directly without prompting the user for `READ_MEDIA_VIDEO` (or `READ_EXTERNAL_STORAGE` on Android 12 and below).
- **Folders tab placeholder & raw metadata:** `FolderScreen.kt` renders only `Text("Folder")` even though `VideoPlayerRepoImpl.getVideosByFolder(...)` exists, and `VideoScreen` prints raw metadata strings (with `duration` currently commented out).
- **AAC-only extraction & cache growth:** `AudioExtractor` only extracts `"audio/mp4a-latm"` tracks and does not clean up old `.m4a` files in `cacheDir` after upload.
- **Unused helper & minimal tests:** `safeApiCall`/`ApiResponse` in `ApiResponse.kt` is ready but unused by `AudioUploadRepoImpl`, and `ExampleUnitTest` only contains the default `2 + 2` template test.

Next logical improvements:
1. Observe saved `VideoTranscriptEntity` and `TranscriptSegmentEntity` rows in `ExoplayerUI` (showing full text, timestamp chips that seek `exoPlayer.seekTo(...)`, and a Q&A chat UI).
2. Check `transcriptRepo.getTranscript(videoUri)` before extracting/uploading so already-transcribed videos load instantly offline.
3. Track `isTranscribing` state in `VideoChatViewModel` (or run extraction, upload, transcription, and Room save sequentially in one coroutine) and wrap `saveTranscript` in `@Transaction`.
4. Add runtime permission handling (`READ_MEDIA_VIDEO` on API 33+, `READ_EXTERNAL_STORAGE` on API 24–32) and connect `FolderScreen` to `getVideosByFolder(...)`.
5. Delete cached `.m4a` files after upload succeeds (or fails) and add unit tests for `TranscriptRepoImpl`, `AudioUploadRepoImpl`, and `VideoChatViewModel`.

---

## 11. Glossary

- **AAC (`audio/mp4a-latm`):** Advanced Audio Coding, a widely used compressed audio format that keeps speech and music small without noticeable quality loss.
- **APK:** Android Package, the installable file built from your Android app code and resources.
- **Compose (`Jetpack Compose`):** Android's modern toolkit for building UI with Kotlin functions (`@Composable`) instead of XML layout files.
- **Coroutine / `Dispatchers.IO`:** Lightweight Kotlin background task mechanism; `Dispatchers.IO` runs file, database, and network operations without freezing the screen.
- **DAO (Data Access Object):** A Room interface (`TranscriptDao`) containing the SQL queries and insert/update/delete methods for a database table.
- **Dependency Injection (Hilt):** A pattern and library that automatically creates and supplies shared objects (like repositories, Retrofit, and Room databases) to ViewModels.
- **Entity:** A Kotlin data class annotated with `@Entity` (`VideoTranscriptEntity`, `TranscriptSegmentEntity`) that defines the columns of a Room database table.
- **ExoPlayer (`Media3`):** Google's extensible media playback library for playing audio and video in Android apps.
- **Foreign Key (`CASCADE`):** A database link connecting child rows (`transcript_segments.videoUri`) to a parent row (`video_transcripts.videoUri`) so deleting the parent automatically deletes all its segments.
- **KSP (Kotlin Symbol Processing):** A compiler plugin that reads annotations like `@Entity`, `@Dao`, and `@HiltViewModel` to generate boilerplate code quickly at build time.
- **`M4A` (`MPEG-4 Audio`):** An audio-only container format commonly used to hold compressed AAC audio.
- **`MediaExtractor`:** An Android class that reads media files and separates video and audio tracks into raw compressed packets.
- **`MediaMuxer`:** An Android class that packages elementary audio/video tracks into an output container such as `.mp4` or `.m4a`.
- **`MediaStore`:** Android's built-in database of photos, videos, and audio stored on the device.
- **Multipart Upload (`MultipartBody.Part`):** An HTTP POST format used to upload binary files (like `.m4a` audio) alongside form fields.
- **`PCM` / `WAV`:** Uncompressed raw audio formats whose file sizes grow very large compared to compressed AAC.
- **Retrofit:** An Android/Java library that turns HTTP API endpoints into regular Kotlin interface methods.
- **Room:** Jetpack's local SQLite database library that maps Kotlin objects to tables and checks SQL queries at compile time.
- **`StateFlow`:** A reactive Kotlin data holder that notifies the UI whenever its stored value changes.
- **Timestamped Segment:** A short chunk of a transcript (`Segment` / `TranscriptSegmentEntity`) paired with `start` and `end` times in seconds.
- **Upsert:** A database operation (`@Upsert`) that inserts a new row if it does not exist or updates the existing row if the primary key (`videoUri`) matches.
- **`ViewModel`:** An Android architecture component that holds screen state and survives screen rotations or configuration changes.
