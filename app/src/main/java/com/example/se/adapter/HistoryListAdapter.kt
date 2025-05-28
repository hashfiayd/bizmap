package com.example.se.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.se.R
import com.example.se.data.model.LocationHistory
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryListAdapter(
    private val onItemClick: (LocationHistory) -> Unit
) : ListAdapter<LocationHistory, HistoryListAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class HistoryViewHolder(
        itemView: View,
        private val onItemClick: (LocationHistory) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val titleTextView: TextView = itemView.findViewById(R.id.history_title)
        private val dateTextView: TextView = itemView.findViewById(R.id.history_date)
        private val typeTextView: TextView = itemView.findViewById(R.id.history_type)
        private val usernameTextView: TextView = itemView.findViewById(R.id.history_username)

        private val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

        @SuppressLint("SetTextI18n")
        fun bind(history: LocationHistory) {
            titleTextView.text = history.currentVersion.placeName
            dateTextView.text = dateFormat.format(history.changeDate)
            setChangeTypeDisplay(history.changeType)
            usernameTextView.text = "oleh: ${history.changedBy}"
            itemView.setOnClickListener { onItemClick(history) }
        }

        @SuppressLint("SetTextI18n")
        private fun setChangeTypeDisplay(changeType: String) {
            when (changeType) {
                "CREATE" -> {
                    typeTextView.text = "Penambahan Baru"
                    typeTextView.setTextColor(itemView.context.getColor(android.R.color.holo_blue_dark))
                }

                "UPDATE" -> {
                    typeTextView.text = "Pembaruan"
                    typeTextView.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
                }

                else -> {
                    typeTextView.text = changeType
                    typeTextView.setTextColor(itemView.context.getColor(android.R.color.darker_gray))
                }
            }
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<LocationHistory>() {
        override fun areItemsTheSame(oldItem: LocationHistory, newItem: LocationHistory): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: LocationHistory,
            newItem: LocationHistory
        ): Boolean {
            return oldItem == newItem
        }
    }
}