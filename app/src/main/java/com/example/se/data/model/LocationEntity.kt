package com.example.se.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.android.libraries.places.api.model.Place

/**
 * Entity untuk menyimpan informasi lokasi dalam room database
 */
@Entity(
    tableName = "locations",
    indices = [
        Index(value = ["placeId"], unique = true),
        Index(value = ["placeLatitude", "placeLongitude"]),
        Index(value = ["isActive"])
    ]
)
data class LocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val placeId: String,
    val placeName: String,
    val placeBusinessStatus: Place.BusinessStatus,
    val placeAddress: String,
    val placeTypes: String,
    val placeLatitude: Double?,
    val placeLongitude: Double?,
    val updatedBy: String,
    val category: String,
    val description: String,
    val status: String,
    val source: String,
    val kecamatan: String,
    val validFrom: Long = System.currentTimeMillis(),
    val validTo: Long? = null,
    val isActive: Boolean = true
)