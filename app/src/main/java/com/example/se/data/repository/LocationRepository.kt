package com.example.se.data.repository

import android.content.Context
import android.location.Location
import android.util.Log
import com.example.se.adapter.QuadTree
import com.example.se.data.model.LocationHistory
import com.example.se.data.model.LocationJson
import com.example.se.data.model.UserManager
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStreamReader
import java.util.Date

class LocationRepository(private val context: Context) {

    // Properti utama
    private var allLocations: List<LocationJson>? = null
    private var activeLocations: List<LocationJson>? = null
    private val spatialIndex = mutableMapOf<String, List<LocationJson>>()
    private var locationHistory = mutableListOf<LocationHistory>()

    // Cache management
    private val quadTreeCache = mutableMapOf<String, QuadTree<LocationJson>>()
    private val locationCache = mutableMapOf<String, MutableList<LocationJson>>()
    private val MAX_CACHE_ENTRIES = 10

    // Konstanta
    private val gson = Gson()
    private val JSON_FILENAME = "locations.json"
    private val ACTIVE_JSON_FILENAME = "active_locations.json"
    private val HISTORY_FILENAME = "location_history.json"
    private val gridSize = 0.005
    private val gridLevels = listOf(0.0005, 0.002, 0.008, 0.03)
    private val multiLevelIndex = mutableMapOf<Int, MutableMap<String, List<LocationJson>>>()

    suspend fun loadLocationsFromJson(jsonFileName: String = "locations.json"): List<LocationJson> {
        return withContext(Dispatchers.IO) {
            if (allLocations != null) {
                return@withContext allLocations!!
            }

            try {
                Log.d("LocationRepository", "Starting to load JSON data")
                val startTime = System.currentTimeMillis()

                val locations = loadLocationsFromStorage(jsonFileName)
                activeLocations = loadActiveLocations(locations)

                Log.d(
                    "LocationRepository",
                    "Loaded ${locations.size} locations in ${System.currentTimeMillis() - startTime}ms"
                )

                buildSpatialIndex(activeLocations ?: locations)

                allLocations = locations
                locations
            } catch (e: Exception) {
                Log.e("LocationRepository", "Error loading JSON data", e)
                emptyList()
            }
        }
    }

    private suspend fun loadLocationsFromStorage(jsonFileName: String): List<LocationJson> {
        return try {
            context.openFileInput(JSON_FILENAME).use { inputStream ->
                val reader = JsonReader(InputStreamReader(inputStream))
                val locationType = object : TypeToken<List<LocationJson>>() {}.type
                gson.fromJson<List<LocationJson>>(reader, locationType)
            }
        } catch (e: JsonSyntaxException) {
            Log.w("LocationRepository", "JSON syntax error detected, attempting to fix", e)
            if (fixJsonFile()) {
                context.openFileInput(JSON_FILENAME).use { inputStream ->
                    val reader = JsonReader(InputStreamReader(inputStream))
                    val locationType = object : TypeToken<List<LocationJson>>() {}.type
                    gson.fromJson<List<LocationJson>>(reader, locationType)
                }
            } else {
                Log.w("LocationRepository", "Fix attempt failed, loading from assets")
                loadLocationsFromAssets(jsonFileName)
            }
        } catch (_: IOException) {
            Log.d("LocationRepository", "No saved file found, loading from assets")
            loadLocationsFromAssets(jsonFileName)
        }
    }

    private fun loadLocationsFromAssets(jsonFileName: String): List<LocationJson> {
        val inputStream = context.assets.open(jsonFileName)
        val reader = JsonReader(InputStreamReader(inputStream))
        val locationType = object : TypeToken<List<LocationJson>>() {}.type
        return gson.fromJson<List<LocationJson>>(reader, locationType)
    }

    private fun loadActiveLocations(defaultLocations: List<LocationJson>): List<LocationJson> {
        return try {
            context.openFileInput(ACTIVE_JSON_FILENAME).use { inputStream ->
                val reader = JsonReader(InputStreamReader(inputStream))
                val locationType = object : TypeToken<List<LocationJson>>() {}.type
                gson.fromJson<List<LocationJson>>(reader, locationType)
            }
        } catch (_: IOException) {
            defaultLocations
        }
    }

    suspend fun searchLocations(
        query: String,
        userLat: Double?,
        userLng: Double?,
        maxResults: Int = 100
    ): List<LocationJson> = withContext(Dispatchers.Default) {
        if (activeLocations == null) loadLocationsFromJson()

        val normalizedQuery = query.trim().lowercase()
        if (normalizedQuery.isBlank() || activeLocations == null) return@withContext emptyList()

        val matches = activeLocations!!.filter { loc ->
            val nameMatch = loc.placeName.lowercase().contains(normalizedQuery)
            val catMatch = loc.category.lowercase().contains(normalizedQuery)
            val typesMatch = loc.placeTypes.lowercase().contains(normalizedQuery)
            nameMatch || catMatch || typesMatch
        }

        if (userLat != null && userLng != null) {
            matches.mapNotNull { loc ->
                loc.placeLatitude.toDoubleOrNull()?.let { lat ->
                    loc.placeLongitude.toDoubleOrNull()?.let { lng ->
                        val dist = calculateDistance(userLat, userLng, lat, lng)
                        Pair(loc, dist)
                    }
                }
            }
                .sortedBy { it.second }
                .take(maxResults)
                .map { it.first }
        } else {
            matches.take(maxResults)
        }
    }

    private fun buildSpatialIndex(locations: List<LocationJson>) {
        spatialIndex.clear()

        locations.forEach { location ->
            try {
                val lat = location.placeLatitude.toDouble()
                val lng = location.placeLongitude.toDouble()

                val latGrid = (lat / gridSize).toInt()
                val lngGrid = (lng / gridSize).toInt()
                val gridKey = "$latGrid:$lngGrid"

                val cellLocations = spatialIndex.getOrDefault(gridKey, emptyList()).toMutableList()
                cellLocations.add(location)
                spatialIndex[gridKey] = cellLocations
            } catch (e: Exception) {
                Log.e("LocationRepository", "Error indexing location: ${location.placeId}", e)
            }
        }

        Log.d("LocationRepository", "Built spatial index with ${spatialIndex.size} cells")
    }

    suspend fun getLocationsWithQuadTree(
        bounds: LatLngBounds,
        maxLocations: Int = 100
    ): List<LocationJson> {
        return withContext(Dispatchers.Default) {
            if (allLocations == null) {
                loadLocationsFromJson()
            }

            val boundsKey =
                "${bounds.southwest.latitude.toInt()},${bounds.southwest.longitude.toInt()}" +
                        "_${bounds.northeast.latitude.toInt()},${bounds.northeast.longitude.toInt()}"

            val cachedLocations = locationCache[boundsKey]
            if (cachedLocations != null) {
                return@withContext cachedLocations.take(maxLocations)
            }

            val datasetKey = "quadtree_${activeLocations?.size ?: 0}"
            var tree = quadTreeCache[datasetKey]

            if (tree == null) {
                tree = buildQuadTreeForCache(activeLocations ?: allLocations!!, datasetKey)
            }

            val results = tree.queryRange(bounds)

            if (results.isNotEmpty()) {
                if (locationCache.size > MAX_CACHE_ENTRIES) {
                    val oldestKey = locationCache.keys.first()
                    locationCache.remove(oldestKey)
                }

                locationCache[boundsKey] = results.toMutableList()
            }

            return@withContext results
                .map { Pair(it, calculateImportance(it)) }
                .sortedByDescending { it.second }
                .take(maxLocations)
                .map { it.first }
        }
    }

    private fun buildQuadTreeForCache(
        locations: List<LocationJson>,
        cacheKey: String
    ): QuadTree<LocationJson> {
        val minLat = locations.minByOrNull {
            it.placeLatitude.toDoubleOrNull() ?: 90.0
        }?.placeLatitude?.toDoubleOrNull() ?: -90.0
        val maxLat = locations.maxByOrNull {
            it.placeLatitude.toDoubleOrNull() ?: -90.0
        }?.placeLatitude?.toDoubleOrNull() ?: 90.0
        val minLng = locations.minByOrNull {
            it.placeLongitude.toDoubleOrNull() ?: 180.0
        }?.placeLongitude?.toDoubleOrNull() ?: -180.0
        val maxLng = locations.maxByOrNull {
            it.placeLongitude.toDoubleOrNull() ?: -180.0
        }?.placeLongitude?.toDoubleOrNull() ?: 180.0

        val globalBounds = LatLngBounds(
            LatLng(minLat, minLng),
            LatLng(maxLat, maxLng)
        )

        val quadTree = QuadTree<LocationJson>(globalBounds)

        locations.forEach { location ->
            try {
                val lat = location.placeLatitude.toDoubleOrNull() ?: return@forEach
                val lng = location.placeLongitude.toDoubleOrNull() ?: return@forEach
                val latLng = LatLng(lat, lng)

                quadTree.insert(latLng, location)
            } catch (e: Exception) {
                Log.e(
                    "LocationRepository",
                    "Error adding location to QuadTree: ${location.placeId}",
                    e
                )
            }
        }

        if (quadTreeCache.size > 2) {
            quadTreeCache.clear()
        }
        quadTreeCache[cacheKey] = quadTree

        Log.d("LocationRepository", "Built and cached QuadTree with ${locations.size} locations")
        return quadTree
    }

    suspend fun getOptimizedLocationsInViewport(
        bounds: LatLngBounds,
        zoomLevel: Float,
        maxLocations: Int = 100
    ): List<LocationJson> {
        return withContext(Dispatchers.Default) {
            if (allLocations == null) {
                loadLocationsFromJson()
            }

            val gridLevelIndex = when {
                zoomLevel >= 18 -> 0
                zoomLevel >= 15 -> 1
                zoomLevel >= 12 -> 2
                else -> 3
            }

            val gridSize = gridLevels[gridLevelIndex]
            val levelIndex = multiLevelIndex[gridLevelIndex] ?: return@withContext emptyList()

            val minLatGrid = (bounds.southwest.latitude / gridSize).toInt()
            val minLngGrid = (bounds.southwest.longitude / gridSize).toInt()
            val maxLatGrid = (bounds.northeast.latitude / gridSize).toInt()
            val maxLngGrid = (bounds.northeast.longitude / gridSize).toInt()

            val viewportLocations = mutableListOf<LocationJson>()

            outer@ for (i in minLatGrid..maxLatGrid) {
                for (j in minLngGrid..maxLngGrid) {
                    val gridKey = "$i:$j"
                    val cellLocations = levelIndex[gridKey] ?: continue
                    viewportLocations.addAll(cellLocations)

                    if (viewportLocations.size >= maxLocations * 2) {
                        break@outer
                    }
                }
            }

            return@withContext filterAndPrioritizeLocations(
                viewportLocations,
                zoomLevel,
                bounds,
                maxLocations
            )
        }
    }

    private fun filterAndPrioritizeLocations(
        locations: List<LocationJson>,
        zoomLevel: Float,
        bounds: LatLngBounds,
        maxLocations: Int
    ): List<LocationJson> {
        val inBoundsLocations = locations.filter {
            try {
                val lat = it.placeLatitude.toDouble()
                val lng = it.placeLongitude.toDouble()
                bounds.contains(LatLng(lat, lng))
            } catch (_: Exception) {
                false
            }
        }

        val locationsWithScore = inBoundsLocations.map { location ->
            var importance = calculateImportance(location)

            when {
                zoomLevel >= 17 -> {
                    importance += 1
                }

                zoomLevel >= 14 -> {
                    if (!location.placeTypes.contains("tourist_attraction") &&
                        !location.placeTypes.contains("restaurant") &&
                        !location.placeTypes.contains("hotel")
                    ) {
                        importance -= 1
                    }
                }

                else -> {
                    if (!location.placeTypes.contains("tourist_attraction") &&
                        !location.placeTypes.contains("landmark")
                    ) {
                        importance -= 2
                    }
                }
            }

            Pair(location, importance)
        }

        return locationsWithScore
            .sortedByDescending { it.second }
            .take(maxLocations)
            .map { it.first }
    }

    private fun calculateImportance(location: LocationJson): Int {
        var importance = 1

        when (location.placeBusinessStatus) {
            "OPERATIONAL" -> importance += 1
            "CLOSED_TEMPORARILY" -> importance -= 1
            "CLOSED_PERMANENTLY" -> importance -= 2
        }

        when (location.status) {
            "Aktif" -> importance += 1
            "Baru" -> importance += 2
            "Tutup" -> importance -= 1
            "Tidak Ditemukan" -> importance -= 2
        }

        val category = location.placeTypes.lowercase()
        when {
            category.contains("tourist_attraction") ||
                    category.contains("landmark") -> importance += 3

            category.contains("restaurant") ||
                    category.contains("hotel") ||
                    category.contains("shopping_mall") -> importance += 2

            category.contains("store") ||
                    category.contains("cafe") ||
                    category.contains("bank") -> importance += 1
        }

        if (location.source == "Google") {
            importance += 1
        }

        return importance
    }

    suspend fun getNearbyLocations(
        userLocation: LatLng,
        maxLocations: Int = 100,
        radiusKm: Float = 5f
    ): List<LocationJson> {
        return withContext(Dispatchers.Default) {
            if (allLocations == null) {
                loadLocationsFromJson()
            }

            val roundedLat = Math.round(userLocation.latitude * 10) / 10.0
            val roundedLng = Math.round(userLocation.longitude * 10) / 10.0
            val cacheKey = "nearby_${roundedLat}_${roundedLng}_${radiusKm}"

            val cachedLocations = locationCache[cacheKey]
            if (cachedLocations != null) {
                return@withContext cachedLocations.take(maxLocations)
            }

            val gridRadius = (radiusKm / (gridSize * 111)) + 1
            val latGrid = (userLocation.latitude / gridSize).toInt()
            val lngGrid = (userLocation.longitude / gridSize).toInt()

            val nearbyLocations = mutableListOf<LocationJson>()
            val processedIds = mutableSetOf<String>()

            outer@ for (i in -gridRadius.toInt()..gridRadius.toInt()) {
                for (j in -gridRadius.toInt()..gridRadius.toInt()) {
                    if (i * i + j * j > gridRadius * gridRadius) continue

                    val gridKey = "${latGrid + i}:${lngGrid + j}"
                    val cellLocations = spatialIndex[gridKey] ?: continue

                    for (location in cellLocations) {
                        if (processedIds.contains(location.placeId)) continue

                        try {
                            val lat = location.placeLatitude.toDoubleOrNull() ?: continue
                            val lng = location.placeLongitude.toDoubleOrNull() ?: continue

                            val distance = calculateDistance(
                                userLocation.latitude, userLocation.longitude,
                                lat, lng
                            )

                            if (distance <= radiusKm) {
                                nearbyLocations.add(location)
                                processedIds.add(location.placeId)

                                if (nearbyLocations.size >= maxLocations * 1.5) {
                                    break@outer
                                }
                            }
                        } catch (_: Exception) {
                            continue
                        }
                    }
                }
            }

            val result = nearbyLocations.map { location ->
                try {
                    val distance = calculateDistance(
                        userLocation.latitude, userLocation.longitude,
                        location.placeLatitude.toDouble(), location.placeLongitude.toDouble()
                    )
                    Pair(location, distance)
                } catch (_: Exception) {
                    Pair(location, Float.MAX_VALUE)
                }
            }
                .sortedBy { it.second }
                .take(maxLocations)
                .map { it.first }

            if (result.isNotEmpty()) {
                if (locationCache.size > MAX_CACHE_ENTRIES) {
                    val oldestKey = locationCache.keys.first()
                    locationCache.remove(oldestKey)
                }

                locationCache[cacheKey] = result.toMutableList()
            }

            return@withContext result
        }
    }

    suspend fun saveLocation(location: LocationJson): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (allLocations == null) {
                    loadLocationsFromJson()
                }

                if (locationHistory.isEmpty()) {
                    loadHistoryFromJson(forceReload = true)
                }

                val currentUsername = UserManager.getCurrentUsername()

                val sanitizedLocation = location.copy(
                    updatedBy = currentUsername,
                    status = location.status
                )

                val existingIndex =
                    allLocations?.indexOfFirst { it.placeId == sanitizedLocation.placeId } ?: -1

                if (existingIndex != -1) {
                    return@withContext updateLocationWithHistory(sanitizedLocation)
                } else {
                    val maxId = allLocations?.maxOfOrNull { it.id } ?: 0
                    val locationWithId = sanitizedLocation.copy(id = maxId + 1)

                    val updatedList = allLocations?.toMutableList() ?: mutableListOf()
                    updatedList.add(locationWithId)
                    allLocations = updatedList

                    val updatedActiveList = activeLocations?.toMutableList() ?: mutableListOf()
                    updatedActiveList.add(locationWithId)
                    activeLocations = updatedActiveList

                    val historyEntry = LocationHistory(
                        id = System.currentTimeMillis(),
                        locationId = locationWithId.placeId,
                        previousVersion = locationWithId,
                        currentVersion = locationWithId,
                        changeType = "CREATE",
                        changeDate = Date(),
                        changedBy = currentUsername
                    )
                    locationHistory.add(historyEntry)

                    val historyResult = saveHistoryToJson()
                    if (!historyResult) {
                        Log.w(
                            "LocationRepository",
                            "Failed to save history for new location, continuing with location save"
                        )
                    }

                    updateCachesAfterSave(locationWithId)

                    val saveResult = saveToJsonFile()
                    saveResult
                }
            } catch (e: Exception) {
                Log.e("LocationRepository", "Error saving location", e)
                false
            }
        }
    }

    private fun updateCachesAfterSave(location: LocationJson) {
        locationCache.clear()
        quadTreeCache.clear()
        // Rebuild spatial index langsung dengan data terbaru
        buildSpatialIndex(activeLocations!!)
    }


    suspend fun saveToJsonFile(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val locations = allLocations ?: return@withContext false

                val sanitizedLocations = locations.map { sanitizeLocation(it) }
                allLocations = sanitizedLocations

                val activeOnes = activeLocations?.map { sanitizeLocation(it) } ?: sanitizedLocations
                activeLocations = activeOnes

                val jsonString = gson.toJson(sanitizedLocations)
                val activeJsonString = gson.toJson(activeOnes)

                Log.d("LocationRepository", "JSON string length: ${jsonString.length}")

                context.openFileOutput(JSON_FILENAME, Context.MODE_PRIVATE).use { outputStream ->
                    outputStream.write(jsonString.toByteArray())
                }

                context.openFileOutput(ACTIVE_JSON_FILENAME, Context.MODE_PRIVATE)
                    .use { outputStream ->
                        outputStream.write(activeJsonString.toByteArray())
                    }

                try {
                    val size = context.getFileStreamPath(JSON_FILENAME).length()
                    Log.d("LocationRepository", "Saved file size: $size bytes")
                } catch (e: Exception) {
                    Log.w("LocationRepository", "Could not verify file size", e)
                }

                Log.d(
                    "LocationRepository",
                    "Saved ${sanitizedLocations.size} locations to JSON file"
                )
                true
            } catch (e: Exception) {
                Log.e("LocationRepository", "Error saving to JSON file", e)
                false
            }
        }
    }

    private fun calculateDistance(
        lat1: Double, lng1: Double,
        lat2: Double, lng2: Double
    ): Float {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lng1, lat2, lng2, results)
        return results[0] / 1000
    }

    suspend fun updateLocationWithHistory(newLocation: LocationJson): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (allLocations == null) {
                    loadLocationsFromJson()
                }

                loadHistoryFromJson(forceReload = true)

                val existingLocation = allLocations?.find { it.placeId == newLocation.placeId }
                val existingActive = activeLocations?.find { it.placeId == newLocation.placeId }

                val currentUsername = UserManager.getCurrentUsername()

                if (existingLocation == null) {
                    Log.e(
                        "LocationRepository",
                        "Cannot update non-existent location: ${newLocation.placeId}"
                    )
                    return@withContext false
                }

                val maxId = allLocations?.maxOfOrNull { it.id } ?: 0
                val newId = maxId + 1

                val updatedLocation = newLocation.copy(
                    id = newId,
                    updatedBy = currentUsername,
                    status = newLocation.status
                )

                val historyEntry = LocationHistory(
                    id = System.currentTimeMillis(),
                    locationId = existingLocation.placeId,
                    previousVersion = existingLocation,
                    currentVersion = updatedLocation,
                    changeType = "UPDATE",
                    changeDate = Date(),
                    changedBy = currentUsername
                )

                locationHistory.add(historyEntry)
                val historySaved = saveHistoryToJson()

                if (!historySaved) {
                    Log.e(
                        "LocationRepository",
                        "Failed to save history but continuing with location update"
                    )
                }

                val allLocationsList = allLocations?.toMutableList() ?: mutableListOf()
                allLocationsList.add(updatedLocation)
                allLocations = allLocationsList

                val activeLocationsList = activeLocations?.toMutableList() ?: mutableListOf()
                if (existingActive != null) {
                    activeLocationsList.remove(existingActive)
                }
                activeLocationsList.add(updatedLocation)
                activeLocations = activeLocationsList

                buildSpatialIndex(activeLocations!!)
                saveToJsonFile()

                true
            } catch (e: Exception) {
                Log.e("LocationRepository", "Error updating location with history", e)
                false
            }
        }
    }

    suspend fun getLocationHistory(): List<LocationHistory> {
        loadHistoryFromJson(forceReload = true)
        Log.d("LocationRepository", "Returning ${locationHistory.size} history entries")
        return locationHistory
    }

    private suspend fun saveHistoryToJson(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (false) {
                    locationHistory = mutableListOf()
                }

                val historyDir = File(context.filesDir, "history")
                if (!historyDir.exists()) {
                    historyDir.mkdir()
                }

                val json = gson.toJson(locationHistory)
                context.openFileOutput(HISTORY_FILENAME, Context.MODE_PRIVATE).use { output ->
                    output.write(json.toByteArray())
                }

                val fileSize = context.getFileStreamPath(HISTORY_FILENAME).length()
                Log.d(
                    "LocationRepository",
                    "Saved ${locationHistory.size} history entries to JSON file, size: $fileSize bytes"
                )

                true
            } catch (e: Exception) {
                Log.e("LocationRepository", "Error saving history JSON data", e)
                try {
                    val emergencyFilename = HISTORY_FILENAME + ".backup"
                    context.openFileOutput(emergencyFilename, Context.MODE_PRIVATE).use { output ->
                        output.write(gson.toJson(locationHistory).toByteArray())
                    }
                    Log.d("LocationRepository", "Created emergency backup of history data")
                } catch (e2: Exception) {
                    Log.e("LocationRepository", "Failed to create emergency backup", e2)
                }
                false
            }
        }
    }

    private suspend fun loadHistoryFromJson(forceReload: Boolean = false) {
        withContext(Dispatchers.IO) {
            if (!forceReload && locationHistory.isNotEmpty()) return@withContext

            try {
                val file = context.getFileStreamPath(HISTORY_FILENAME)
                if (!file.exists() || file.length() == 0L) {
                    Log.d(
                        "LocationRepository",
                        "History file doesn't exist or is empty, initializing empty history"
                    )
                    locationHistory = mutableListOf()
                    return@withContext
                }

                context.openFileInput(HISTORY_FILENAME).use { inputStream ->
                    val reader = inputStream.bufferedReader()
                    val content = reader.readText()

                    if (content.isBlank() || !content.startsWith("[")) {
                        Log.w("LocationRepository", "Invalid history JSON format")
                        locationHistory = mutableListOf()
                        return@withContext
                    }

                    try {
                        val historyType = object : TypeToken<List<LocationHistory>>() {}.type
                        locationHistory = gson.fromJson<List<LocationHistory>>(content, historyType)
                            .toMutableList()
                        Log.d(
                            "LocationRepository",
                            "Loaded ${locationHistory.size} history entries from file"
                        )
                    } catch (e: Exception) {
                        Log.e("LocationRepository", "Error parsing history JSON", e)
                        locationHistory = mutableListOf()
                    }
                }
            } catch (_: IOException) {
                Log.d("LocationRepository", "No history file found, initializing empty history")
                locationHistory = mutableListOf()
            }
        }
    }

    private suspend fun fixJsonFile(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("LocationRepository", "Attempting to fix JSON file")

                val jsonFile = context.getFileStreamPath(JSON_FILENAME)
                if (!jsonFile.exists()) {
                    Log.e("LocationRepository", "JSON file not found")
                    return@withContext false
                }

                var jsonContent =
                    context.openFileInput(JSON_FILENAME).bufferedReader().use { it.readText() }
                val originalSize = jsonContent.length

                val addressPattern = Regex("\"placeAddress\":\"((?:(?!\",).)+$)")

                val matches = addressPattern.findAll(jsonContent)
                var fixCount = 0

                for (match in matches) {
                    val unterminated = match.value
                    val fixed = unterminated + "\""
                    jsonContent = jsonContent.replace(unterminated, fixed)
                    fixCount++
                    Log.d(
                        "LocationRepository",
                        "Fixed unterminated string at position ${match.range.first}"
                    )
                }

                jsonContent = jsonContent.replace(Regex("(?<=\":\"[^\"])\"(?=[^\"]*?[,}])"), "\\\"")

                if (fixCount > 0 || jsonContent.length != originalSize) {
                    context.openFileOutput(JSON_FILENAME, Context.MODE_PRIVATE).use { output ->
                        output.write(jsonContent.toByteArray())
                    }
                    Log.d("LocationRepository", "Fixed $fixCount unterminated strings in JSON file")
                    return@withContext true
                } else {
                    Log.d("LocationRepository", "No unterminated strings found in JSON file")
                    return@withContext false
                }
            } catch (e: Exception) {
                Log.e("LocationRepository", "Error fixing JSON file", e)
                return@withContext false
            }
        }
    }

    private fun sanitizeLocation(location: LocationJson): LocationJson {
        val sanitizedStatus = location.status
        val sanitizedAddress = location.placeAddress.replace("\"", "\\\"")
            .replace("\n", " ")
            .replace("\r", "")
            .replace("\t", " ")
            .replace(Regex("\\p{C}"), "")

        val sanitizedCategory = location.category
        val sanitizedDescription = location.description
        val sanitizedPlaceTypes = location.placeTypes
        val sanitizedKecamatan = location.kecamatan
        val sanitizedSource = location.source
        val sanitizedBusinessStatus = location.placeBusinessStatus
        val sanitizedUpdatedBy = location.updatedBy

        return location.copy(
            placeAddress = sanitizedAddress,
            status = sanitizedStatus,
            category = sanitizedCategory,
            description = sanitizedDescription,
            placeTypes = sanitizedPlaceTypes,
            kecamatan = sanitizedKecamatan,
            source = sanitizedSource,
            placeBusinessStatus = sanitizedBusinessStatus,
            updatedBy = sanitizedUpdatedBy
        )
    }

    fun invalidateLocationCache(location: LocationJson) {
        try {
            location.placeLatitude.toDoubleOrNull() ?: return
            location.placeLongitude.toDoubleOrNull() ?: return

            // Clear caches yang terkait dengan lokasi ini
            val keysToRemove = mutableListOf<String>()

            locationCache.keys.forEach { key ->
                if (key.contains("nearby") || key.contains("viewport")) {
                    // Hitung jarak dan hapus cache jika dekat
                    keysToRemove.add(key)
                }
            }

            keysToRemove.forEach { locationCache.remove(it) }

            // Clear quadtree cache
            quadTreeCache.clear()

        } catch (e: Exception) {
            Log.e("LocationRepository", "Error invalidating cache", e)
        }
    }

}