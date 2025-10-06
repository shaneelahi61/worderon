package com.royalchain.myapplication.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.royalchain.myapplication.MainActivity
import com.royalchain.myapplication.R
import com.royalchain.myapplication.adapters.WordFrequencyAdapter
import com.royalchain.myapplication.utils.TextAnalyzer
import com.royalchain.myapplication.viewmodel.WordCounterViewModel

class AdvanceStatsFragment : Fragment() {
    
    private lateinit var viewModel: WordCounterViewModel
    private lateinit var lettersTextView: TextView
    private lateinit var wordsTextView: TextView
    private lateinit var sentencesTextView: TextView
    private lateinit var paragraphsTextView: TextView
    private lateinit var whiteSpacesTextView: TextView
    private lateinit var frequencyEditText: EditText
    private lateinit var frequencyResultTextView: TextView
    private lateinit var wordFrequencyListView: ListView
    private lateinit var toolbar: androidx.appcompat.widget.Toolbar
    
    private lateinit var wordFrequencyAdapter: WordFrequencyAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_advance_stats, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel = ViewModelProvider(requireActivity())[WordCounterViewModel::class.java]
        
        initViews(view)
        setupListeners()
        observeData()

        // Ensure the correct card is loaded based on passed arguments
        arguments?.getLong("card_id")?.let { id ->
            if (id > 0) {
                // Only load from database if ID is valid (> 0)
                viewModel.loadCardById(id)
            } else {
                // If ID is 0 or invalid, use current card from ViewModel
                val currentCard = viewModel.currentCard.value
                if (currentCard != null) {
                    updateAllStats(currentCard.content)
                } else {
                    // If no current card, try to load the most recent card
                    viewModel.allCards.observe(viewLifecycleOwner) { cards ->
                        if (cards.isNotEmpty()) {
                            val latestCard = cards.first()
                            viewModel.setCurrentCard(latestCard)
                            updateAllStats(latestCard.content)
                        }
                    }
                }
            }
        } ?: run {
            // If no card_id is provided, use the current card from ViewModel
            val currentCard = viewModel.currentCard.value
            if (currentCard != null) {
                updateAllStats(currentCard.content)
            } else {
                // If no current card, try to load the most recent card
                viewModel.allCards.observe(viewLifecycleOwner) { cards ->
                    if (cards.isNotEmpty()) {
                        val latestCard = cards.first()
                        viewModel.setCurrentCard(latestCard)
                        updateAllStats(latestCard.content)
                    }
                }
            }
        }
        
        // Also check if we have text passed directly in arguments
        arguments?.getString("text_content")?.let { text ->
            if (text.isNotEmpty()) {
                // Update stats with the passed text immediately
                updateAllStats(text)
                // Also update the current card in ViewModel with this text
                val currentCard = viewModel.currentCard.value
                if (currentCard != null) {
                    val updatedCard = currentCard.copy(content = text)
                    viewModel.setCurrentCard(updatedCard)
                }
            }
        }
    }
    
    private fun initViews(view: View) {
        toolbar = view.findViewById(R.id.toolbar)
        lettersTextView = view.findViewById(R.id.text_view_letters)
        wordsTextView = view.findViewById(R.id.text_view_words)
        sentencesTextView = view.findViewById(R.id.text_view_sentences)
        paragraphsTextView = view.findViewById(R.id.text_view_paragraphs)
        whiteSpacesTextView = view.findViewById(R.id.text_view_white_spaces)
        frequencyEditText = view.findViewById(R.id.edit_text_frequency)
        frequencyResultTextView = view.findViewById(R.id.text_view_frequency_result)
        wordFrequencyListView = view.findViewById(R.id.list_view_word_frequency)
        
        wordFrequencyAdapter = WordFrequencyAdapter(requireContext())
        wordFrequencyListView.adapter = wordFrequencyAdapter
    }
    
    private fun setupListeners() {
        // Toolbar back button - return to the same editor card
        toolbar.setNavigationOnClickListener {
            val id = arguments?.getLong("card_id")
            if (id != null && id > 0) {
                (activity as MainActivity).showEditorFragment(id)
            } else {
                // If no valid ID, just go back to editor without specific card
                (activity as MainActivity).showEditorFragment()
            }
        }
        
        frequencyEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString() ?: ""
                updateFrequencyResult(query)
            }
        })
    }
    
    private fun observeData() {
        viewModel.currentCard.observe(viewLifecycleOwner) { card ->
            card?.let {
                updateAllStats(it.content)
            }
        }
    }
    
    private fun updateAllStats(text: String) {
        // Debug: Log the text to see what's being passed
        android.util.Log.d("AdvanceStatsFragment", "updateAllStats called with text: '$text'")
        
        // Check if text is not empty before updating stats
        if (text.isBlank()) {
            lettersTextView.text = "Letters: 0"
            wordsTextView.text = "Words: 0"
            sentencesTextView.text = "Sentences: 0"
            paragraphsTextView.text = "Paragraphs: 0"
            whiteSpacesTextView.text = "White Spaces: 0"
            wordFrequencyAdapter.updateData(emptyList())
            frequencyResultTextView.text = ""
            return
        }
        
        // Basic counts
        lettersTextView.text = "Letters: ${TextAnalyzer.getLetterCount(text)}"
        wordsTextView.text = "Words: ${TextAnalyzer.getWordCount(text)}"
        sentencesTextView.text = "Sentences: ${TextAnalyzer.getSentenceCount(text)}"
        
        // Additional stats
        paragraphsTextView.text = "Paragraphs: ${TextAnalyzer.getParagraphCount(text)}"
        whiteSpacesTextView.text = "White Spaces: ${TextAnalyzer.getWhiteSpaceCount(text)}"
        
        // Top 10 frequent words
        val topWords = TextAnalyzer.getTopFrequentWords(text, 10)
        wordFrequencyAdapter.updateData(topWords)
        
        // Update frequency result if there's a query
        val query = frequencyEditText.text.toString()
        if (query.isNotEmpty()) {
            updateFrequencyResult(query)
        }
    }
    
    private fun updateFrequencyResult(query: String) {
        val card = viewModel.currentCard.value
        if (card != null && query.isNotEmpty()) {
            val count = TextAnalyzer.getFrequencyCount(card.content, query)
            frequencyResultTextView.text = "\"$query\" appears $count time(s)"
        } else {
            frequencyResultTextView.text = ""
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Ensure stats are updated when fragment resumes
        val currentCard = viewModel.currentCard.value
        if (currentCard != null) {
            updateAllStats(currentCard.content)
        }
    }
}
