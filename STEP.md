# Step 05 — Create, edit, pin & delete

> ✋ **Read this before you open the IDE.** Do section 1 on paper first.

**Start from:** `step-04-list`  ·  **Goal of this step:** a second screen
(`EditActivity`) that creates and edits notes, plus **pin** (long-press) and
**delete** (with confirmation). Once you can pin, the **Pinned** section finally
appears.

---

## 1. Design first — no IDE yet ✋

Answer on paper:

1. **One screen, two modes.** The same `EditActivity` handles both "new note" and
   "edit existing". What single piece of data tells it which mode it's in? (Hint:
   an id — and what value means "new"?) List 3 things that look different between
   the two modes (title-bar text, the delete icon, the meta line).
2. **Save rules** (spec F2.5–F2.7):
   - title **and** content both empty → ?
   - empty title but some content → save as ?
   - when do you set `updatedAt`?
3. **Pin has two cases** (decision **Q2**):
   - long-press a note **in the list** (an existing note) → the pin is written to
     the DB **when?**
   - the pin toggle **inside a brand-new note** (no DB row yet) → it affects only
     the ______ until the first save.
   - Does flipping the pin change `updatedAt`? (Look at `togglePin`.)
4. **Delete.** In which mode is delete even available? What are the exact texts on
   the confirmation dialog, and what happens on *Cancel* vs *Delete*?

## 2. Design checklist — tick before coding

- [ ] I can explain how `id == 0` selects "new note" mode.
- [ ] I can recite the three save rules from memory.
- [ ] I can explain why pinning does **not** bump `updatedAt`.
- [ ] I know delete is edit-only and needs a confirm dialog.

## 3. Now build it (open the guide: Session 5)

| File | Change |
|------|--------|
| `res/layout/item_note.xml` | richer row: adds the **pin icon** + a divider |
| `res/layout/activity_edit.xml` | **new** — the editor screen (toolbar + title + content) |
| `res/menu/menu_edit.xml` | **new** — pin / delete / save actions |
| `EditActivity.kt` | **new** — new-vs-edit logic, save, delete dialog, pin toggle |
| `NoteDao.kt` / `NoteRepository.kt` | add `getById(id)` (to pre-fill the editor) |
| `NoteViewModel.kt` | add `getNote`, `saveNote`, `deleteNote`, `togglePin` |
| `NoteAdapter.kt` | show the pin icon + pinned background; add long-press |
| `MainActivity.kt` | FAB → new editor; tap → edit; long-press → `togglePin` |
| `AndroidManifest.xml` | register `EditActivity` |

> **Advanced (optional):** the reference always writes on save. Try adding
> *change detection* (skip the DB write if title & content are unchanged — spec
> **Q4**), and a targeted `updatePinStatus()` query instead of a full-row update.

## 4. Verify (run it)

- Tap `+` → editor opens in "New note" mode (delete hidden). Type, go back → the
  note appears in the list.
- **Long-press** a note → it pins, and a **"Pinned"** section pops up at the top
  (that's Session 4's grouping code finally getting pinned data to show).
- Tap a note → edit it → the list updates.
- In an existing note, tap the trash icon → confirm → it's gone.

## 5. Save your work

```bash
git add .
git commit -m "Session 5: create / edit / pin / delete"
git push
```

## 6. Self-check against the reference

```bash
git diff step-05-crud
```

---
**Next:** `step-06-search` — the **empty state** and **search** (filter as you
type).
