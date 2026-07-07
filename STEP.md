# Step 04 — The real list (sections, timestamps, DiffUtil)

> ✋ **Read this before you open the IDE.** Do section 1 on paper first.

**Start from:** `step-03-mvvm`  ·  **Goal of this step:** make the list look like
the prototype — **Pinned / All notes** sections, "Untitled" / "No content"
fallbacks, relative timestamps, and smooth updates via **DiffUtil**.

---

## 1. Design first — no IDE yet ✋

Answer on paper:

1. **One list, two kinds of row.** The list mixes *section headers* and *notes*.
   How do you model "a row is EITHER a header OR a note" as a single Kotlin type?
   (What language feature gives you a closed set of shapes?)
2. **Whose job is grouping?** The DAO already sorts (`isPinned DESC, updatedAt
   DESC`). Should the splitting into Pinned / All sections happen in the DAO or
   the ViewModel? Why? (This is decision **Q6**.)
3. **When does a header show?** Rule: a section header appears **only if that
   section has at least one note**. You cannot pin anything yet (that's Session
   5), so **which header(s) will actually appear on screen this session?**
4. **Fallbacks + time.** Empty title renders as `______`. An empty/blank content
   preview renders as `______`. List the timestamp buckets in order
   (`Just now` → … → a date).
5. **Why DiffUtil?** What's wrong with `notifyDataSetChanged()`? What two
   questions does a `DiffUtil.ItemCallback` have to answer?

## 2. Design checklist — tick before coding

- [ ] I can write the `sealed interface NoteRow { Header…; Item… }` from memory.
- [ ] I can say why grouping lives in the ViewModel, not the DAO.
- [ ] I can state the "header only if the section is non-empty" rule.
- [ ] I know the title / preview fallbacks and the time buckets.
- [ ] I can name the two `DiffUtil` callback methods and what each compares.

## 3. Now build it (open the guide: Session 4)

| File | Change |
|------|--------|
| `NoteRow.kt` | **new** — `sealed interface` with `Header` + `Item` |
| `TimeFormat.kt` | **new** — `relative(ts)` → "2h ago" / "May 18" |
| `res/layout/item_header.xml` | **new** — the section-header row |
| `NoteAdapter.kt` | rewrite as `ListAdapter<NoteRow>` with 2 view types + DiffUtil |
| `NoteViewModel.kt` | expose `rows: LiveData<List<NoteRow>>` via `map { buildRows(it) }` |
| `MainActivity.kt` | observe `viewModel.rows`; call `adapter.submitList(rows)` |

## 4. Verify (run it)

- Notes now show a real title, a one-line preview, and a relative time.
- Add a note → it slides in (DiffUtil animates the change; no full redraw).
- You see the **"All notes"** header — but **no "Pinned" header**, because
  nothing is pinned yet. That's rule #3 working: the Pinned section will appear
  on its own once you can pin a note (next session).
- A note with an empty body shows **"No content"**.

## 5. Save your work

```bash
git add .
git commit -m "Session 4: grouped list + TimeFormat + DiffUtil"
git push
```

## 6. Self-check against the reference

```bash
git diff step-04-list
```

---
**Next:** `step-05-crud` — the editor screen: **create, edit, pin and delete**
notes (so the Pinned section finally fills in).
