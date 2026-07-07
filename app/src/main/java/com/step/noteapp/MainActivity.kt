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
import androidx.recyclerview.widget.LinearLayoutManager
import com.step.noteapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: NoteViewModel by viewModels {
        val dao = NoteDatabase.getInstance(this).noteDao()
        NoteViewModelFactory(NoteRepository(dao))
    }

    private val adapter = NoteAdapter(
        onClick = { note -> openEdit(note.id) },
        onLongClick = { note ->
            // note.isPinned is the state BEFORE the toggle.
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

        viewModel.rows.observe(this) { rows ->
            adapter.submitList(rows)
            // Empty state: which of the two "nothing here" messages depends on
            // whether a search is active (no matches) or the list is truly empty.
            val searching = viewModel.searchQuery.value?.isNotBlank() == true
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
        // Collapsing the search box clears the query, restoring the full list.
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
