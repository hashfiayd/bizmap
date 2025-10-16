package com.example.se.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.se.data.model.LocationEntity

@Dao
interface LocationDao {
    @Query("SELECT * FROM locations")
    suspend fun getAllLocations(): List<LocationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocations(locations: List<LocationEntity>)

    @Query("SELECT COUNT(*) FROM locations")
    suspend fun getLocationCount(): Int

    @Query("SELECT * FROM locations WHERE placeId = :placeId LIMIT 1")
    suspend fun getLocationByPlaceId(placeId: String): LocationEntity?

    @Update
    suspend fun updateLocation(location: LocationEntity)

    @Query("SELECT * FROM locations WHERE placeId = :placeId")
    suspend fun getLocationById(placeId: String): LocationEntity?

    @Query(
        """
      UPDATE locations
      SET isActive = 0,
          updatedAt = :timestamp
      WHERE placeId = :placeId
        AND isActive = 1
    """
    )
    suspend fun deactivateLocation(placeId: String, timestamp: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLocation(location: LocationEntity): Long

    @Query("SELECT * FROM locations WHERE isActive = 1")
    suspend fun getActiveLocations(): List<LocationEntity>

    @Query("SELECT * FROM locations WHERE placeId = :placeId AND isActive = 0 ORDER BY updatedAt DESC")
    suspend fun getHistoryByPlaceId(placeId: String): List<LocationEntity>

    @Query(
        """
    SELECT * FROM locations 
    WHERE isActive = 1 
    AND placeLatitude BETWEEN :minLat AND :maxLat 
    AND placeLongitude BETWEEN :minLng AND :maxLng
    LIMIT :limit
    """
    )
    suspend fun getLocationsInBounds(
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double,
        limit: Int = 100
    ): List<LocationEntity>
}