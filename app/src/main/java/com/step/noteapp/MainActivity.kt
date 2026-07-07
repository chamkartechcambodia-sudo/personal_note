package com.step.noteapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.step.noteapp.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: NoteViewModel by viewModels {
        val dao = NoteDatabase.getInstance(this).noteDao()
        NoteViewModelFactory(NoteRepository(dao))
    }

    private val adapter = NoteAdapter(
        onClick = { note -> openEdit(note.id) },
        onLongClick = { note ->
            // note.isPinned is the state BEFORE the toggle, so the message reflects the new state.
            viewModel.togglePin(note)
            Toast.makeText(
                this,
                if (note.isPinned) R.string.toast_unpinned else R.string.toast_pinned,
                Toast.LENGTH_SHORT
            ).show()
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, EditActivity::class.java))
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.rows.collect { rows ->
                    adapter.submitList(rows)
                    val searching = viewModel.searchQuery.value.isNotBlank()
                    binding.rvNotes.isVisible = rows.isNotEmpty()
                    binding.emptyState.isVisible = rows.isEmpty()
                    binding.tvEmptyTitle.setText(
                        if (searching) R.string.no_results_title else R.string.empty_title
                    )
                    binding.tvEmptySubtitle.setText(
                        if (searching) R.string.no_results_subtitle else R.string.empty_subtitle
                    )
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        val searchItem = menu.findItem(R.id.action_search)
        searchItem.icon = searchItem.icon?.mutate()?.apply {
            setTint(ContextCompat.getColor(this@MainActivity, R.color.muted))
        }
        (searchItem.actionView as? SearchView)?.apply {
            queryHint = getString(R.string.search_hint)
            setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean = false
                override fun onQueryTextChange(newText: String?): Boolean {
                    viewModel.setQuery(newText.orEmpty())
                    return true
                }
            })
        }
        searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
            override fun onMenuItemActionExpand(item: MenuItem): Boolean = true
            override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                viewModel.setQuery("")
                return true
            }
        })
        return true
    }

    private fun openEdit(id: Int) {
        startActivity(Intent(this, EditActivity::class.java).apply {
            putExtra(EditActivity.EXTRA_ID, id)
        })
    }
}
