package com.example.se.data.model

import com.google.gson.annotations.SerializedName

/**
 * Model data untuk representasi lokasi dalam format JSON
 */
data class LocationJson(
    @SerializedName("ID") val id: Int,
    @SerializedName("placeId") val placeId: String,
    @SerializedName("placeName") val placeName: String,
    @SerializedName("placeBusinessStatus") val placeBusinessStatus: String,
    @SerializedName("placeAddress") val placeAddress: String,
    @SerializedName("placeTypes") val placeTypes: String,
    @SerializedName("placeLatitude") val placeLatitude: String,
    @SerializedName("placeLongitude") val placeLongitude: String,
    @SerializedName("category") val category: String,
    @SerializedName("description") val description: String,
    @SerializedName("status") val status: String,
    @SerializedName("kecamatan") val kecamatan: String,
    @SerializedName("source") val source: String,
    @SerializedName("updatedBy") val updatedBy: String = "System",
    @SerializedName("updatedAt") val updatedAt: Long = System.currentTimeMillis(),
    @SerializedName("isActive") val isActive: Boolean = true
)