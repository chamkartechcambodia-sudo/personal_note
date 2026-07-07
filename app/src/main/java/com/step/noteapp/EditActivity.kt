package com.step.noteapp

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.step.noteapp.databinding.ActivityEditBinding
import kotlinx.coroutines.launch

class EditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditBinding

    private val viewModel: NoteViewModel by viewModels {
        val dao = NoteDatabase.getInstance(this).noteDao()
        NoteViewModelFactory(NoteRepository(dao))
    }

    private var noteId = 0            // 0 = new note
    private var isPinned = false
    private var currentNote: Note? = null

    companion object {
        const val EXTRA_ID = "note_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { saveAndFinish() }

        noteId = intent.getIntExtra(EXTRA_ID, 0)

        if (noteId != 0) {
            binding.toolbar.title = getString(R.string.edit_note)
            lifecycleScope.launch {
                val note = viewModel.getNote(noteId) ?: return@launch
                currentNote = note
                isPinned = note.isPinned
                binding.etTitle.setText(note.title)
                binding.etContent.setText(note.content)
                binding.tvMeta.text = "Updated " + TimeFormat.relative(note.updatedAt)
                invalidateOptionsMenu()
            }
        } else {
            binding.toolbar.title = getString(R.string.new_note)
            binding.tvMeta.text = getString(R.string.new_note)
        }

        // Hardware / gesture back also saves, like the prototype.
        onBackPressedDispatcher.addCallback(this) { saveAndFinish() }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_edit, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_delete).apply {
            isVisible = noteId != 0
            tintIcon(this, R.color.muted)
        }
        tintIcon(menu.findItem(R.id.action_save), R.color.amber)
        tintIcon(menu.findItem(R.id.action_pin), if (isPinned) R.color.amber else R.color.muted)
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_pin -> {
                isPinned = !isPinned
                invalidateOptionsMenu()
                true
            }
            R.id.action_save -> {
                saveAndFinish()
                true
            }
            R.id.action_delete -> {
                confirmDelete()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun tintIcon(item: MenuItem, colorRes: Int) {
        item.icon = item.icon?.mutate()?.apply {
            setTint(ContextCompat.getColor(this@EditActivity, colorRes))
        }
    }

    private fun saveAndFinish() {
        val title = binding.etTitle.text.toString()
        val content = binding.etContent.text.toString()
        if (title.isBlank() && content.isBlank()) {
            finish()
            return
        }
        viewModel.saveNote(noteId, title, content, isPinned)
        finish()
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(R.string.delete_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                currentNote?.let { viewModel.deleteNote(it) }
                finish()
            }
            .show()
    }
}
