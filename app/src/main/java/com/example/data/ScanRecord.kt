package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.models.IdentityModel

@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val qrHash: String,
    val rawPayload: String,
    val scannedAt: Long = System.currentTimeMillis(),
    val extractedData: IdentityModel
)
