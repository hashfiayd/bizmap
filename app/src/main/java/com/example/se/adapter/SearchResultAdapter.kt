package com.example.se.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.se.R
import com.example.se.data.model.LocationJson

class SearchResultAdapter(
    private val locations: List<LocationJson>,
    private val onItemClick: (LocationJson) -> Unit
) : RecyclerView.Adapter<SearchResultAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val location = locations[position]
        holder.bind(location, onItemClick)
    }

    override fun getItemCount() = locations.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val titleTextView: TextView = view.findViewById(R.id.result_title)
        private val addressTextView: TextView = view.findViewById(R.id.result_address)
        private val categoryTextView: TextView = view.findViewById(R.id.result_category)

        fun bind(location: LocationJson, onItemClick: (LocationJson) -> Unit) {
            titleTextView.text = location.placeName
            addressTextView.text = location.placeAddress
            categoryTextView.text = location.category

            itemView.setOnClickListener { onItemClick(location) }
        }
    }
}