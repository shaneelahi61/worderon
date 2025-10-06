package com.royalchain.myapplication.utils

import java.util.*

object TextAnalyzer {
    
    fun getLetterCount(text: String): Int {
        return text.count { it.isLetter() }
    }
    
    fun getWordCount(text: String): Int {
        return if (text.isBlank()) 0 else text.trim().split("\\s+".toRegex()).size
    }
    
    fun getSentenceCount(text: String): Int {
        return text.split("[.!?]+".toRegex()).count { it.trim().isNotEmpty() }
    }
    
    fun getParagraphCount(text: String): Int {
        return text.split("\n\n").count { it.trim().isNotEmpty() }
    }
    
    fun getWhiteSpaceCount(text: String): Int {
        return text.count { it.isWhitespace() }
    }
    
    fun getTopFrequentWords(text: String, limit: Int = 10): List<Pair<String, Int>> {
        val words = text.lowercase()
            .replace(Regex("[^a-zA-Z\\s]"), "")
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }
        
        val wordCount = mutableMapOf<String, Int>()
        words.forEach { word ->
            wordCount[word] = wordCount.getOrDefault(word, 0) + 1
        }
        
        return wordCount.toList()
            .sortedByDescending { it.second }
            .take(limit)
    }
    
    fun getFrequencyCount(text: String, query: String): Int {
        if (query.isBlank()) return 0
        
        val textLower = text.lowercase()
        val queryLower = query.lowercase()
        
        var count = 0
        var index = 0
        
        while (index < textLower.length) {
            val foundIndex = textLower.indexOf(queryLower, index)
            if (foundIndex == -1) break
            count++
            index = foundIndex + 1
        }
        
        return count
    }
}
