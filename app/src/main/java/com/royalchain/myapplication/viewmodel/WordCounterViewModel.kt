package com.royalchain.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.royalchain.myapplication.data.Card
import com.royalchain.myapplication.data.CardRepository
import kotlinx.coroutines.launch

class WordCounterViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CardRepository(application)
    
    val allCards: LiveData<List<Card>> = repository.getAllCards()
    
    private val _currentCard = MutableLiveData<Card?>()
    val currentCard: LiveData<Card?> = _currentCard
    
    private val _searchQuery = MutableLiveData<String>("")
    val searchQuery: LiveData<String> = _searchQuery
    
    private val _filteredCards = MediatorLiveData<List<Card>>()
    val filteredCards: LiveData<List<Card>> = _filteredCards

    init {
        _filteredCards.addSource(allCards) { cards ->
            applyFilter(cards, _searchQuery.value ?: "")
        }
        _filteredCards.addSource(_searchQuery) { query ->
            applyFilter(allCards.value ?: emptyList(), query ?: "")
        }
    }
    
    fun setCurrentCard(card: Card?) {
        _currentCard.value = card
    }
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun applyFilter(cards: List<Card>, query: String) {
        if (query.isBlank()) {
            _filteredCards.value = cards
            return
        }
        _filteredCards.value = cards.filter { it.title.contains(query, ignoreCase = true) }
    }
    
    fun createNewCard(title: String) {
        viewModelScope.launch {
            val card = Card(title = title, content = "")
            val cardId = repository.insertCard(card)
            val newCard = repository.getCardById(cardId)
            newCard?.let {
                setCurrentCard(it)
                // Also update the filtered cards list
                applyFilter(allCards.value ?: emptyList(), _searchQuery.value ?: "")
            }
        }
    }
    
    fun createNewCardAndShowEditor(title: String, onCardCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val card = Card(title = title, content = "")
            val cardId = repository.insertCard(card)
            val newCard = repository.getCardById(cardId)
            newCard?.let {
                setCurrentCard(it)
                // Also update the filtered cards list
                applyFilter(allCards.value ?: emptyList(), _searchQuery.value ?: "")
                // Call the callback with the card ID
                onCardCreated(cardId)
            }
        }
    }
    
    fun updateCardContent(content: String) {
        val card = _currentCard.value ?: return
        viewModelScope.launch {
            val updatedCard = card.copy(
                content = content,
                lastUpdated = System.currentTimeMillis()
            )
            repository.updateCard(updatedCard)
            setCurrentCard(updatedCard)
        }
    }
    
    fun updateCardContentSync(content: String) {
        val card = _currentCard.value ?: return
        val updatedCard = card.copy(
            content = content,
            lastUpdated = System.currentTimeMillis()
        )
        // Update the current card immediately for UI responsiveness
        setCurrentCard(updatedCard)
        // Also update in database asynchronously
        viewModelScope.launch {
            repository.updateCard(updatedCard)
        }
    }
    
    fun updateCardTitle(title: String) {
        val card = _currentCard.value ?: return
        viewModelScope.launch {
            val updatedCard = card.copy(
                title = title,
                lastUpdated = System.currentTimeMillis()
            )
            repository.updateCard(updatedCard)
            setCurrentCard(updatedCard)
        }
    }
    
    fun deleteCard(card: Card) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }
    
    fun loadCardById(id: Long) {
        viewModelScope.launch {
            val card = repository.getCardById(id)
            setCurrentCard(card)
        }
    }
}
