package com.example.se.data.model

import java.util.Date

/**
 * Model data untuk menyimpan riwayat perubahan pada lokasi
 */
data class LocationHistory(
    val id: Long,
    val locationId: String,
    val previousVersion: LocationJson,
    val currentVersion: LocationJson,
    val changeType: String,
    val changeDate: Date,
    val changedBy: String
)