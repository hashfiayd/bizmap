package com.example.se.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.se.R
import com.example.se.data.model.LocationJson
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView

class LocationDetailBottomSheetFragment : BottomSheetDialogFragment() {

    companion object {
        private const val ARG_LOCATION = "location"

        fun newInstance(location: LocationJson): LocationDetailBottomSheetFragment {
            val fragment = LocationDetailBottomSheetFragment()
            val args = Bundle()

            // Konversi LocationJson ke Bundle
            args.putInt("id", location.id)
            args.putString("placeId", location.placeId)
            args.putString("placeName", location.placeName)
            args.putString("placeBusinessStatus", location.placeBusinessStatus)
            args.putString("placeAddress", location.placeAddress)
            args.putString("placeTypes", location.placeTypes)
            args.putString("placeLatitude", location.placeLatitude)
            args.putString("placeLongitude", location.placeLongitude)
            args.putString("category", location.category)
            args.putString("description", location.description)
            args.putString("updatedBy", location.updatedBy)
            args.putString("status", location.status)
            args.putString("source", location.source)
            args.putString("kecamatan", location.kecamatan)

            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_location_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ekstrak data lokasi dari argumen
        val args = requireArguments()
        val placeName = args.getString("placeName", "")
        val placeTypes = args.getString("placeTypes", "")
        val placeAddress = args.getString("placeAddress", "")
        val category = args.getString("category", "")
        val description = args.getString("description", "")
        val updatedBy = args.getString("updatedBy", "")
        val placeLatitude = args.getString("placeLatitude", "0.0")
        val placeLongitude = args.getString("placeLongitude", "0.0")
        val placeStatus = args.getString("status", "")
        val businessStatus = args.getString("placeBusinessStatus", "")
        val source = args.getString("source", "")
        args.getString("kecamatan", "")

        // Tampilkan data lokasi ke view
        view.findViewById<MaterialTextView>(R.id.title).text = placeName
        view.findViewById<MaterialTextView>(R.id.Latlong).text = "$placeLatitude, $placeLongitude"
        view.findViewById<MaterialTextView>(R.id.businessStatus).text = businessStatus
        view.findViewById<MaterialTextView>(R.id.spinner_Status).text = placeStatus
        view.findViewById<MaterialTextView>(R.id.type).text = placeTypes
        view.findViewById<MaterialTextView>(R.id.category).text = category
        view.findViewById<MaterialTextView>(R.id.address).text = placeAddress
        view.findViewById<MaterialTextView>(R.id.description).text = description
        view.findViewById<MaterialTextView>(R.id.uploadby).text = updatedBy
        view.findViewById<MaterialTextView>(R.id.source).text = source

        // Sembunyikan tombol update
        view.findViewById<MaterialButton>(R.id.update_button).visibility = View.GONE
    }
}