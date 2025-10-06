package com.royalchain.myapplication.fragments  // ← ये सबसे ऊपर

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.royalchain.myapplication.MainActivity
import com.royalchain.myapplication.R
import com.royalchain.myapplication.adapters.CardAdapter
import com.royalchain.myapplication.data.Card
import com.royalchain.myapplication.viewmodel.WordCounterViewModel

class DashboardFragment : Fragment() {
    
    private lateinit var viewModel: WordCounterViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var fab: FloatingActionButton
    private lateinit var cardAdapter: CardAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel = ViewModelProvider(requireActivity())[WordCounterViewModel::class.java]
        
        recyclerView = view.findViewById(R.id.recycler_view_cards)
        searchEditText = view.findViewById(R.id.edit_text_search)
        fab = view.findViewById(R.id.fab_add_card)
        
        setupRecyclerView()
        setupSearch()
        setupFAB()
        observeData()
    }
    
    private fun setupRecyclerView() {
        val spanCount = when (resources.configuration.screenWidthDp) {
            in 0..600 -> 1
            in 601..840 -> 2
            else -> 3
        }
        
        recyclerView.layoutManager = GridLayoutManager(context, spanCount)
        cardAdapter = CardAdapter(
            onCardClick = { card ->
                (activity as MainActivity).showEditorFragment(card.id)
            },
            onRenameClick = { card ->
                showRenameDialog(card)
            },
            onDeleteClick = { card ->
                showDeleteDialog(card)
            }
        )
        recyclerView.adapter = cardAdapter
    }
    
    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString() ?: ""
                viewModel.updateSearchQuery(query)
            }
        })
    }
    
    private fun setupFAB() {
        fab.setOnClickListener {
            showCreateCardDialog()
        }
    }
    
    private fun observeData() {
        viewModel.filteredCards.observe(viewLifecycleOwner) { cards ->
            cardAdapter.submitList(cards)
            updateEmptyState(cards.isEmpty())
        }
    }
    
    private fun updateEmptyState(isEmpty: Boolean) {
        val emptyTextView = view?.findViewById<TextView>(R.id.text_view_empty)
        emptyTextView?.visibility = if (isEmpty) View.VISIBLE else View.GONE
        recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    private fun showCreateCardDialog() {
        val editText = EditText(context).apply {
            setText("Untitled")
            selectAll()
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Create New Card")
            .setMessage("Enter card title:")
            .setView(editText)
            .setPositiveButton("Create") { _, _ ->
                val title = editText.text.toString().trim()
                if (title.isNotEmpty()) {
                    // Create card and wait for it to be created before showing editor
                    viewModel.createNewCardAndShowEditor(title) { cardId ->
                        Toast.makeText(context, "Card created: $title", Toast.LENGTH_SHORT).show()
                        (activity as MainActivity).showEditorFragment(cardId)
                    }
                } else {
                    Toast.makeText(context, "Please enter a title", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showRenameDialog(card: Card) {
        val editText = EditText(context).apply {
            setText(card.title)
            selectAll()
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Rename Card")
            .setMessage("Enter new title:")
            .setView(editText)
            .setPositiveButton("Rename") { _, _ ->
                val newTitle = editText.text.toString().trim()
                if (newTitle.isNotEmpty()) {
                    viewModel.updateCardTitle(newTitle)
                } else {
                    Toast.makeText(context, "Please enter a title", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showDeleteDialog(card: Card) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Card")
            .setMessage("Are you sure you want to delete '${card.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteCard(card)
                Toast.makeText(context, "Card deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}