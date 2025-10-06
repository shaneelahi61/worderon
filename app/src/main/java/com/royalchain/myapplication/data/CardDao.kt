package com.royalchain.myapplication.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface CardDao {
    @Query("SELECT * FROM cards ORDER BY lastUpdated DESC")
    fun getAllCards(): LiveData<List<Card>>
    
    @Query("SELECT * FROM cards WHERE title LIKE '%' || :searchQuery || '%' ORDER BY lastUpdated DESC")
    fun searchCards(searchQuery: String): LiveData<List<Card>>
    
    @Query("SELECT * FROM cards WHERE id = :id")
    fun getCardById(id: Long): Card?
    
    @Insert
    fun insertCard(card: Card): Long
    
    @Update
    fun updateCard(card: Card)
    
    @Delete
    fun deleteCard(card: Card)
}