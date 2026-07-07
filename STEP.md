# Step 07 — From LiveData to Flow (bonus)

> ✋ **Read this before you open the IDE.** Do section 1 on paper first.

**Start from:** `step-06-search`  ·  **Goal of this step:** swap **LiveData** for
**Kotlin Flow / StateFlow** in the data layers — same app, more powerful stream
tools. This is how most modern codebases are written, and it's what the reference
solution (`main`) uses.

> This session is **optional / advanced**. The app was already complete at
> Session 6. Nothing the user sees changes here — it's a refactor of *how* data
> flows.

---

## 1. Design first — no IDE yet ✋

Answer on paper:

1. **What changes, what doesn't?** In a LiveData→Flow migration, which files are
   touched — and which stay exactly the same? (Hint: the `@Entity`, the
   `Database`, the `Adapter`, `NoteRow` don't care how data reaches them.) Why?
2. **Translate the concepts.** Fill in the right-hand column:

   | LiveData (Session 6) | Flow (this session) |
   |----------------------|---------------------|
   | `LiveData<List<Note>>` (DAO) | `______` |
   | `MutableLiveData` (query) | `______` |
   | `switchMap { … }` | `______` |
   | `.observe(owner) { … }` | `______` (inside `repeatOnLifecycle`) |

3. **Why `repeatOnLifecycle(STARTED)`?** LiveData stopped delivering when the UI
   went to the background *for free*. A plain `lifecycleScope.launch { collect }`
   does **not**. What does `repeatOnLifecycle` restore, and why does it matter?
4. **What does `stateIn(...WhileSubscribed(5000))` do?** Why turn the cold Flow
   into a hot `StateFlow`, and why keep it alive 5 seconds after the last
   collector? (Think: what happens during a screen rotation?)
5. **The payoff — debounce.** With Flow, "wait 300 ms after the user stops
   typing" is one operator. Where would `.debounce(300)` go in the `rows` chain?

## 2. Design checklist — tick before coding

- [ ] I can list which layers change (DAO, Repository, ViewModel, Activity) and which don't.
- [ ] I can map `LiveData`/`switchMap`/`observe` to `Flow`/`flatMapLatest`/`collect`.
- [ ] I can explain `repeatOnLifecycle` and `stateIn(WhileSubscribed)`.
- [ ] I can point to exactly where `.debounce(300)` would go.

## 3. Now build it (open the guide: Session 7)

| File | Change |
|------|--------|
| `NoteDao.kt` | reads return `Flow<List<Note>>` (was `LiveData`) |
| `NoteRepository.kt` | `allNotes` / `search` are `Flow` |
| `NoteViewModel.kt` | `MutableStateFlow` query; `rows` via `flatMapLatest` + `stateIn`; `StateFlow` |
| `MainActivity.kt` | `collect` inside `lifecycleScope.launch { repeatOnLifecycle(STARTED) { … } }` |

> **Stretch:** add `.debounce(300)` before `flatMapLatest` and confirm search
> fires only after you pause typing. (One line — that's the point of Flow. The
> reference leaves it off so behaviour matches Session 6.)

## 4. Verify (run it)

- The app behaves **exactly** like Session 6: grouped list, pin, edit, delete,
  empty state, live search. Rotation still preserves everything.
- The difference is entirely under the hood — the data now travels on Flows.

## 5. Save your work

```bash
git add .
git commit -m "Session 7 (bonus): migrate LiveData -> Flow / StateFlow"
git push
```

## 6. Self-check against the reference

```bash
git diff step-07-flow      # vs the solution for this step
git diff main              # vs the full reference app — only comments should differ
```

🎉 **You've built the whole app**, from a static list to a Flow-powered,
Room-backed, MVVM notes app — one deliberate step at a time.
