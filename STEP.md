# Step 03 — Clean architecture (Repository + ViewModel)

> ✋ **Read this before you open the IDE.** Do section 1 on paper first.

**Start from:** `step-02-room`  ·  **Goal of this step:** move all the database
code **out** of the Activity. The app behaves *exactly* the same — but the code
is now split into layers you can test and reuse. This is a **refactor**: same
behaviour, better structure.

---

## 1. Design first — no IDE yet ✋

Answer on paper:

1. **Three new jobs.** We add a **Repository**, a **ViewModel**, and a
   **Factory**. In one line each: what is each one responsible for?
2. **Why a Factory at all?** Our `NoteViewModel` needs a `NoteRepository` in its
   constructor. Why can't the system just build the ViewModel for us the normal
   way — what does the Factory solve?
3. **Draw the layers** and the direction data flows:

```
  Activity  ──►  ViewModel  ──►  Repository  ──►  DAO  ──►  Room
```

   Which arrows are "asks for data / calls a function", and which way does the
   **data** actually travel back?
4. **The rule.** After this step, `MainActivity` is allowed to reference only
   **one** of these classes. Which one? Which classes must now *disappear* from
   the Activity?

## 2. Design checklist — tick before coding

- [ ] I can state the job of Repository vs ViewModel vs Factory.
- [ ] I can explain why a ViewModel with a constructor argument needs a Factory.
- [ ] I know `MainActivity` should mention **only** `NoteViewModel` (no `NoteDatabase`/`NoteDao`).
- [ ] I understand this step changes **no** visible behaviour — that's expected.

## 3. Now build it (open the guide: Session 3)

| File | Change |
|------|--------|
| `NoteRepository.kt` | **new** — wraps the DAO; exposes `allNotes` + `insert/update/delete` |
| `NoteViewModel.kt` | **new** — exposes `notes: LiveData<…>` + `addNote(...)`; writes in `viewModelScope` |
| `NoteViewModelFactory.kt` | **new** — builds the ViewModel with its Repository |
| `MainActivity.kt` | delete all DB code; get the ViewModel via `by viewModels { … }`; observe `viewModel.notes` |

## 4. Verify (run it)

- The app does **exactly** what it did in Session 2: tap `+` adds a note, notes
  persist across a restart. Nothing on screen changed.
- Open `MainActivity` and confirm: **no** `NoteDatabase` / `NoteDao` reference
  anywhere except inside the `by viewModels { … }` assembly block.
- The win is invisible from the outside but real: the data logic is now testable
  and lives in one place.

## 5. Save your work

```bash
git add .
git commit -m "Session 3: Repository + ViewModel + Factory"
git push
```

## 6. Self-check against the reference

```bash
git diff step-03-mvvm
```

---
**Next:** `step-04-list` — make the list look like the prototype: **Pinned / All
notes** sections, relative timestamps, and DiffUtil.
