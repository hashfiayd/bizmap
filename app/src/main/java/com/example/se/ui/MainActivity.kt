package com.example.se.ui

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.View.generateViewId
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.se.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.search.SearchView


class MainActivity : AppCompatActivity() {

    private val groupChipIds = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val chipGroup1: ChipGroup = findViewById(R.id.chipGroup)

        listOf(
            "Pekanbaru",
            "Dumai",
            "Bengkalis",
            "Indragiri Hilir",
            "Indragiri Hulu",
            "Kampar",
            "Kepulauan Meranti",
            "Kuantan Singingi",
            "Pelalawan",
            "Rokan Hilir",
            "Rokan Hulu",
            "Siak"
        )

        val groupChips = listOf(
            "Pertanian, Kehutanan dan Perikanan",
            "Pertambangan dan Penggalian",
            "Industri Pengolahan",
            "Pengadaan Listrik, Gas, Uap/Air Panas Dan Udara Dingin",
            "Treatment Air, Treatment Air Limbah, Treatment dan Pemulihan Material Sampah, dan Aktivitas Remediasi",
            "Konstruksi",
            "Perdagangan Besar Dan Eceran; Reparasi Dan Perawatan Mobil Dan Sepeda Motor",
            "Pengangkutan dan Pergudangan",
            "Penyediaan Akomodasi Dan Penyediaan Makan Minum",
            "Informasi Dan Komunikasi",
            "Aktivitas Keuangan dan Asuransi",
            "Real Estat",
            "Aktivitas Profesional, Ilmiah Dan Teknis",
            "Aktivitas Penyewaan dan Sewa Guna Usaha Tanpa Hak Opsi, Ketenagakerjaan, Agen Perjalanan dan Penunjang Usaha Lainnya",
            "Administrasi Pemerintahan, Pertahanan Dan Jaminan Sosial Wajib",
            "Pendidikan",
            "Aktivitas Kesehatan Manusia Dan Aktivitas Sosial",
            "Kesenian, Hiburan Dan Rekreasi",
            "Aktivitas Jasa Lainnya",
            "Aktivitas Rumah Tangga Sebagai Pemberi Kerja; Aktivitas Yang Menghasilkan Barang Dan Jasa Oleh Rumah Tangga yang Digunakan untuk Memenuhi Kebutuhan Sendiri",
            "Aktivitas Badan Internasional Dan Badan Ekstra Internasional Lainnya"
        )
        setupChipGroup(chipGroup1, groupChips, groupChipIds)

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        val searchBarChip = findViewById<LinearLayout>(R.id.search_chip)

        val searchView = findViewById<SearchView>(R.id.search_view)

        // Set the default fragment when the app launches
        if (savedInstanceState == null) {
            replaceFragment(MapsFragment())
            bottomNavigationView.selectedItemId = R.id.item_2
            searchBarChip.visibility =
                View.VISIBLE  // Changed from GONE to VISIBLE for initial maps display
        }

        searchView
            .editText
            .setOnEditorActionListener { v: TextView?, actionId: Int, event: KeyEvent? ->
                searchView.hide()
                false
            }


        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.item_1 -> {
                    replaceFragment(HisoryFragment())
                    searchBarChip.visibility = View.GONE
                    true
                }

                R.id.item_2 -> {
                    replaceFragment(MapsFragment())
                    searchBarChip.visibility = View.VISIBLE
                    true
                }

                R.id.item_3 -> {
                    replaceFragment(ProfileFragment())
                    searchBarChip.visibility = View.GONE
                    true
                }

                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun setupChipGroup(
        chipGroup: ChipGroup,
        chipNames: List<String>,
        chipIds: MutableList<Int>
    ) {
        chipGroup.isSingleSelection = true // Ensure only one chip can be selected

        for (name in chipNames) {
            val chip = Chip(this).apply {
                id = generateViewId() // Generate a unique ID
                text = name
                isCheckable = true
            }
            chipIds.add(chip.id) // Store the chip ID in the array
            chipGroup.addView(chip)
        }
    }

}