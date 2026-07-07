# Step 02 — A real database (Room)

> ✋ **Read this before you open the IDE.** Do section 1 on paper first.

**Start from:** `step-01-ui`  ·  **Goal of this step:** the notes live in a Room
database, so they survive **closing and reopening the app**. The Activity still
talks to the database directly (we clean that up next session).

---

## 1. Design first — no IDE yet ✋

Answer on paper:

1. **The table.** Room turns your `Note` class into a database table. Which
   annotation marks the class as a table? Which marks the primary key? Why ask
   Room to **auto-generate** the id instead of setting it yourself?
2. **The three Room pieces.** Room needs an **Entity**, a **DAO**, and a
   **Database**. In one line each, what is each one responsible for?
3. **Reads vs writes.** In the DAO, the "get all notes" method returns
   `LiveData<List<Note>>`, but insert/update/delete are `suspend fun`. Why the
   difference? (Hint: which one keeps giving you values over time, and which one
   happens once?)
4. **The data flow.** Fill the arrows for what happens after the `+` tap:

```
  tap +  ──►  dao.insert(note)  ──►  ??????  ──►  the list updates
```

   Why does the Activity **not** need to add the note to the adapter itself?

## 2. Design checklist — tick before coding

- [ ] I can name the Room annotations I'll use (`@Entity`, `@PrimaryKey`, `@Dao`, `@Database`, `@Insert`…).
- [ ] I can explain why reads are `LiveData` and writes are `suspend`.
- [ ] I can draw the insert → LiveData → observer → adapter loop from memory.
- [ ] I know why we keep a **single** database instance (a singleton).

## 3. Now build it (open the guide: Session 2)

| File | Change |
|------|--------|
| `Note.kt` | add `@Entity` / `@PrimaryKey(autoGenerate=true)`; add `createdAt` |
| `NoteDao.kt` | **new** — `observeAll(): LiveData<List<Note>>` + `suspend` insert/update/delete |
| `NoteDatabase.kt` | **new** — the `@Database` singleton |
| `MainActivity.kt` | drop the in-memory list; observe `dao.observeAll()`; insert in a coroutine |

> Gradle already has the Room + coroutine dependencies wired up — you only write
> Kotlin this session.

## 4. Verify (run it)

- Tap `+` a few times → notes appear.
- **Fully close the app** (swipe it away) and reopen → **your notes are still
  there.** That persistence is the whole point of Session 2.
- **Bonus — rotate the screen:** the notes stay too. Why? Because they now live
  in the database, not in the Activity. (So what's left for a `ViewModel` to do?
  That's Session 3 — it's about *clean architecture*, not just persistence.)

## 5. Save your work

```bash
git add .
git commit -m "Session 2: Room database (Entity + DAO + Database)"
git push
```

## 6. Self-check against the reference

```bash
git diff step-02-room        # differences between your code and the solution
```

Same structure + it persists across a restart = you nailed it.

---
**Next:** `step-03-mvvm` — get the database code **out** of the Activity, into a
Repository + ViewModel.
