# MIKASA GPT V1

Independent, offline-first Android assistant with its own BrainCore engine.
Package `com.sirdeku.mikasa` · Kotlin · Jetpack Compose · minSdk 24 · targetSdk 31.

## What works in this build

- **BrainCore pipeline** (11 stages, traced in the Brain screen): intent detection,
  context retrieval, memory retrieval, planning, model routing, permission check,
  execution, verification, response.
- **Deterministic mode** with no model and no network: notes, tasks, memory, search,
  time, settings, conversation history.
- **Memory with approval**: memories are proposed, not stored silently; approve,
  edit or delete them in the Memory screen. Every edit bumps the version.
- **Tool registry**: five real tools (`note.create`, `task.create`, `memory.propose`,
  `search.local`, `time.now`), each with schema, permission, handler and audit record.
- **Room persistence** for conversations, messages, memories, tasks, notes, projects,
  tool audit, file index, models and integrations.
- **Privacy**: cloud mode is off and not implemented, so nothing leaves the device.
- **Voice**: device speech recogniser in, TextToSpeech out.

## What does not exist yet (stated honestly in the app)

- No local model runtime is bundled. Model Manager reports the device's RAM and free
  storage and says plainly that no model is installed; MIKASA never fakes an answer.
- No cloud provider module.
- File indexing, OCR and the channel/creator/business/education expansion modules are
  scaffolded at the data level only, and the Files screen says so.

## Build

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

CI: `.github/workflows/build.yml` runs unit tests then assembles the debug APK and
uploads it as the artifact `app-apk`.

## Layout

```
app/src/main/java/com/sirdeku/mikasa/
  braincore/          BrainCore, engines, tools, inference contract
  data/db             Room entities, DAOs, database
  data/repo           repositories
  data/prefs          DataStore settings
  ui/                 theme, components, screens, navigation
  di/                 service locator
```

BrainCore has no Compose dependency and is unit-tested on the JVM
(`app/src/test/java/com/sirdeku/mikasa/braincore/BrainCoreTest.kt`).
