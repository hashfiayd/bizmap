package com.example.se.ui

import android.Manifest
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Point
import android.graphics.drawable.ColorDrawable
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.se.R
import com.example.se.adapter.PlaceTypesDialog
import com.example.se.adapter.SearchResultAdapter
import com.example.se.data.model.LocationJson
import com.example.se.data.model.UserManager
import com.example.se.viewmodel.MapsViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.search.SearchBar
import com.google.android.material.search.SearchView
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import com.google.maps.android.clustering.Cluster
import com.google.maps.android.clustering.ClusterItem
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

private var selectedMarker: Marker? = null

class MapsFragment : Fragment(), OnMapReadyCallback, GoogleMap.OnCameraIdleListener {
    private var mapView: MapView? = null
    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var viewModel: MapsViewModel
    private val markerMap = mutableMapOf<String, Marker>()
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<View>
    private lateinit var bottomSheetView: View
    private lateinit var bottomSheetContainer: ViewGroup
    private lateinit var titleTextView: TextView
    private lateinit var latlongTextView: TextView
    private lateinit var statusTextView: TextView
    private lateinit var typeTextView: TextView
    private lateinit var addressTextView: TextView
    private lateinit var uploadByTextView: TextView
    private lateinit var categoryTextView: TextView
    private lateinit var descriptionTextView: TextView
    private lateinit var sourceTextView: TextView
    private lateinit var businessStatusTextView: TextView
    private lateinit var searchBar: SearchBar
    private lateinit var searchView: SearchView
    private var searchResultsView: View? = null
    private var searchResultsRecyclerView: RecyclerView? = null
    private lateinit var clusterManager: ClusterManager<MyClusterItem>
    private lateinit var customClusterRenderer: MyClusterRenderer
    private var isInitialLoad = true
    private var isShowingSearchResults = false
    private lateinit var peekView: View
    private lateinit var peekTitleTextView: TextView
    private lateinit var searchChipLayout: View
    private var isBottomSheetExpanded = false
    private var lastCameraUpdateTime = 0L
    private var lastLoadedViewport: LatLngBounds? = null
    private var cameraUpdateHandler = Handler(Looper.getMainLooper())
    private var cameraUpdateRunnable: Runnable? = null
    private var isMapReady = false

    companion object {
        private const val BOTTOM_SHEET_HIDDEN = 0
        private const val BOTTOM_SHEET_COLLAPSED = 1
        private const val BOTTOM_SHEET_HALF_EXPANDED = 2
        private const val BOTTOM_SHEET_EXPANDED = 3
        private const val MIN_ZOOM_LEVEL = 10f
        private const val CAMERA_UPDATE_DELAY = 150L
        private const val MIN_DISTANCE_CHANGE = 200
        private const val VIEWPORT_BUFFER_FACTOR = 1.2
        private val PEKANBARU_BOUNDS = LatLngBounds(
            LatLng(0.41, 101.23),
            LatLng(0.76, 101.57)
        )
    }

    class MyClusterItem(
        private val position: LatLng,
        private val title: String,
        private val snippet: String,
        val placeId: String,
        val updatedAt: Long,
        val isValid: Boolean = true
    ) : ClusterItem {
        override fun getPosition(): LatLng = position
        override fun getTitle(): String = title
        override fun getSnippet(): String = snippet
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_maps, container, false)
        mapView = view.findViewById(R.id.mapView)
        mapView?.onCreate(savedInstanceState)
        val locateMeButton = view.findViewById<FloatingActionButton>(R.id.floating_action_button)
        locateMeButton.setOnClickListener { getUserLocation() }
        searchChipLayout = requireActivity().findViewById(R.id.search_chip)
        setupBottomSheet(view)
        initializeBottomSheetViews(view)

        return view
    }

    private fun setupBottomSheet(view: View) {
        bottomSheetView = view.findViewById(R.id.standard_bottom_sheet)
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetView)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        bottomSheetContainer = bottomSheetView.findViewById(R.id.bottom_sheet_container)
        peekView = layoutInflater.inflate(R.layout.bottom_sheet_peek, null)
        peekTitleTextView = peekView.findViewById(R.id.peek_title)
        bottomSheetBehavior.isFitToContents = true
        bottomSheetBehavior.addBottomSheetCallback(object :
            BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                when (newState) {
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        updateBottomSheetState(BOTTOM_SHEET_COLLAPSED)
                    }

                    BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                        updateBottomSheetState(BOTTOM_SHEET_HALF_EXPANDED)

                    }

                    BottomSheetBehavior.STATE_EXPANDED -> {
                        updateBottomSheetState(BOTTOM_SHEET_EXPANDED)
                    }

                    BottomSheetBehavior.STATE_HIDDEN -> {
                        updateBottomSheetState(BOTTOM_SHEET_HIDDEN)
                        clearSearch()
                    }
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
            }
        })
        bottomSheetBehavior.peekHeight =
            resources.getDimensionPixelSize(R.dimen.bottom_sheet_peek_height)
    }

    private fun initializeBottomSheetViews(view: View) {
        val bottomSheetView = view.findViewById<NestedScrollView>(R.id.standard_bottom_sheet)

        titleTextView = bottomSheetView.findViewById(R.id.title)
        latlongTextView = bottomSheetView.findViewById(R.id.Latlong)
        statusTextView = bottomSheetView.findViewById(R.id.spinner_Status)
        businessStatusTextView = bottomSheetView.findViewById(R.id.businessStatus)
        typeTextView = bottomSheetView.findViewById(R.id.type)
        addressTextView = bottomSheetView.findViewById(R.id.address)
        uploadByTextView = bottomSheetView.findViewById(R.id.uploadby)
        categoryTextView = bottomSheetView.findViewById(R.id.category)
        descriptionTextView = bottomSheetView.findViewById(R.id.description)
        sourceTextView = bottomSheetView.findViewById(R.id.source)
    }

    private fun updateBottomSheetState(state: Int) {
        when (state) {
            BOTTOM_SHEET_HIDDEN -> {
                requireView().findViewById<FloatingActionButton>(R.id.floating_action_button)?.visibility =
                    View.VISIBLE
                searchChipLayout.visibility = View.VISIBLE
                isBottomSheetExpanded = false
                peekView.visibility = View.VISIBLE
            }

            BOTTOM_SHEET_COLLAPSED -> {
                requireView().findViewById<FloatingActionButton>(R.id.floating_action_button)?.visibility =
                    View.VISIBLE
                searchChipLayout.visibility = View.VISIBLE
                peekView.visibility = View.VISIBLE

                if (viewModel.selectedLocation.value != null) {
                    peekTitleTextView.text = viewModel.selectedLocation.value?.placeName
                }

                isBottomSheetExpanded = false
            }

            BOTTOM_SHEET_HALF_EXPANDED -> {
                requireView().findViewById<FloatingActionButton>(R.id.floating_action_button)?.visibility =
                    View.GONE
                searchChipLayout.visibility = View.GONE
                peekView.visibility = View.GONE
                isBottomSheetExpanded = false
            }

            BOTTOM_SHEET_EXPANDED -> {
                requireView().findViewById<FloatingActionButton>(R.id.floating_action_button)?.visibility =
                    View.GONE
                searchChipLayout.visibility = View.GONE
                peekView.visibility = View.GONE
                isBottomSheetExpanded = true
            }
        }
    }

    private inner class MyClusterRenderer(
        context: Context,
        map: GoogleMap,
        clusterManager: ClusterManager<MyClusterItem>
    ) : DefaultClusterRenderer<MyClusterItem>(context, map, clusterManager) {
        private fun getMarkerDensityForZoom(zoom: Float): Float {
            return when {
                zoom > 18f -> resources.displayMetrics.density * 30
                zoom > 16f -> resources.displayMetrics.density * 40
                zoom > 14f -> resources.displayMetrics.density * 50
                zoom > 12f -> resources.displayMetrics.density * 60
                else -> resources.displayMetrics.density * 70
            }
        }

        private val visibleMarkers = mutableSetOf<String>()
        private var lastCameraPosition: CameraPosition? = null
        fun updateCameraPositionCache() {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                try {
                    lastCameraPosition = mMap.cameraPosition
                } catch (e: Exception) {
                    Log.e("MapsFragment", "Error caching camera position", e)
                }
            }
        }

        override fun onBeforeClusterItemRendered(
            item: MyClusterItem,
            markerOptions: MarkerOptions
        ) {
            val location = viewModel.getLocationByPlaceId(item.placeId)
            location?.let {
                markerOptions.icon(getMarkerIconForCategory(it.placeTypes, false))
                    .title(item.title)
                    .snippet(item.snippet)
                    .alpha(if (visibleMarkers.contains(item.placeId)) 1.0f else 0.5f)
            }
        }

        override fun onClusterItemRendered(clusterItem: MyClusterItem, marker: Marker) {
            super.onClusterItemRendered(clusterItem, marker)
            marker.tag = clusterItem.placeId
            markerMap[clusterItem.placeId] = marker
            marker.isVisible = visibleMarkers.contains(clusterItem.placeId) ||
                    (viewModel.selectedLocation.value?.placeId == clusterItem.placeId)
            if (viewModel.selectedLocation.value?.placeId == clusterItem.placeId) {
                marker.setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                marker.zIndex = 1.0f
                marker.alpha = 1.0f
                marker.isVisible = true
                selectedMarker = marker
            }
        }

        override fun shouldRenderAsCluster(cluster: Cluster<MyClusterItem>): Boolean {
            return false
        }

        fun calculateVisibleMarkers() {
            if (Looper.myLooper() != Looper.getMainLooper()) {
                Handler(Looper.getMainLooper()).post { calculateVisibleMarkers() }
                return
            }
            updateCameraPositionCache()

            val currentZoom = lastCameraPosition?.zoom ?: 15f
            val minDistance = getMarkerDensityForZoom(currentZoom)
            visibleMarkers.clear()
            val allItems = ArrayList(clusterManager.algorithm.items)
            allItems.sortByDescending { it.updatedAt }
            val markerPositions = mutableMapOf<String, Point>()
            val projectionSnapshot = mMap.projection
            for (item in allItems) {
                val screenPos = projectionSnapshot.toScreenLocation(item.position)
                markerPositions[item.placeId] = screenPos
            }

            val visibleRegion = projectionSnapshot.visibleRegion
            for (item in allItems) {
                if (!visibleRegion.latLngBounds.contains(item.position)) {
                    continue
                }

                val itemPos = markerPositions[item.placeId] ?: continue
                var tooClose = false
                for (visibleId in visibleMarkers) {
                    val visiblePos = markerPositions[visibleId] ?: continue

                    val distance = Math.sqrt(
                        Math.pow((itemPos.x - visiblePos.x).toDouble(), 2.0) +
                                Math.pow((itemPos.y - visiblePos.y).toDouble(), 2.0)
                    )

                    if (distance < minDistance) {
                        tooClose = true
                        break
                    }
                }
                if (!tooClose) {
                    visibleMarkers.add(item.placeId)
                }
            }

            viewModel.selectedLocation.value?.placeId?.let {
                visibleMarkers.add(it)
            }

            for ((placeId, marker) in markerMap) {
                val isSelected = viewModel.selectedLocation.value?.placeId == placeId
                val isVisible = visibleMarkers.contains(placeId) || isSelected

                marker.isVisible = isVisible

                if (isVisible && !isSelected) {
                    marker.alpha = 1.0f
                } else if (!isVisible) {
                    marker.alpha = 0.5f
                }
            }
        }
    }

    private fun setupClusterManager() {
        clusterManager = ClusterManager(requireContext(), mMap)
        customClusterRenderer = MyClusterRenderer(requireContext(), mMap, clusterManager)
        clusterManager.renderer = customClusterRenderer

        // Delegate marker events to the ClusterManager
        mMap.setOnMarkerClickListener(clusterManager)

        clusterManager.setOnClusterItemClickListener { item ->
            markerMap[item.placeId]?.let { handleMarkerClick(it) }
            true
        }

        mMap.setOnCameraIdleListener {
            clusterManager.onCameraIdle()
            (customClusterRenderer as? MyClusterRenderer)?.updateCameraPositionCache()

            val currentTime = System.currentTimeMillis()
            if (currentTime - lastCameraUpdateTime > CAMERA_UPDATE_DELAY) {
                handleCameraIdle()
                lastCameraUpdateTime = currentTime
            }
            handleCameraIdle()
        }

        // Listener untuk pergerakan kamera - hentikan load saat user bergerak
        mMap.setOnCameraMoveStartedListener {
            // Batalkan semua pending camera update
            cameraUpdateRunnable?.let { cameraUpdateHandler.removeCallbacks(it) }
        }

        // Saat kamera bergerak, perbarui zoom level di viewModel
        mMap.setOnCameraMoveListener {
            viewModel.setZoomLevel(mMap.cameraPosition.zoom)
        }
    }

    private fun showLocationDetailView() {
        val bottomSheetView =
            requireView().findViewById<NestedScrollView>(R.id.standard_bottom_sheet)
        val locationDetailsContainer =
            bottomSheetView.findViewById<LinearLayout>(R.id.location_details_container)
        locationDetailsContainer.visibility = View.VISIBLE

        searchResultsView?.let {
            it.visibility = View.GONE
        }

        val updateButton = bottomSheetView.findViewById<MaterialButton>(R.id.update_button)
        updateButton.setOnClickListener {
            val location = viewModel.selectedLocation.value
            if (location != null) {
                showEditMarkerDialog(location)
            }
        }

        val bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetView)
        bottomSheetBehavior.isDraggable = true
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED

        setupNavigationButton()

        isShowingSearchResults = false
    }

    private fun updateBottomSheetContent(location: LocationJson) {
        peekTitleTextView.text = location.placeName

        if (!::titleTextView.isInitialized) {
            val bottomSheetView =
                requireView().findViewById<NestedScrollView>(R.id.standard_bottom_sheet)
            titleTextView = bottomSheetView.findViewById(R.id.title)
            latlongTextView = bottomSheetView.findViewById(R.id.Latlong)
            statusTextView = bottomSheetView.findViewById(R.id.spinner_Status)
            businessStatusTextView = bottomSheetView.findViewById(R.id.businessStatus)
            typeTextView = bottomSheetView.findViewById(R.id.type)
            addressTextView = bottomSheetView.findViewById(R.id.address)
            uploadByTextView = bottomSheetView.findViewById(R.id.uploadby)
            categoryTextView = bottomSheetView.findViewById(R.id.category)
            descriptionTextView = bottomSheetView.findViewById(R.id.description)
            sourceTextView = bottomSheetView.findViewById(R.id.source)
        }

        titleTextView.text = location.placeName
        latlongTextView.text = "${location.placeLatitude}, ${location.placeLongitude}"
        statusTextView.text = location.status
        businessStatusTextView.text = location.placeBusinessStatus
        typeTextView.text = formatTypes(location.placeTypes)
        addressTextView.text = location.placeAddress
        uploadByTextView.text = location.updatedBy
        categoryTextView.text = location.category
        descriptionTextView.text = location.description
        sourceTextView.text = location.source
    }

    private fun navigateToLocation(location: LocationJson) {
        try {
            val latitude = location.placeLatitude.toDouble()
            val longitude = location.placeLongitude.toDouble()
            val latLng = LatLng(latitude, longitude)

            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

            if (selectedMarker != null) {
                val previousPlaceId = selectedMarker?.tag as? String
                if (previousPlaceId != null && previousPlaceId != location.placeId) {
                    val previousLocation = viewModel.getLocationByPlaceId(previousPlaceId)
                    if (previousLocation != null) {
                        selectedMarker?.setIcon(
                            getMarkerIconForCategory(
                                previousLocation.placeTypes,
                                false
                            )
                        )
                        selectedMarker?.zIndex = 0.0f
                        selectedMarker?.alpha = 0.8f
                    }
                }
            }

            markerMap[location.placeId]?.let { marker ->
                marker.setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                marker.zIndex = 1.0f
                marker.alpha = 1.0f
                selectedMarker = marker
                handleMarkerClick(marker)
            } ?: run {
                val newMarker = mMap.addMarker(
                    MarkerOptions()
                        .position(latLng)
                        .title(location.placeName)
                        .snippet(location.placeAddress)
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                        .zIndex(1.0f)
                        .alpha(1.0f)
                )
                newMarker?.tag = location.placeId
                newMarker?.let {
                    markerMap[location.placeId] = it
                    selectedMarker = it
                }
                viewModel.selectLocation(location.placeId)
            }
            searchBar.setText(location.placeName)
            searchBar.menu.findItem(R.id.action_clear).isVisible = true

            if (isShowingSearchResults) {
                showLocationDetailView()
            }

        } catch (e: NumberFormatException) {
            Log.e("MapsFragment", "Invalid coordinates for location: ${location.placeId}", e)
            Toast.makeText(requireContext(), "Invalid location coordinates", Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun handleMarkerClick(marker: Marker): Boolean {
        val placeId = marker.tag as? String ?: return false

        if (selectedMarker != null && selectedMarker != marker) {
            val previousPlaceId = selectedMarker?.tag as? String
            if (previousPlaceId != null) {
                val previousLocation = viewModel.getLocationByPlaceId(previousPlaceId)
                if (previousLocation != null) {
                    // Revert to category-specific icon
                    selectedMarker?.setIcon(
                        getMarkerIconForCategory(
                            previousLocation.placeTypes,
                            false
                        )
                    )
                    selectedMarker?.zIndex = 0.0f
                    selectedMarker?.alpha = 0.8f
                }
            }
        }
        marker.setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
        marker.zIndex = 1.0f
        marker.alpha = 1.0f
        selectedMarker = marker
        if (isShowingSearchResults) {
            showLocationDetailView()
        }

        viewModel.selectLocation(placeId)

        val editButton = bottomSheetView.findViewById<Button>(R.id.update_button)
        editButton?.visibility = View.VISIBLE
        editButton?.setOnClickListener {
            val location = viewModel.getLocationByPlaceId(placeId)
            if (location != null) {
                showEditMarkerDialog(location)
            }
        }

        val navigationButton = bottomSheetView.findViewById<Button>(R.id.navigation_button)
        navigationButton?.visibility = View.VISIBLE
        navigationButton?.setOnClickListener {
            val location = viewModel.getLocationByPlaceId(placeId)
            if (location != null) {
                navigateToSelectedLocation(location)
            }
        }

        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
        bottomSheetBehavior.isDraggable = true

        return true
    }

    private fun handleCameraIdle() {
        cameraUpdateRunnable?.let { cameraUpdateHandler.removeCallbacks(it) }
        cameraUpdateRunnable = Runnable {
            val currentBounds = mMap.projection.visibleRegion.latLngBounds
            val currentZoom = mMap.cameraPosition.zoom
            viewModel.setZoomLevel(currentZoom)

            if (shouldReloadViewport(currentBounds)) {
                val expandedBounds = getExpandedBounds(currentBounds)
                viewModel.loadLocationsInViewport(expandedBounds)
                lastLoadedViewport = currentBounds
                (customClusterRenderer as? MyClusterRenderer)?.calculateVisibleMarkers()
            } else {
                (customClusterRenderer as? MyClusterRenderer)?.calculateVisibleMarkers()
            }
        }

        cameraUpdateHandler.postDelayed(cameraUpdateRunnable!!, CAMERA_UPDATE_DELAY)
    }

    private fun shouldReloadViewport(currentBounds: LatLngBounds): Boolean {
        // Jika belum ada viewport yang dimuat, maka harus reload
        if (lastLoadedViewport == null) return true

        val lastBounds = lastLoadedViewport!!

        // Periksa perubahan signifikan pada batas viewport
        val distanceSW = calculateDistance(
            lastBounds.southwest.latitude,
            lastBounds.southwest.longitude,
            currentBounds.southwest.latitude,
            currentBounds.southwest.longitude
        )

        val distanceNE = calculateDistance(
            lastBounds.northeast.latitude,
            lastBounds.northeast.longitude,
            currentBounds.northeast.latitude,
            currentBounds.northeast.longitude
        )

        // Reload jika salah satu sudut bergeser lebih dari threshold
        return distanceSW > MIN_DISTANCE_CHANGE || distanceNE > MIN_DISTANCE_CHANGE
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0]
    }


    private fun showSearchResultsView(locations: List<LocationJson>) {
        val bottomSheetView =
            requireView().findViewById<NestedScrollView>(R.id.standard_bottom_sheet)
        val bottomSheetContainer =
            bottomSheetView.findViewById<LinearLayout>(R.id.bottom_sheet_container)
        searchResultsView?.let {
            bottomSheetContainer.removeView(it)
        }

        val locationDetailsContainer =
            bottomSheetView.findViewById<LinearLayout>(R.id.location_details_container)
        locationDetailsContainer.visibility = View.GONE
        searchResultsView = layoutInflater.inflate(R.layout.layout_search_result, null)
        bottomSheetContainer.addView(searchResultsView)
        val titleView = searchResultsView?.findViewById<TextView>(R.id.search_results_title)
        titleView?.text = "Search Results (${locations.size})"
        searchResultsRecyclerView = searchResultsView?.findViewById(R.id.search_results_recycler)
        searchResultsRecyclerView?.layoutManager = LinearLayoutManager(requireContext())

        val adapter = SearchResultAdapter(locations) { location ->
            searchBar.setText(location.placeName)
            searchView.hide()

            navigateToLocation(location)

            searchBar.setNavigationIcon(R.drawable.ic_search)
            searchBar.setNavigationOnClickListener {
                searchBar.setText("")
                searchBar.setNavigationIcon(R.drawable.ic_search)
                searchBar.setNavigationOnClickListener {
                    if (searchView.isShowing) searchView.hide() else searchView.show()
                }
                viewModel.clearSelectedLocation()
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                viewModel.getUserLocation()?.let { userLatLng ->
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                    viewModel.loadNearbyLocations(userLatLng)
                }
            }
        }
        searchResultsRecyclerView?.adapter = adapter
        val closeButton = searchResultsView?.findViewById<Button>(R.id.action_clear)
        closeButton?.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        if (locations.isEmpty()) {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
            val emptyView = searchResultsView?.findViewById<TextView>(R.id.empty_results_message)
            if (emptyView == null) {
                val textView = TextView(requireContext())
                textView.id = R.id.empty_results_message
                textView.text = "No results found"
                textView.textSize = 16f
                textView.gravity = Gravity.CENTER
                textView.setPadding(16, 32, 16, 32)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(16, 16, 16, 16)
                textView.layoutParams = params

                val titleIndex = (searchResultsView as ViewGroup).indexOfChild(titleView)
                (searchResultsView as ViewGroup).addView(textView, titleIndex + 1)
            } else {
                emptyView.visibility = View.VISIBLE
            }
            searchResultsRecyclerView?.visibility = View.GONE
        } else {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
            searchResultsRecyclerView?.visibility = View.VISIBLE
        }
        bottomSheetBehavior.isDraggable = true
        bottomSheetBehavior.addBottomSheetCallback(object :
            BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                when (newState) {
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        searchBar.visibility = View.GONE
                        searchChipLayout.visibility = View.GONE
                    }

                    BottomSheetBehavior.STATE_COLLAPSED, BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                        searchBar.visibility = View.VISIBLE
                        searchChipLayout.visibility = View.VISIBLE
                    }
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                if (slideOffset > 0.8f) {
                    val alpha = (1 - ((slideOffset - 0.8f) * 5f)).coerceIn(0f, 1f)
                    searchBar.alpha = alpha
                } else {
                    searchBar.alpha = 1f
                }
            }
        })

        isShowingSearchResults = true
    }

    private fun setupChipListeners() {
        val chipGroup = requireActivity().findViewById<ChipGroup>(R.id.chipGroup)

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val selectedChip = group.findViewById<Chip>(checkedIds[0])
                val category = selectedChip.text.toString()
                performSearch(category)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MapsViewModel::class.java]
        setupObservers()
        setupSearch()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        mapView?.getMapAsync(this)
        checkLocationPermission()
        setupChipListeners()
    }

    private fun setupObservers() {
        viewModel.locations.observe(viewLifecycleOwner) { locations ->
            updateMapMarkers(locations)
            if (isShowingSearchResults || viewModel.isFromSearch()) {
                showSearchResultsView(locations)
            }
        }

        viewModel.selectedLocation.observe(viewLifecycleOwner) { location ->
            if (location != null) {
                if (isShowingSearchResults) {
                    showLocationDetailView()
                }
                updateBottomSheetContent(location)
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
                bottomSheetBehavior.isDraggable = true
            } else if (!isShowingSearchResults) {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                bottomSheetBehavior.isDraggable = true
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { /* ... */ }
        viewModel.errorMessage.observe(viewLifecycleOwner) {
            it?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearErrorMessage()
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        try {
            val success = mMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(
                    requireContext(),
                    R.raw.map_style
                )
            )
            if (!success) {
                Log.e("MapsFragment", "Style parsing failed")
            }
        } catch (e: Resources.NotFoundException) {
            Log.e("MapsFragment", "Can't find style. Error: ", e)
        }

        mMap.apply {
            uiSettings.isZoomControlsEnabled = true
            uiSettings.isMyLocationButtonEnabled = false
            isTrafficEnabled = false
            mapType = GoogleMap.MAP_TYPE_NORMAL
            setMinZoomPreference(MIN_ZOOM_LEVEL)
        }
        setupClusterManager()

        mMap.setOnMapLoadedCallback {
            // 1. Set zoom level
            viewModel.setZoomLevel(mMap.cameraPosition.zoom)

            // 2. Ambil lastLocation user
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val userLatLng = LatLng(it.latitude, it.longitude)
                    // Set LiveData userLocation
                    viewModel.setUserLocation(userLatLng)
                    // Pusatkan kamera
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                    // Load data berdasarkan jarak ke user
                    viewModel.loadNearbyLocations(userLatLng)
                }
            }
        }

        mMap.setOnMapClickListener { latLng ->
            if (PEKANBARU_BOUNDS.contains(latLng)) {
                showAddMarkerDialog(latLng)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Maaf, Anda hanya dapat menambah data di dalam area Pekanbaru",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        getUserLocation()
        isMapReady = true
        viewModel.locations.value?.let { locations ->
            updateMapMarkers(locations)
        }
    }

    private fun getExpandedBounds(bounds: LatLngBounds): LatLngBounds {
        bounds.center
        val latSpan = bounds.northeast.latitude - bounds.southwest.latitude
        val lngSpan = bounds.northeast.longitude - bounds.southwest.longitude

        val bufferLat = latSpan * (VIEWPORT_BUFFER_FACTOR - 1.0) / 2f
        val bufferLng = lngSpan * (VIEWPORT_BUFFER_FACTOR - 1.0) / 2

        return LatLngBounds(
            LatLng(bounds.southwest.latitude - bufferLat, bounds.southwest.longitude - bufferLng),
            LatLng(bounds.northeast.latitude + bufferLat, bounds.northeast.longitude + bufferLng)
        )
    }

    override fun onCameraIdle() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Handler(Looper.getMainLooper()).post { onCameraIdle() }
            return
        }

        customClusterRenderer.updateCameraPositionCache()

        if (!isInitialLoad) {
            val bounds = mMap.projection.visibleRegion.latLngBounds
            val center = bounds.center
            viewModel.loadNearbyLocations(center)
        } else {
            isInitialLoad = false
        }
        customClusterRenderer.calculateVisibleMarkers()
    }

    private fun showAddMarkerDialog(latLng: LatLng) {
        if (!PEKANBARU_BOUNDS.contains(latLng)) {
            Toast.makeText(
                requireContext(),
                "Lokasi di luar Pekanbaru tidak diizinkan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_edit_marker)
        dialog.window?.apply {

            setLayout(
                (resources.displayMetrics.widthPixels * 0.9).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        dialog.setCancelable(true)
        dialog.findViewById<MaterialTextView>(R.id.dialog_title).text = "Add New Place"
        dialog.findViewById<MaterialTextView>(R.id.text_coordinates).text =
            "Coordinates: ${latLng.latitude}, ${latLng.longitude}"
        dialog.findViewById<View>(R.id.status_dropdown_layout).visibility = View.GONE
        dialog.findViewById<LinearLayout>(R.id.address_display_layout).visibility = View.GONE
        val addressEdit = dialog.findViewById<TextInputEditText>(R.id.edit_place_address)
        addressEdit.isEnabled = false
        addressEdit.setText("Fetching address...")
        val loading = dialog.findViewById<CircularProgressIndicator>(R.id.address_loading_indicator)
        loading.visibility = View.VISIBLE
        setupCategoryDropdown(dialog)
        val typesInput = dialog.findViewById<TextInputEditText>(R.id.edit_place_types)
        typesInput.apply {
            isFocusable = false
            isClickable = true
            setOnClickListener {
                PlaceTypesDialog(requireContext())
                    .show(text.toString()) { selected -> setText(selected) }
            }
        }
        getAddressFromCoordinates(latLng.latitude, latLng.longitude) { address ->
            addressEdit.setText(address)
            addressEdit.isEnabled = true
            loading.visibility = View.GONE
        }
        dialog.findViewById<MaterialButton>(R.id.button_cancel).setOnClickListener {
            dialog.dismiss()
        }
        dialog.findViewById<MaterialButton>(R.id.button_save).setOnClickListener {
            val name =
                dialog.findViewById<TextInputEditText>(R.id.edit_place_name).text.toString().trim()
            val category =
                dialog.findViewById<MaterialAutoCompleteTextView>(R.id.category_dropdown).text.toString()
            val types = typesInput.text.toString().trim()
            val description =
                dialog.findViewById<TextInputEditText>(R.id.edit_place_description).text.toString()
                    .trim()
            val address = addressEdit.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val newId = "custom_${System.currentTimeMillis()}"
            val newLoc = LocationJson(
                id = 0,
                placeId = newId,
                placeName = name,
                placeBusinessStatus = "OPERATIONAL",
                placeAddress = address,
                placeTypes = types,
                placeLatitude = latLng.latitude.toString(),
                placeLongitude = latLng.longitude.toString(),
                category = category,
                description = description,
                updatedBy = UserManager.getCurrentUsername() ?: "System",
                status = "Baru",
                kecamatan = "",
                source = "User"
            )
            viewModel.addLocation(newLoc)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun getAddressFromCoordinates(
        latitude: Double,
        longitude: Double,
        callback: (String) -> Unit
    ) {
        val mainHandler = Handler(Looper.getMainLooper())
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val url =
                    URL("https://nominatim.openstreetmap.org/reverse?format=json&lat=$latitude&lon=$longitude&zoom=18&addressdetails=1")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", "YourAppName")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val response = StringBuilder()
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        response.append(line)
                    }
                    reader.close()
                    val jsonObject = JSONObject(response.toString())
                    val address = jsonObject.getString("display_name")
                    mainHandler.post {
                        callback(address)
                    }
                } else {
                    mainHandler.post {
                        callback("")
                    }
                }
                connection.disconnect()
            } catch (e: Exception) {
                Log.e("MapsFragment", "Error getting address", e)
                mainHandler.post {
                    callback("Error: ${e.message}")
                }
            }
        }
    }

    private fun setupDropdowns(dialogView: Dialog) {
        setupStatusDropdown(dialogView)
        setupCategoryDropdown(dialogView)
    }

    private fun setupStatusDropdown(dialogView: Dialog) {
        val statusDropdown = dialogView.findViewById<AutoCompleteTextView>(R.id.status_dropdown)
        val statusItems = arrayOf("Aktif", "Tutup", "Tidak Ditemukan")
        val statusAdapter = ArrayAdapter(requireContext(), R.layout.dropdown_item, statusItems)
        statusDropdown.setAdapter(statusAdapter)
    }

    private fun setupCategoryDropdown(dialogView: Dialog) {
        val categoryDropdown = dialogView.findViewById<AutoCompleteTextView>(R.id.category_dropdown)
        val categoryItems = arrayOf(
            " A: Pertanian, Kehutanan dan Perikanan",
            " B: Pertambangan dan Penggalian",
            " C: Industri Pengolahan",
            " D: Pengadaan Listrik, Gas, Uap/Air Panas dan Udara Dingin",
            " E: Treatment Air, Treatment Air Limbah, Treatment dan Pemulihan Material Sampah, dan Aktivitas Remediasi",
            " F: Konstruksi",
            " G: Perdagangan Besar dan Eceran; Reparasi dan Perawatan Mobil dan Sepeda Motor",
            " H: Pengangkutan dan Pergudangan",
            " I: Penyediaan Akomodasi dan Penyediaan Makan Minum",
            " J: Informasi dan Komunikasi",
            " K: Aktivitas Keuangan dan Asuransi",
            " L: Real Estat",
            " M: Aktivitas Profesional, Ilmiah, dan Teknis",
            " N: Aktivitas Penyewaan dan Sewa Guna Usaha Tanpa Hak Opsi, Ketenagakerjaan, Agen Perjalanan, dan Penunjang Usaha Lainnya",
            " O: Administrasi Pemerintahan, Pertahanan, dan Jaminan Sosial Wajib",
            " P: Pendidikan",
            " Q: Aktivitas Kesehatan Manusia dan Aktivitas Sosial",
            " R: Kesenian, Hiburan, dan Rekreasi",
            " S: Aktivitas Jasa Lainnya",
            " T: Aktivitas Rumah Tangga sebagai Pemberi Kerja; Aktivitas yang Menghasilkan Barang dan Jasa oleh Rumah Tangga yang Digunakan untuk Memenuhi Kebutuhan Sendiri",
            " U: Aktivitas Badan Internasional dan Badan Ekstra Internasional Lainnya"
        )
        val categoryAdapter = ArrayAdapter(requireContext(), R.layout.dropdown_item, categoryItems)
        categoryDropdown.setAdapter(categoryAdapter)
    }

    private fun showEditMarkerDialog(location: LocationJson) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_edit_marker)
        dialog.window?.apply {
            // Make dialog wider - use most of screen width
            setLayout(
                (resources.displayMetrics.widthPixels * 0.9).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        dialog.setCancelable(true)
        setupDropdowns(dialog)
        val nameEdit = dialog.findViewById<TextInputEditText>(R.id.edit_place_name)
        val statusDrop = dialog.findViewById<MaterialAutoCompleteTextView>(R.id.status_dropdown)
        val catDrop = dialog.findViewById<MaterialAutoCompleteTextView>(R.id.category_dropdown)
        val addressEdit = dialog.findViewById<TextInputEditText>(R.id.edit_place_address)
        val descEdit = dialog.findViewById<TextInputEditText>(R.id.edit_place_description)
        val typesInput = dialog.findViewById<TextInputEditText>(R.id.edit_place_types)
        dialog.findViewById<MaterialTextView>(R.id.dialog_title).text = "Edit Location"
        dialog.findViewById<MaterialTextView>(R.id.text_coordinates).text =
            "Coordinates: ${location.placeLatitude}, ${location.placeLongitude}"
        nameEdit.setText(location.placeName)
        statusDrop.setText(location.status, false)
        catDrop.setText(location.category, false)
        addressEdit.setText(location.placeAddress)
        descEdit.setText(location.description)
        typesInput.apply {
            setText(location.placeTypes)
            isFocusable = false
            isClickable = true
            setOnClickListener {
                PlaceTypesDialog(requireContext())
                    .show(text.toString()) { sel -> setText(sel) }
            }
        }
        dialog.findViewById<CircularProgressIndicator>(R.id.address_loading_indicator).visibility =
            View.GONE
        dialog.findViewById<MaterialButton>(R.id.button_cancel).setOnClickListener {
            dialog.dismiss()
        }
        dialog.findViewById<MaterialButton>(R.id.button_save).setOnClickListener {
            val updatedLoc = location.copy(
                placeName = nameEdit.text.toString().trim(),
                status = statusDrop.text.toString(),
                category = catDrop.text.toString(),
                placeAddress = addressEdit.text.toString().trim(),
                description = descEdit.text.toString().trim(),
                placeTypes = typesInput.text.toString().trim(),
                updatedBy = UserManager.getCurrentUsername() ?: "System"
            )
            viewModel.updateLocation(updatedLoc)
            markerMap[location.placeId]?.apply {
                title = updatedLoc.placeName
                snippet = updatedLoc.placeAddress
            }
            Toast.makeText(requireContext(), "Data berhasil diperbarui", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun formatTypes(types: String): String {
        return types.split(",")
            .joinToString(", ") { it.trim().replace("_", " ").capitalize() }
    }

    private fun getUserLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mMap.isMyLocationEnabled = true

            val locationRequest = LocationRequest.create().apply {
                priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                interval = 10000
                fastestInterval = 5000
                smallestDisplacement = 20f
            }

            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    locationResult.lastLocation?.let { location ->
                        val userLatLng = LatLng(location.latitude, location.longitude)
                        viewModel.setUserLocation(userLatLng)

                        if (!viewModel.isFromSearch()) {
                            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                        }
                    }
                }
            }
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val userLatLng = LatLng(it.latitude, it.longitude)
                    viewModel.setUserLocation(userLatLng)
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                    viewModel.loadNearbyLocations(userLatLng)
                }
            }

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } else {
            checkLocationPermission()
        }
    }

    private fun updateMapMarkers(locations: List<LocationJson>) {
        if (!isMapReady) {
            return
        }
        val existingPlaceIds = mutableSetOf<String>()
        clusterManager.algorithm.items.forEach {
            existingPlaceIds.add(it.placeId)
        }
        var newMarkersCount = 0

        locations.forEach { loc ->
            if (!existingPlaceIds.contains(loc.placeId)) {
                val position = LatLng(
                    loc.placeLatitude.toDouble(),
                    loc.placeLongitude.toDouble()
                )
                val item = MyClusterItem(
                    position,
                    loc.placeName,
                    loc.placeAddress,
                    loc.placeId,
                    loc.updatedAt,
                    loc.isActive
                )
                clusterManager.addItem(item)
                newMarkersCount++
            }
        }
        if (newMarkersCount > 0) {
            clusterManager.cluster()
            Log.d("MapsFragment", "Added $newMarkersCount new landmarks to map")
        }
        (customClusterRenderer as? MyClusterRenderer)?.calculateVisibleMarkers()
    }

    private fun getBitmapFromVector(
        vectorResId: Int,
        color: Int? = null,
        scaleFactor: Float = 1.5f
    ): BitmapDescriptor {
        val vectorDrawable = ResourcesCompat.getDrawable(resources, vectorResId, null)
        vectorDrawable?.let {
            if (color != null) {
                DrawableCompat.setTint(it, color)
            }
            val width = (it.intrinsicWidth * scaleFactor).toInt()
            val height = (it.intrinsicHeight * scaleFactor).toInt()
            val bitmap = Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            it.setBounds(0, 0, width, height)
            it.draw(canvas)
            return BitmapDescriptorFactory.fromBitmap(bitmap)
        }
        return BitmapDescriptorFactory.defaultMarker()
    }

    private fun getMarkerIconForCategory(
        placeTypes: String,
        isSelected: Boolean
    ): BitmapDescriptor {
        val normalizedCategory = placeTypes.lowercase().trim()
        val iconResId = when {
            normalizedCategory.contains("restaurant") || normalizedCategory.contains("food") ->
                R.drawable.ic_restaurant

            normalizedCategory.contains("cafe") ->
                R.drawable.ic_cafe

            normalizedCategory.contains("hotel") || normalizedCategory.contains("lodging") ->
                R.drawable.ic_hotel

            normalizedCategory.contains("shopping") || normalizedCategory.contains("store") ->
                R.drawable.ic_shopping

            normalizedCategory.contains("hospital") || normalizedCategory.contains("health") ->
                R.drawable.ic_hospital

            normalizedCategory.contains("school") || normalizedCategory.contains("education") ->
                R.drawable.ic_school

            normalizedCategory.contains("bank") || normalizedCategory.contains("finance") || normalizedCategory.contains(
                "asuransi"
            ) ->
                R.drawable.ic_bank

            normalizedCategory.contains("spbu") || normalizedCategory.contains("pom bensin") ->
                R.drawable.ic_gas_station

            normalizedCategory.contains("bengkel") || normalizedCategory.contains("reparasi") ->
                R.drawable.ic_repair

            normalizedCategory.contains("rekreasi") || normalizedCategory.contains("hiburan") || normalizedCategory.contains(
                "kesenian"
            ) ->
                R.drawable.ic_recreation

            normalizedCategory.contains("pemerintahan") || normalizedCategory.contains("administrasi") ->
                R.drawable.ic_government

            normalizedCategory.contains("ketenagakerjaan") ->
                R.drawable.ic_ketenagakerjaan

            normalizedCategory.contains("travel") || normalizedCategory.contains("rental") ->
                R.drawable.ic_rentcar

            normalizedCategory.contains("real estate") ->
                R.drawable.ic_realestate

            normalizedCategory.contains("komunikasi") || normalizedCategory.contains("informasi") || normalizedCategory.contains(
                "telepon"
            ) ->
                R.drawable.ic_telecomunication

            normalizedCategory.contains("logistik") || normalizedCategory.contains("logistic") || normalizedCategory.contains(
                "kurir"
            ) || normalizedCategory.contains("gudang") ->
                R.drawable.ic_logistic

            normalizedCategory.contains("konstruksi") ->
                R.drawable.ic_construction

            normalizedCategory.contains("limbah") || normalizedCategory.contains("remediasi") ->
                R.drawable.ic_recycle

            normalizedCategory.contains("listrik") || normalizedCategory.contains("air") || normalizedCategory.contains(
                "gas"
            ) ->
                R.drawable.ic_listrik

            normalizedCategory.contains("pertanian") || normalizedCategory.contains("perkebunan") ->
                R.drawable.ic_agriculture

            normalizedCategory.contains("kehutanan") ->
                R.drawable.ic_forest

            normalizedCategory.contains("perikanan") ->
                R.drawable.ic_fishery

            normalizedCategory.contains("perminyakan") || normalizedCategory.contains("kilang") ->
                R.drawable.ic_perminyakan

            normalizedCategory.contains("pengolahan") || normalizedCategory.contains("manufaktur") ->
                R.drawable.ic_manufaktur

            normalizedCategory.contains("tambang") || normalizedCategory.contains("pertambangan") || normalizedCategory.contains(
                "penggalian"
            ) ->
                R.drawable.ic_pertambangan

            else -> R.drawable.ic_place_unknown
        }
        val color = if (isSelected) {
            ContextCompat.getColor(requireContext(), R.color.selected_marker_color)
        } else {
            when {
                normalizedCategory.contains("restaurant") || normalizedCategory.contains("food") ->
                    ContextCompat.getColor(requireContext(), R.color.restaurant_marker_color)

                normalizedCategory.contains("cafe") ->
                    ContextCompat.getColor(requireContext(), R.color.cafe_marker_color)

                normalizedCategory.contains("hotel") || normalizedCategory.contains("lodging") ->
                    ContextCompat.getColor(requireContext(), R.color.hotel_marker_color)

                normalizedCategory.contains("shopping") || normalizedCategory.contains("store") ->
                    ContextCompat.getColor(requireContext(), R.color.shopping_marker_color)

                normalizedCategory.contains("park") || normalizedCategory.contains("nature") ->
                    ContextCompat.getColor(requireContext(), R.color.park_marker_color)

                normalizedCategory.contains("hospital") || normalizedCategory.contains("health") ->
                    ContextCompat.getColor(requireContext(), R.color.hospital_marker_color)

                normalizedCategory.contains("school") || normalizedCategory.contains("education") ->
                    ContextCompat.getColor(requireContext(), R.color.school_marker_color)

                normalizedCategory.contains("bank") || normalizedCategory.contains("finance") ->
                    ContextCompat.getColor(requireContext(), R.color.bank_marker_color)


                else -> ContextCompat.getColor(requireContext(), R.color.default_marker_color)
            }
        }

        val originalBitmap = BitmapFactory.decodeResource(context?.resources, iconResId)
        val targetSize = if (isSelected) 96 else 64
        val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, targetSize, targetSize, true)
        return BitmapDescriptorFactory.fromBitmap(scaledBitmap)
        return getBitmapFromVector(iconResId, color)
    }

    private fun setupSearch() {
        searchBar = requireActivity().findViewById(R.id.search_bar)
        searchView = requireActivity().findViewById(R.id.search_view)
        searchBar.menu.clear()
        searchBar.setNavigationIcon(R.drawable.ic_search)
        searchBar.inflateMenu(R.menu.search_menu)
        val clearMenuItem = searchBar.menu.findItem(R.id.action_clear)
        clearMenuItem.isVisible = false
        searchBar.setNavigationOnClickListener {
            if (searchView.isShowing) {
                searchView.hide()
            } else {
                searchView.show()
            }
        }
        searchBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_clear -> {
                    clearSearch()
                    true
                }

                else -> false
            }
        }
        searchView.addTransitionListener { _, _, newState ->
            when (newState) {
                SearchView.TransitionState.SHOWING -> {
                    searchBar.setNavigationIcon(R.drawable.arrow_back)
                }

                SearchView.TransitionState.HIDDEN -> {
                    if (searchBar.text.isNotEmpty()) {
                        searchBar.setNavigationIcon(R.drawable.ic_search)
                        clearMenuItem.isVisible = true
                    } else {
                        searchBar.setNavigationIcon(R.drawable.ic_search)
                        clearMenuItem.isVisible = false
                    }
                }

                else -> { /* Ignore other states */
                }
            }
        }

        searchView.editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                clearMenuItem.isVisible = !s.isNullOrEmpty()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        searchView.editText.setOnEditorActionListener { _, _, _ ->
            val query = searchView.text.toString()
            if (query.isNotEmpty()) {
                performSearch(query)
                searchView.hide()
            }
            true
        }
    }

    private fun performSearch(query: String) {
        viewModel.searchLocations(query)
        searchBar.setText(query)
        searchBar.menu.findItem(R.id.action_clear).isVisible = true
        Toast.makeText(requireContext(), "Searching for: $query", Toast.LENGTH_SHORT).show()
    }

    private fun clearSearch() {
        selectedMarker?.let { marker ->
            val previousPlaceId = marker.tag as? String
            previousPlaceId?.let { pid ->
                val prevLoc = viewModel.getLocationByPlaceId(pid)
                if (prevLoc != null) {
                    marker.setIcon(getMarkerIconForCategory(prevLoc.placeTypes, false))
                    marker.zIndex = 0.0f
                    marker.alpha = 0.8f
                }
            }
            selectedMarker = null
        }
        searchBar.setText("")
        searchBar.menu.findItem(R.id.action_clear).isVisible = false
        viewModel.clearSelectedLocation()
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
    }


    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1001
            )
        }
    }

    private fun setupNavigationButton() {
        val navigationButton = bottomSheetView.findViewById<MaterialButton>(R.id.navigation_button)
        navigationButton?.setOnClickListener {
            val location = viewModel.selectedLocation.value
            if (location != null) {
                navigateToSelectedLocation(location)
            } else {
                Toast.makeText(requireContext(), "No location selected", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateToSelectedLocation(location: LocationJson) {
        try {
            val latitude = location.placeLatitude.toDouble()
            val longitude = location.placeLongitude.toDouble()
            val locationName = location.placeName
            val uri = Uri.parse("google.navigation:q=$latitude,$longitude&mode=d")
            val navigationIntent = Intent(Intent.ACTION_VIEW, uri)
            navigationIntent.setPackage("com.google.android.apps.maps")
            if (navigationIntent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(navigationIntent)
            } else {
                val genericMapIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($locationName)")
                )

                if (genericMapIntent.resolveActivity(requireActivity().packageManager) != null) {
                    startActivity(genericMapIntent)
                } else {
                    val browserIntent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude")
                    )
                    startActivity(browserIntent)
                }
            }
        } catch (e: Exception) {
            Log.e("MapsFragment", "Error launching navigation", e)
            Toast.makeText(
                requireContext(),
                "Could not launch navigation: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView?.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mapView?.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView?.onLowMemory()
    }
}