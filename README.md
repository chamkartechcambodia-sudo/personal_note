# Personal Notes — a build-it-in-steps Android project

A small **notes app** built the way real apps are built — but sliced into
sessions, so you add one idea at a time instead of dropping a finished project on
your head.

This repo is **two things at once**:

- **`main`** — the complete **reference solution** (Room + MVVM + Flow).
- **`step-00` … `step-07`** — one branch per session. Each branch is the *finished
  state* of that session and ships with a **`STEP.md`** worksheet that makes you
  design on paper **before** you touch the IDE.

---

## The app

A personal notes app that runs 100% offline:

- A list of notes, grouped into **Pinned** and **All notes** sections
- **Create / edit** notes on a second screen
- **Pin** (long-press a note) and **delete** (with a confirmation dialog)
- **Search** by title *and* content, live as you type
- A friendly **empty state** ("No notes yet" / "No notes found")
- Notes **survive app restarts** (Room) and screen rotation

**Stack:** Kotlin · Room · MVVM (Repository → ViewModel → Factory) · ViewBinding ·
RecyclerView + `ListAdapter`/DiffUtil · Material 3. Reactive data starts as
**LiveData** and is migrated to **Flow/StateFlow** in the final (bonus) session.
`minSdk 24`, AGP 9 / Gradle 9.2, KSP for Room.

---

## The learning path

Work through the branches in order. Each one starts where the previous ended.

| Branch | Session | You build | Key idea |
|--------|:------:|-----------|----------|
| `step-00-scaffold` | — | Empty project skeleton | the starting point |
| `step-01-ui` | 1 | Static list + `+` button, all logic in the Activity | "God Activity" (feel the pain) |
| `step-02-room` | 2 | `@Entity` + DAO + Database | notes persist across restarts |
| `step-03-mvvm` | 3 | Repository + ViewModel + Factory | get the data code **out** of the Activity |
| `step-04-list` | 4 | Pinned/All sections, timestamps, DiffUtil | one list, two row types (`sealed`) |
| `step-05-crud` | 5 | Editor screen: create / edit / **pin** / **delete** | a second screen + a dialog |
| `step-06-search` | 6 | Empty state + live search | `switchMap` swaps the data source |
| `step-07-flow` | Bonus | Migrate **LiveData → Flow/StateFlow** | why the pros reach for Flow |

**Sessions 1–6 = a complete app.** Session 7 is an optional refactor that changes
*how* data flows, not *what* the app does — it converges to `main`.

---

## How the architecture grows

By the end, data flows through clean layers. Requests go **down**; data comes back **up**:

```
   ┌───────────────────────────────────────────────┐
   │  MainActivity · EditActivity · NoteAdapter      │  UI: renders state, sends events
   ├───────────────────────────────────────────────┤
   │  NoteViewModel   (+ NoteViewModelFactory)       │  holds UI state, groups rows
   ├───────────────────────────────────────────────┤
   │  NoteRepository                                 │  the single source of truth
   ├───────────────────────────────────────────────┤
   │  NoteDao                                        │  queries  (LiveData → Flow)
   ├───────────────────────────────────────────────┤
   │  Room:  NoteDatabase · Note @Entity             │  on-device SQLite storage
   └───────────────────────────────────────────────┘
              ▲  data flows up        calls go down  ▼
```

Each session adds one layer or capability:

```
 S1  Activity + Adapter                      (data hard-coded in the Activity)
 S2  + Room (Entity, DAO, Database)          (real storage; LiveData reads)
 S3  + Repository + ViewModel + Factory      (Activity stops touching the DB)
 S4  + NoteRow + DiffUtil + TimeFormat       (grouped, animated, formatted list)
 S5  + EditActivity + pin/delete             (full create/edit/pin/delete)
 S6  + search + empty state                  (switchMap, SearchView)
 S7  LiveData  ─────────────►  Flow/StateFlow (flatMapLatest, stateIn, collect)
```

---

## How to use this repo (students)

1. **Read this page**, then start the first session:
   ```bash
   git checkout step-01-ui
   ```
2. Open **`STEP.md`** and do **section 1 ("Design first")** on paper. No IDE yet.
   Thinking on paper first is what stops you drowning in compiler errors later.
3. Build it, run it, and go through the **Verify** checklist in `STEP.md`.
4. **Self-check** against the reference solution for that session:
   ```bash
   git diff step-02-room     # your work vs. the step-02 solution
   ```
   Small differences are fine — what matters is the same structure and that it runs.
5. Move to the next session (`git checkout step-03-mvvm`) and repeat.

> ### ✋ Think before you code
> Every branch's `STEP.md` opens with design questions to answer **on paper**:
> what data, which layers, what breaks, what the flow looks like. Coding starts
> only after those are answered. This is the whole point of the course.

---

## Build & run

- **Android Studio:** open the project and press **Run** (uses the Gradle wrapper).
- **Command line:**
  ```bash
  ./gradlew :app:assembleDebug      # build the debug APK
  ./gradlew installDebug            # install on a connected device/emulator
  ```
- Needs a JDK **17+** (for AGP 9). Everything else comes from the Gradle wrapper.

The Gradle setup is **identical on every branch** and already includes every
dependency (Room, KSP, coroutines, lifecycle). You never edit Gradle during the
course — you only write Kotlin, layouts, and menus.

---

## Handy git commands

```bash
git branch                          # list all the step branches
git checkout step-05-crud           # jump to a session's finished state
git diff step-03-mvvm step-04-list  # see exactly what one session adds
git checkout main                   # the complete reference app
```

---

### For the instructor

- Each `step-*` branch is build-verified (`./gradlew :app:assembleDebug`).
- Resources (`res/values`, `drawable`, `mipmap`) are **fixed assets** shared by
  every branch; only Kotlin / layout / menu / manifest evolve session to session.
- Reactive style is **LiveData through Session 6**, migrated to **Flow** in the
  bonus Session 7 — so Flow is taught *after* students are comfortable, not upfront.
- `debounce(300ms)` and `COLLATE NOCASE` are left as **optional stretch exercises**
  in the Session 6/7 worksheets (the reference doesn't hard-code them).
