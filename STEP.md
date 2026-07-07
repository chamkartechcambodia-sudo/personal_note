# Step 01 — Static UI & the "God Activity"

> ✋ **Read this before you open the IDE.** Do section 1 on paper. Only start
> coding once you've answered the design questions — thinking on paper first is
> what stops you drowning in compiler errors later.

**Start from:** `step-00-scaffold`  ·  **Goal of this step:** a scrolling list of
notes + a `+` button, with everything crammed into `MainActivity` (on purpose).

---

## 1. Design first — no IDE yet ✋

Answer these on paper. Don't write Kotlin, just decide:

1. **The data.** A note needs to hold some information. Which fields? What Kotlin
   type is each one? Which field identifies a note uniquely?
2. **The adapter.** A `RecyclerView.Adapter` makes you override three methods.
   Write just their **signatures** (name + parameters + return type, no body):
   - one that creates an empty row …
   - one that fills a row with data …
   - one that reports how many items there are …
3. **Where does the list live** in this step? Given that answer, **what breaks
   when the screen rotates**, and why?
4. **The + button.** List the steps, in order, that make a new note appear on
   screen after a tap.

Then sketch the data flow with arrows:

```
  the list of notes  ──►  ??????  ──►  rows on screen
```

## 2. Design checklist — tick before coding

- [ ] I can list `Note`'s fields and the type of each.
- [ ] I wrote the 3 adapter method signatures from memory.
- [ ] I can say, in one sentence, why rotating the screen loses the new notes.
- [ ] I know which file each piece of code goes in (see below).

## 3. Now build it (open the guide: Session 1)

Files you create / edit in this step:

| File | Role |
|------|------|
| `Note.kt` | the data class (one note) |
| `res/layout/item_note.xml` | how ONE row looks |
| `res/layout/activity_main.xml` | the screen: `RecyclerView` + `FloatingActionButton` |
| `NoteAdapter.kt` | turns a `Note` into a filled row |
| `MainActivity.kt` | holds the data + wires it up (the "God Activity") |

## 4. Verify (run it)

- The app shows the three starter notes.
- Tapping `+` adds a new note to the list.
- **Rotate the screen** → every note you added disappears. That bug is the
  whole point — we fix it in Session 3 with a `ViewModel`.

## 5. Save your work

```bash
git add .
git commit -m "Session 1: static UI + God Activity"
git push
```

## 6. Self-check against the reference

You did this step on your own branch (started from `step-00-scaffold`). Compare
your result with the reference solution for this step:

```bash
git diff step-01-ui        # differences between your code and the solution
```

Small differences are fine — what matters is the same structure and that it runs.

---
**Next:** `step-02-room` — move the data out of the Activity into a real database.
