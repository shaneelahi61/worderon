package com.royalchain.myapplication.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.royalchain.myapplication.R

class WordFrequencyAdapter(private val context: Context) : BaseAdapter() {
    
    private var wordFrequencies = listOf<Pair<String, Int>>()
    
    fun updateData(newData: List<Pair<String, Int>>) {
        wordFrequencies = newData
        notifyDataSetChanged()
    }
    
    override fun getCount(): Int = wordFrequencies.size
    
    override fun getItem(position: Int): Pair<String, Int> = wordFrequencies[position]
    
    override fun getItemId(position: Int): Long = position.toLong()
    
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_word_frequency, parent, false)
        
        val wordTextView: TextView = view.findViewById(R.id.text_view_word)
        val frequencyTextView: TextView = view.findViewById(R.id.text_view_frequency)
        
        val (word, frequency) = getItem(position)
        
        wordTextView.text = word
        frequencyTextView.text = frequency.toString()
        
        return view
    }
}
