# Step 06 — Empty state & search

> ✋ **Read this before you open the IDE.** Do section 1 on paper first.

**Start from:** `step-05-crud`  ·  **Goal of this step:** show a friendly **empty
state** when there are no notes, and let the user **search** notes as they type.

---

## 1. Design first — no IDE yet ✋

Answer on paper:

1. **Two empty messages, one view.** There are two "nothing to show" situations:
   the database is empty (F6: *"No notes yet"*), and a search matched nothing
   (F7.8: *"No notes found"*). They share one layout but show different text —
   **what decides which message appears?**
2. **One list, two sources.** When the search box is empty you show the grouped
   list; when it has text you show flat search results. How do you make a single
   `rows` LiveData **switch** between two different source LiveDatas depending on
   the query? (Which `Transformations` operator swaps the source?)
3. **No sections while searching** (F7.6). Results are a flat list, newest first,
   no Pinned/All headers. Where do you enforce that — the DAO, or `buildRows`?
4. **Debounce (advanced, Q1).** Right now every keystroke fires a query. What
   would you add to wait ~300ms after typing stops? (You *can't* do it cleanly
   with LiveData — hold that thought for Session 7, where Flow makes it a
   one-liner. The reference queries on every keystroke.)

## 2. Design checklist — tick before coding

- [ ] I can explain what flips the empty message between "No notes yet" / "No notes found".
- [ ] I can explain `switchMap` swapping `allNotes` ↔ `search(q)`.
- [ ] I know search results are flat (no headers) and where that's enforced.
- [ ] I understand debounce is deferred to the Flow session.

## 3. Now build it (open the guide: Session 6)

| File | Change |
|------|--------|
| `res/layout/activity_main.xml` | add the toolbar + the empty-state view |
| `res/menu/menu_main.xml` | **new** — the search action (a `SearchView`) |
| `NoteDao.kt` / `NoteRepository.kt` | add `search(q): LiveData<List<Note>>` |
| `NoteViewModel.kt` | add `query` + `searchQuery`; `rows` via `switchMap`; `buildRows(searching)` |
| `MainActivity.kt` | `setSupportActionBar`; wire the `SearchView`; toggle the empty state |

## 4. Verify (run it)

- Delete every note → the **"No notes yet"** empty state shows, and the `+`
  button stays visible.
- Type in the search box → the list filters live. A query with no matches shows
  **"No notes found"**. Clearing / closing search brings back the grouped list.
- Search matches both **title and content**, and is case-insensitive.

## 5. Save your work

```bash
git add .
git commit -m "Session 6: empty state + search"
git push
```

## 6. Self-check against the reference

```bash
git diff step-06-search
```

This branch is a **fully working notes app** — every core requirement in
`REQUIREMENTS.md` is met.

---
**Next (bonus):** `step-07-flow` — swap LiveData for **Kotlin Flow / StateFlow**
and see why the pros reach for it (and how debounce becomes one line).
