package com.royalchain.myapplication.fragments

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.Spannable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.style.BackgroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.royalchain.myapplication.MainActivity
import com.royalchain.myapplication.R
import com.royalchain.myapplication.utils.PDFExporter
import com.royalchain.myapplication.utils.TextAnalyzer
import com.royalchain.myapplication.utils.UndoRedoManager
import com.royalchain.myapplication.viewmodel.WordCounterViewModel

class EditorFragment : Fragment() {
    
    private lateinit var viewModel: WordCounterViewModel
    private lateinit var textEditText: EditText
    private lateinit var searchEditText: EditText
    private lateinit var lettersTextView: TextView
    private lateinit var wordsTextView: TextView
    private lateinit var sentencesTextView: TextView
    private lateinit var copyButton: Button
    private lateinit var undoButton: Button
    private lateinit var redoButton: Button
    private lateinit var advanceButton: Button
    private lateinit var shareButton: Button
    private lateinit var exportButton: Button
    
    private lateinit var undoRedoManager: UndoRedoManager
    private var currentCardId: Long? = null
    private lateinit var toolbar: androidx.appcompat.widget.Toolbar
    
    // Debouncing for auto-save
    private val autoSaveHandler = Handler(Looper.getMainLooper())
    private var autoSaveRunnable: Runnable? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_editor, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel = ViewModelProvider(requireActivity())[WordCounterViewModel::class.java]
        undoRedoManager = UndoRedoManager()
        
        currentCardId = arguments?.getLong("card_id")
        
        initViews(view)
        setupListeners()
        observeData()
        
        if (currentCardId != null) {
            viewModel.loadCardById(currentCardId!!)
        }
        
        // Fix keyboard handling
        setupKeyboardHandling()
    }
    
    private fun initViews(view: View) {
        toolbar = view.findViewById(R.id.toolbar)
        textEditText = view.findViewById(R.id.edit_text_content)
        searchEditText = view.findViewById(R.id.edit_text_search)
        lettersTextView = view.findViewById(R.id.text_view_letters)
        wordsTextView = view.findViewById(R.id.text_view_words)
        sentencesTextView = view.findViewById(R.id.text_view_sentences)
        copyButton = view.findViewById(R.id.button_copy)
        undoButton = view.findViewById(R.id.button_undo)
        redoButton = view.findViewById(R.id.button_redo)
        advanceButton = view.findViewById(R.id.button_advance)
        shareButton = view.findViewById(R.id.button_share)
        exportButton = view.findViewById(R.id.button_export)
    }
    
    private fun setupListeners() {
        // Toolbar back button
        toolbar.setNavigationOnClickListener {
            (activity as MainActivity).showDashboardFragment()
        }
        
        // Text change listener for auto-save and stats
        textEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                android.util.Log.d("EditorFragment", "beforeTextChanged called")
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                android.util.Log.d("EditorFragment", "onTextChanged called")
            }
            override fun afterTextChanged(s: Editable?) {
                val text = s?.toString() ?: ""
                
                // Debug: Log text changes with timestamp
                android.util.Log.d("EditorFragment", "afterTextChanged called at ${System.currentTimeMillis()}: '$text'")
                
                // Update stats immediately for smooth UI
                updateStats(text)
                
                // Save undo state
                undoRedoManager.saveState(text)
                updateUndoRedoButtons()
                
                // Ensure text is visible after changes
                textEditText.post {
                    if (textEditText.hasFocus()) {
                        textEditText.requestLayout()
                        textEditText.invalidate()
                    }
                }
                
                // Auto-save with debouncing (500ms delay)
                autoSaveRunnable?.let { autoSaveHandler.removeCallbacks(it) }
                autoSaveRunnable = Runnable {
                    android.util.Log.d("EditorFragment", "Auto-saving text at ${System.currentTimeMillis()}: '$text'")
                    viewModel.updateCardContent(text)
                }
                autoSaveRunnable?.let { autoSaveHandler.postDelayed(it, 500) }
            }
        })
        
        // Search functionality with debouncing
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString() ?: ""
                // Debounce search highlighting for better performance
                autoSaveHandler.removeCallbacks { highlightSearchText(query) }
                autoSaveHandler.postDelayed({ highlightSearchText(query) }, 300)
            }
        })
        
        // Button listeners
        copyButton.setOnClickListener {
            copyToClipboard()
        }
        
        undoButton.setOnClickListener {
            val previousText = undoRedoManager.undo()
            if (previousText != null) {
                textEditText.setText(previousText)
                textEditText.setSelection(previousText.length)
            }
            updateUndoRedoButtons()
        }
        
        redoButton.setOnClickListener {
            val nextText = undoRedoManager.redo()
            if (nextText != null) {
                textEditText.setText(nextText)
                textEditText.setSelection(nextText.length)
            }
            updateUndoRedoButtons()
        }
        
        advanceButton.setOnClickListener {
            // Save current text immediately before going to advance stats
            val currentText = textEditText.text.toString()
            
            // Cancel any pending auto-save and save immediately
            autoSaveRunnable?.let { autoSaveHandler.removeCallbacks(it) }
            
            // Force immediate save by calling updateCardContentSync for instant UI update
            if (currentText.isNotEmpty()) {
                // Save the text immediately with synchronous update
                viewModel.updateCardContentSync(currentText)
                
                // Get the current card ID
                val id = currentCardId ?: viewModel.currentCard.value?.id
                
                // Navigate to advance stats with both ID and text content
                (activity as MainActivity).showAdvanceStatsFragment(id, currentText)
            } else {
                // If no text, navigate immediately with just the ID
                val id = currentCardId ?: viewModel.currentCard.value?.id
                (activity as MainActivity).showAdvanceStatsFragment(id)
            }
        }
        
        shareButton.setOnClickListener {
            shareText()
        }
        
        exportButton.setOnClickListener {
            exportToPDF()
        }
    }
    
    private fun observeData() {
        viewModel.currentCard.observe(viewLifecycleOwner) { card ->
            card?.let {
                if (textEditText.text.toString() != it.content) {
                    // Set text without triggering text change listener
                    textEditText.setText(it.content)
                    // Move cursor to end
                    textEditText.setSelection(it.content.length)
                    // Update undo/redo state
                    undoRedoManager.clear()
                    undoRedoManager.saveState(it.content)
                    updateUndoRedoButtons()
                    // Update stats
                    updateStats(it.content)
                }
            }
        }
    }
    
    private fun updateStats(text: String) {
        lettersTextView.text = "Letters: ${TextAnalyzer.getLetterCount(text)}"
        wordsTextView.text = "Words: ${TextAnalyzer.getWordCount(text)}"
        sentencesTextView.text = "Sentences: ${TextAnalyzer.getSentenceCount(text)}"
    }
    
    private fun highlightSearchText(query: String) {
        val text = textEditText.text.toString()
        if (query.isBlank()) {
            // Remove all highlighting
            val spannable = SpannableString(text)
            textEditText.setText(spannable)
            // Move cursor to end
            textEditText.setSelection(text.length)
            return
        }
        
        val spannable = SpannableString(text)
        val queryLower = query.lowercase()
        val textLower = text.lowercase()
        
        var index = 0
        while (index < textLower.length) {
            val foundIndex = textLower.indexOf(queryLower, index)
            if (foundIndex == -1) break
            
            spannable.setSpan(
                BackgroundColorSpan(Color.YELLOW),
                foundIndex,
                foundIndex + query.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            index = foundIndex + 1
        }
        
        textEditText.setText(spannable)
        // Move cursor to end to maintain scroll position
        textEditText.setSelection(text.length)
    }
    
    private fun updateUndoRedoButtons() {
        undoButton.isEnabled = undoRedoManager.canUndo()
        redoButton.isEnabled = undoRedoManager.canRedo()
    }
    
    private fun copyToClipboard() {
        val text = textEditText.text.toString()
        if (text.isNotEmpty()) {
            val clipboard = requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("Text", text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Text copied to clipboard", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun shareText() {
        val text = textEditText.text.toString()
        if (text.isNotEmpty()) {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Share text"))
        } else {
            Toast.makeText(context, "No text to share", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun exportToPDF() {
        val text = textEditText.text.toString()
        val card = viewModel.currentCard.value
        
        if (text.isEmpty()) {
            Toast.makeText(context, "No text to export", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (card == null) {
            Toast.makeText(context, "No card selected", Toast.LENGTH_SHORT).show()
            return
        }
        
        Toast.makeText(context, "Creating PDF...", Toast.LENGTH_SHORT).show()
        
        // Run PDF creation in background thread
        Thread {
            try {
                val pdfExporter = PDFExporter(requireContext())
                pdfExporter.exportToPDF(card.title, text) { uri ->
                    requireActivity().runOnUiThread {
                        if (uri != null) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "application/pdf")
                                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                                }
                                startActivity(intent)
                                Toast.makeText(context, "PDF opened successfully", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "No PDF viewer found. PDF saved to cache.", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            Toast.makeText(context, "Failed to create PDF", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                requireActivity().runOnUiThread {
                    Toast.makeText(context, "Error creating PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
    
    
    private fun setupKeyboardHandling() {
        // Set up keyboard handling for better text visibility
        textEditText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                // When text box gets focus, ensure proper layout
                textEditText.post {
                    textEditText.requestLayout()
                    textEditText.invalidate()
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Ensure proper layout when fragment resumes
        textEditText.post {
            textEditText.requestLayout()
            textEditText.invalidate()
        }
        
        // Debug: Log when fragment resumes
        android.util.Log.d("EditorFragment", "Fragment resumed")
        
        // Re-setup text change listener to ensure it works after returning from advance stats
        setupTextChangeListener()
        
        // Force trigger auto-save if there's text
        val currentText = textEditText.text.toString()
        android.util.Log.d("EditorFragment", "Current text on resume: '$currentText'")
        
        if (currentText.isNotEmpty()) {
            android.util.Log.d("EditorFragment", "Triggering auto-save on resume")
            autoSaveRunnable?.let { autoSaveHandler.removeCallbacks(it) }
            autoSaveRunnable = Runnable {
                android.util.Log.d("EditorFragment", "Auto-saving on resume: '$currentText'")
                viewModel.updateCardContent(currentText)
            }
            autoSaveRunnable?.let { autoSaveHandler.postDelayed(it, 100) }
        }
    }
    
    private fun setupTextChangeListener() {
        // Remove existing listeners first
        try {
            val listeners = textEditText.getTag(R.id.text_change_listener) as? TextWatcher
            listeners?.let { textEditText.removeTextChangedListener(it) }
        } catch (e: Exception) {
            // Ignore
        }
        
        // Create new listener
        val newListener = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                android.util.Log.d("EditorFragment", "beforeTextChanged called (new listener)")
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                android.util.Log.d("EditorFragment", "onTextChanged called (new listener)")
            }
            override fun afterTextChanged(s: Editable?) {
                val text = s?.toString() ?: ""
                
                // Debug: Log text changes with timestamp
                android.util.Log.d("EditorFragment", "afterTextChanged called (new listener) at ${System.currentTimeMillis()}: '$text'")
                
                // Update stats immediately for smooth UI
                updateStats(text)
                
                // Save undo state
                undoRedoManager.saveState(text)
                updateUndoRedoButtons()
                
                // Ensure text is visible after changes
                textEditText.post {
                    if (textEditText.hasFocus()) {
                        textEditText.requestLayout()
                        textEditText.invalidate()
                    }
                }
                
                // Auto-save with debouncing (500ms delay)
                autoSaveRunnable?.let { autoSaveHandler.removeCallbacks(it) }
                autoSaveRunnable = Runnable {
                    android.util.Log.d("EditorFragment", "Auto-saving text (new listener) at ${System.currentTimeMillis()}: '$text'")
                    viewModel.updateCardContent(text)
                }
                autoSaveRunnable?.let { autoSaveHandler.postDelayed(it, 500) }
            }
        }
        
        // Add new listener
        textEditText.addTextChangedListener(newListener)
        textEditText.setTag(R.id.text_change_listener, newListener)
        
        android.util.Log.d("EditorFragment", "Text change listener re-setup completed")
    }

    override fun onPause() {
        super.onPause()
        // Flush any pending auto-save and persist text immediately when leaving
        autoSaveRunnable?.let { autoSaveHandler.removeCallbacks(it) }
        val currentText = textEditText.text?.toString() ?: ""
        if (currentText.isNotEmpty()) {
            viewModel.updateCardContent(currentText)
        }
        
        // Don't remove text change listener - keep it active for auto-save
        android.util.Log.d("EditorFragment", "Fragment paused, text change listener kept active")
    }
}
