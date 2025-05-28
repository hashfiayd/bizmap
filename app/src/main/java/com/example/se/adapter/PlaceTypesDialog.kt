package com.example.se.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.se.R

class PlaceTypesDialog(private val context: Context) {

    private val placeTypeCategories = listOf(
        PlaceTypeCategory(
            "Umum", listOf(
                PlaceType("point_of_interest", "Tempat menarik"),
                PlaceType("establishment", "Instalasi umum"),
                PlaceType("tourist_attraction", "Atraksi wisata")
            )
        ),
        PlaceTypeCategory(
            "Kuliner", listOf(
                PlaceType("restaurant", "Restoran dan rumah makan"),
                PlaceType("cafe", "Kafe"),
                PlaceType("fast_food", "Makanan cepat saji"),
                PlaceType("bar", "Bar dan minuman alkohol"),
                PlaceType("bakery", "Produksi roti atau toko roti")
            )
        ),
        PlaceTypeCategory(
            "Retail & Perdagangan", listOf(
                PlaceType("store", "Toko eceran umum"),
                PlaceType("convenience_store", "Minimarket"),
                PlaceType("supermarket", "Supermarket"),
                PlaceType("shopping_mall", "Pusat perbelanjaan"),
                PlaceType("pharmacy", "Apotek"),
                PlaceType("marketplace", "Pasar tradisional")
            )
        ),
        PlaceTypeCategory(
            "Jasa & Perbaikan", listOf(
                PlaceType("car_repair", "Bengkel mobil"),
                PlaceType("laundry", "Usaha binatu / laundry"),
                PlaceType("beauty_salon", "Salon kecantikan"),
                PlaceType("electrician", "Instalasi listrik bangunan")
            )
        ),
        PlaceTypeCategory(
            "Akomodasi & Wisata", listOf(
                PlaceType("hotel", "Hotel"),
                PlaceType("lodging", "Penginapan lainnya"),
                PlaceType("guest_house", "Guest house / losmen"),
                PlaceType("camp_site", "Tempat berkemah"),
                PlaceType("tourist_attraction", "Atraksi wisata")
            )
        ),
        PlaceTypeCategory(
            "Pendidikan & Kesehatan", listOf(
                PlaceType("school", "Pendidikan dasar"),
                PlaceType("university", "Pendidikan tinggi"),
                PlaceType("college", "Perguruan tinggi"),
                PlaceType("hospital", "Rumah sakit umum"),
                PlaceType("clinic", "Klinik / praktik dokter")
            )
        ),
        PlaceTypeCategory(
            "Transportasi & Otomotif", listOf(
                PlaceType("fuel", "SPBU / Pom bensin"),
                PlaceType("car_rental", "Sewa mobil"),
                PlaceType("taxi", "Stand taksi"),
                PlaceType("parking", "Lahan parkir")
            )
        ),
        PlaceTypeCategory(
            "Keuangan & Pemerintahan", listOf(
                PlaceType("bank", "Bank"),
                PlaceType("post_office", "Kantor pos"),
                PlaceType("townhall", "Kantor pemerintah / balai kota"),
                PlaceType("police", "Kantor polisi")
            )
        )
    )

    private val selectedPlaceTypes = mutableSetOf<String>()

    @SuppressLint("InflateParams")
    fun show(currentSelection: String, onTypesSelected: (String) -> Unit) {
        setupSelectedTypes(currentSelection)

        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_place_types, null)

        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.place_types_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = PlaceTypeCategoryAdapter(placeTypeCategories, selectedPlaceTypes)

        createAndShowDialog(dialogView, onTypesSelected)
    }

    private fun setupSelectedTypes(currentSelection: String) {
        selectedPlaceTypes.clear()
        if (currentSelection.isNotEmpty()) {
            currentSelection.split(",").forEach {
                selectedPlaceTypes.add(it.trim())
            }
        }
    }

    private fun createAndShowDialog(dialogView: View, onTypesSelected: (String) -> Unit) {
        val dialog = AlertDialog.Builder(context)
            .setTitle("Pilih Jenis Tempat")
            .setView(dialogView)
            .setPositiveButton("Terapkan") { _, _ ->
                val result = selectedPlaceTypes.joinToString(", ")
                onTypesSelected(result)
            }
            .setNegativeButton("Batal", null)
            .create()

        dialog.show()
    }

    private inner class PlaceTypeCategoryAdapter(
        private val categories: List<PlaceTypeCategory>,
        private val selectedTypes: MutableSet<String>
    ) : RecyclerView.Adapter<PlaceTypeCategoryAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_place_type_category, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(categories[position])
        }

        override fun getItemCount(): Int = categories.size

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            private val categoryTitleView: TextView = view.findViewById(R.id.category_title)
            private val placeTypesContainer: ViewGroup =
                view.findViewById(R.id.place_types_container)

            fun bind(category: PlaceTypeCategory) {
                categoryTitleView.text = category.name
                placeTypesContainer.removeAllViews()
                addCheckBoxesForCategory(category)
            }

            @SuppressLint("SetTextI18n")
            private fun addCheckBoxesForCategory(category: PlaceTypeCategory) {
                for (placeType in category.placeTypes) {
                    val checkBox = CheckBox(itemView.context)
                    checkBox.text = "${placeType.name} (${placeType.description})"
                    checkBox.isChecked = selectedTypes.contains(placeType.id)
                    checkBox.setOnCheckedChangeListener { _, isChecked ->
                        if (isChecked) selectedTypes.add(placeType.id)
                        else selectedTypes.remove(placeType.id)
                    }
                    placeTypesContainer.addView(checkBox)
                }
            }
        }
    }

    data class PlaceTypeCategory(val name: String, val placeTypes: List<PlaceType>)

    data class PlaceType(val id: String, val description: String) {
        val name: String
            get() = id.replace("_", " ")
                .split(" ")
                .joinToString(" ") { it.replaceFirstChar(Char::titlecase) }
    }
}