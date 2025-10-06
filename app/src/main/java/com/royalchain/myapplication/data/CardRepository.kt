package com.royalchain.myapplication.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CardRepository(context: Context) {
    private val cardDao = AppDatabase.getDatabase(context).cardDao()
    
    fun getAllCards() = cardDao.getAllCards()
    
    fun searchCards(query: String) = cardDao.searchCards(query)
    
    suspend fun getCardById(id: Long) = withContext(Dispatchers.IO) {
        cardDao.getCardById(id)
    }
    
    suspend fun insertCard(card: Card) = withContext(Dispatchers.IO) {
        cardDao.insertCard(card)
    }
    
    suspend fun updateCard(card: Card) = withContext(Dispatchers.IO) {
        cardDao.updateCard(card)
    }
    
    suspend fun deleteCard(card: Card) = withContext(Dispatchers.IO) {
        cardDao.deleteCard(card)
    }
}
