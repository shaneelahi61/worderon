package com.royalchain.myapplication.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.royalchain.myapplication.R
import com.royalchain.myapplication.data.Card
import java.text.SimpleDateFormat
import java.util.*

class CardAdapter(
    private val onCardClick: (Card) -> Unit,
    private val onRenameClick: (Card) -> Unit,
    private val onDeleteClick: (Card) -> Unit
) : ListAdapter<Card, CardAdapter.CardViewHolder>(CardDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.text_view_title)
        private val contentTextView: TextView = itemView.findViewById(R.id.text_view_content)
        private val timestampTextView: TextView = itemView.findViewById(R.id.text_view_timestamp)
        private val menuButton: ImageButton = itemView.findViewById(R.id.button_menu)
        
        fun bind(card: Card) {
            titleTextView.text = card.title
            
            val contentPreview = if (card.content.length > 120) {
                card.content.substring(0, 120) + "..."
            } else {
                card.content.ifEmpty { "No content yet" }
            }
            contentTextView.text = contentPreview
            
            val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            timestampTextView.text = dateFormat.format(Date(card.lastUpdated))
            
            itemView.setOnClickListener {
                onCardClick(card)
            }
            
            menuButton.setOnClickListener {
                showMenu(card)
            }
        }
        
        private fun showMenu(card: Card) {
            val popup = android.widget.PopupMenu(itemView.context, menuButton)
            popup.menuInflater.inflate(R.menu.card_menu, popup.menu)
            
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_rename -> {
                        onRenameClick(card)
                        true
                    }
                    R.id.action_delete -> {
                        onDeleteClick(card)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }
    
    class CardDiffCallback : DiffUtil.ItemCallback<Card>() {
        override fun areItemsTheSame(oldItem: Card, newItem: Card): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Card, newItem: Card): Boolean {
            return oldItem == newItem
        }
    }
}
