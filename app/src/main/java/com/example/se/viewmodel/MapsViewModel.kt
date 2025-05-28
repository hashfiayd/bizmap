package com.example.se.viewmodel

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.se.data.model.LocationHistory
import com.example.se.data.model.LocationJson
import com.example.se.data.model.UserManager
import com.example.se.data.repository.LocationRepository
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class MapsViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        private const val TAG = "MapsViewModel"
        private const val MAX_MARKERS = 200
        private const val DEFAULT_RADIUS_KM = 2f
        private const val VIEWPORT_DEBOUNCE_DELAY = 50L
        private const val LOCATION_DEBOUNCE_DELAY = 100L
        private const val CACHE_DURATION = 5000L
    }

    private val locationRepository = LocationRepository(application.applicationContext)
    private val dataProcessingDispatcher = Dispatchers.Default

    // LiveData untuk UI
    private val _locations = MutableLiveData<List<LocationJson>>()
    val locations: LiveData<List<LocationJson>> = _locations

    private val _selectedLocation = MutableLiveData<LocationJson?>()
    val selectedLocation: LiveData<LocationJson?> = _selectedLocation

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _userLocation = MutableLiveData<LatLng>()
    val userLocation: LiveData<LatLng> = _userLocation

    // Status pengelolaan
    private var loadingJob: Job? = null
    private var isDataLoading = false
    private var isSearchResult = false
    private var isSearchMode = false
    private var currentRadius = DEFAULT_RADIUS_KM
    private var currentZoomLevel: Float = 15f

    // Thread-safe collections
    private val locationDataMap = ConcurrentHashMap<String, LocationJson>()
    private val locationLoadCache = ConcurrentHashMap<String, Long>()

    // Pengelolaan lokasi
    private var currentUserLocation: LatLng? = null
    private var currentViewportBounds: LatLngBounds? = null
    private var userLocationUpdateJob: Job? = null
    private var viewportUpdateJob: Job? = null

    init {
        preloadLocationData()
    }

    private fun preloadLocationData() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                locationRepository.loadLocationsFromJson()
            } catch (e: Exception) {
                Log.e(TAG, "Error loading locations", e)
                _errorMessage.value = "Error loading locations: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setUserLocation(latLng: LatLng) {
        currentUserLocation = latLng
        _userLocation.value = latLng

        userLocationUpdateJob?.cancel()
        userLocationUpdateJob = viewModelScope.launch {
            delay(LOCATION_DEBOUNCE_DELAY)
            if (!isSearchMode && currentViewportBounds == null) {
                loadNearbyLocations(latLng)
            }
        }
    }

    fun getUserLocation(): LatLng? = currentUserLocation

    fun setZoomLevel(zoom: Float) {
        currentZoomLevel = zoom
    }

    fun safelyRunOnMainThread(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            Handler(Looper.getMainLooper()).post { action() }
        }
    }

    fun loadNearbyLocations(userLocation: LatLng) {
        // Hindari loading jika masih proses
        if (isDataLoading) return

        safelyRunOnMainThread {
            isSearchResult = false

            // Buat cache key dengan presisi berdasarkan zoom level
            val precision = when {
                currentZoomLevel > 16f -> 1000.0
                currentZoomLevel > 13f -> 100.0
                else -> 10.0
            }

            val roundedLat = Math.round(userLocation.latitude * precision) / precision
            val roundedLng = Math.round(userLocation.longitude * precision) / precision
            val zoomRounded = Math.round(currentZoomLevel)
            val radius = getOptimalRadiusForZoom()
            val cacheKey = "nearby:$roundedLat:$roundedLng:$radius:$zoomRounded"

            // Periksa cache
            val currentTime = System.currentTimeMillis()
            val lastLoadTime = locationLoadCache[cacheKey] ?: 0L

            if (currentTime - lastLoadTime < CACHE_DURATION) {
                return@safelyRunOnMainThread
            }

            loadingJob?.cancel()

            isDataLoading = true
            loadingJob = viewModelScope.launch(dataProcessingDispatcher) {
                try {
                    withContext(Dispatchers.Main) {
                        _isLoading.value = true
                    }

                    val nearbyLocations = locationRepository.getNearbyLocations(
                        userLocation,
                        maxLocations = MAX_MARKERS,
                        radiusKm = radius
                    )

                    locationLoadCache[cacheKey] = System.currentTimeMillis()
                    updateLocationDataMap(nearbyLocations)

                    withContext(Dispatchers.Main) {
                        _locations.value = nearbyLocations
                    }

                    clearOldCacheEntries()

                } catch (e: CancellationException) {
                    Log.d(TAG, "Location loading job was cancelled")
                } catch (e: Exception) {
                    Log.e(TAG, "Error loading nearby locations", e)
                    withContext(Dispatchers.Main) {
                        _errorMessage.value = "Error loading locations: ${e.message}"
                    }
                } finally {
                    withContext(Dispatchers.Main) {
                        _isLoading.value = false
                    }
                    isDataLoading = false
                }
            }
        }
    }

    private fun getOptimalRadiusForZoom(): Float {
        return when {
            currentZoomLevel > 18f -> 0.5f
            currentZoomLevel > 17f -> 1f
            currentZoomLevel > 15f -> 2f
            currentZoomLevel > 13f -> 5f
            currentZoomLevel > 11f -> 10f
            currentZoomLevel > 9f -> 20f
            else -> 30f
        }
    }

    fun loadLocationsInViewport(bounds: LatLngBounds) {
        if (isDataLoading) return

        viewportUpdateJob?.cancel()
        viewportUpdateJob = viewModelScope.launch {
            delay(VIEWPORT_DEBOUNCE_DELAY)
            executeViewportLoad(bounds)
        }
    }

    private fun executeViewportLoad(bounds: LatLngBounds) {
        isSearchResult = false
        loadingJob?.cancel()
        currentViewportBounds = bounds

        // Optimasi cache key
        val sw = bounds.southwest
        val ne = bounds.northeast
        val roundingFactor = if (currentZoomLevel > 16f) 1000.0 else 100.0

        val roundedSWLat = Math.round(sw.latitude * roundingFactor) / roundingFactor
        val roundedSWLng = Math.round(sw.longitude * roundingFactor) / roundingFactor
        val roundedNELat = Math.round(ne.latitude * roundingFactor) / roundingFactor
        val roundedNELng = Math.round(ne.longitude * roundingFactor) / roundingFactor
        val zoomRounded = Math.round(currentZoomLevel)

        val cacheKey =
            "viewport:$roundedSWLat:$roundedSWLng:$roundedNELat:$roundedNELng:$zoomRounded"

        // Periksa cache
        val currentTime = System.currentTimeMillis()
        val lastLoadTime = locationLoadCache[cacheKey] ?: 0L

        // Cache duration adaptif terhadap zoom level
        val cacheDuration = when {
            currentZoomLevel > 17f -> CACHE_DURATION / 2
            currentZoomLevel < 12f -> CACHE_DURATION * 2
            else -> CACHE_DURATION
        }

        if (currentTime - lastLoadTime < cacheDuration) {
            return
        }

        isDataLoading = true
        loadingJob = viewModelScope.launch(dataProcessingDispatcher) {
            try {
                withContext(Dispatchers.Main) {
                    _isLoading.value = true
                }

                // Pilih metode fetching berdasarkan zoom level
                val maxLocationsForZoom = when {
                    currentZoomLevel > 16f -> MAX_MARKERS
                    currentZoomLevel > 13f -> (MAX_MARKERS * 0.7).toInt()
                    else -> (MAX_MARKERS * 0.5).toInt()
                }

                val rawList = when {
                    currentZoomLevel > 16f -> {
                        locationRepository.getLocationsWithQuadTree(bounds, maxLocationsForZoom)
                    }

                    else -> {
                        locationRepository.getOptimizedLocationsInViewport(
                            bounds,
                            currentZoomLevel,
                            maxLocationsForZoom
                        )
                    }
                }

                // Fallback jika list kosong
                val locationsInView = if (rawList.isEmpty()) {
                    locationRepository.getNearbyLocations(
                        getUserLocation() ?: bounds.center,
                        maxLocations = maxLocationsForZoom,
                        radiusKm = getOptimalRadiusForZoom()
                    )
                } else rawList

                locationLoadCache[cacheKey] = System.currentTimeMillis()
                updateLocationDataMap(locationsInView)

                withContext(Dispatchers.Main) {
                    _locations.value = locationsInView
                }
            } catch (e: CancellationException) {
                Log.d(TAG, "Viewport loading job was cancelled")
            } catch (e: Exception) {
                Log.e(TAG, "Error loading viewport locations", e)
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Error loading locations: ${e.message}"
                }
            } finally {
                withContext(Dispatchers.Main) {
                    _isLoading.value = false
                }
                isDataLoading = false
            }
        }
    }

    fun clearOldCacheEntries() {
        val currentTime = System.currentTimeMillis()
        val keysToRemove = mutableListOf<String>()

        locationLoadCache.forEach { (key, timestamp) ->
            if (currentTime - timestamp > CACHE_DURATION * 3) {
                keysToRemove.add(key)
            }
        }

        for (key in keysToRemove) {
            locationLoadCache.remove(key)
        }
    }

    private fun updateLocationDataMap(locations: List<LocationJson>) {
        locations.forEach { location ->
            locationDataMap[location.placeId] = location
        }
    }

    fun selectLocation(placeId: String) {
        safelyRunOnMainThread {
            _selectedLocation.value = locationDataMap[placeId]
        }
    }

    fun clearSelectedLocation() {
        _selectedLocation.value = null
    }

    fun getLocationByPlaceId(placeId: String): LocationJson? {
        return locationDataMap[placeId]
    }

    fun refreshCurrentView() {
        safelyRunOnMainThread {
            viewModelScope.launch {
                try {
                    delay(100)

                    when {
                        isSearchResult -> {
                            getUserLocation()?.let { loadNearbyLocations(it) }
                        }

                        currentViewportBounds != null -> {
                            loadLocationsInViewport(currentViewportBounds!!)
                        }

                        else -> {
                            getUserLocation()?.let { loadNearbyLocations(it) }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error refreshing view", e)
                }
            }
        }
    }

    fun addLocation(location: LocationJson) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val currentUsername = UserManager.getCurrentUsername()
                val newLocation = location.copy(updatedBy = currentUsername)
                locationDataMap[newLocation.placeId] = newLocation
                val currentList = _locations.value?.toMutableList() ?: mutableListOf()
                currentList.add(newLocation)
                _locations.value = currentList
                val success = locationRepository.saveLocation(newLocation)

                if (success) {
                    _errorMessage.value = "Location added successfully"
                } else {
                    locationDataMap.remove(newLocation.placeId)
                    val rollbackList = _locations.value?.toMutableList()
                    rollbackList?.remove(newLocation)
                    _locations.value = rollbackList ?: emptyList()
                    _errorMessage.value = "Failed to save location"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error adding location", e)
                _errorMessage.value = "Error adding location: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateLocation(location: LocationJson) {
        safelyRunOnMainThread {
            viewModelScope.launch {
                try {
                    _isLoading.value = true
                    val oldLocation = locationDataMap[location.placeId]
                    locationDataMap[location.placeId] = location

                    if (_selectedLocation.value?.placeId == location.placeId) {
                        _selectedLocation.value = location
                    }

                    val currentList = _locations.value?.toMutableList() ?: mutableListOf()
                    val index = currentList.indexOfFirst { it.placeId == location.placeId }
                    if (index != -1) {
                        currentList[index] = location
                        _locations.value = currentList
                    }

                    val success = locationRepository.updateLocationWithHistory(location)

                    if (success) {
                        locationDataMap[location.placeId] = location

                        if (_selectedLocation.value?.placeId == location.placeId) {
                            _selectedLocation.value = location
                        }

                        refreshCurrentView()
                        _errorMessage.value = "Location updated successfully"
                    } else {
                        oldLocation?.let { locationDataMap[location.placeId] = it }
                        _errorMessage.value = "Failed to update location"
                        refreshCurrentView()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error updating location", e)
                    _errorMessage.value = "Error: ${e.message}"
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }

    fun fetchAllLocationHistory(): LiveData<List<LocationHistory>> {
        val historyData = MutableLiveData<List<LocationHistory>>()
        viewModelScope.launch(dataProcessingDispatcher) {
            val history = locationRepository.getLocationHistory()
            Log.d(TAG, "Loaded ${history.size} history entries")
            historyData.postValue(history)
        }
        return historyData
    }

    fun searchLocations(query: String) {
        isSearchMode = true
        isSearchResult = true

        loadingJob?.cancel()

        loadingJob = viewModelScope.launch {
            try {
                _isLoading.value = true

                val userLoc = currentUserLocation
                val lat = userLoc?.latitude
                val lng = userLoc?.longitude

                val results = locationRepository.searchLocations(
                    query = query,
                    userLat = lat,
                    userLng = lng,
                    maxResults = MAX_MARKERS.coerceAtMost(100)
                )

                updateLocationDataMap(results)
                _locations.value = results

            } catch (e: Exception) {
                Log.e(TAG, "Error searching locations", e)
                _errorMessage.value = "Error searching locations: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun isFromSearch(): Boolean = isSearchResult

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    fun clearCache() {
        locationLoadCache.clear()
    }

    override fun onCleared() {
        super.onCleared()
        loadingJob?.cancel()
        viewportUpdateJob?.cancel()
        userLocationUpdateJob?.cancel()
    }

}