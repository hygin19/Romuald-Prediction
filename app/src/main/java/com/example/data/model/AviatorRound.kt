package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "aviator_rounds")
data class AviatorRound(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val roundNumber: Long,
    val multiplier: Double,
    val timestampMillis: Long,
    val madagascarTime: String, // E.g., "16:45:22"
    val madagascarDate: String, // E.g., "14/08/2026"
    val categoryName: String,   // "BLEU", "VIOLET", "ROSE", "VERT"
    val serverSeed: String = "",
    val clientSeed: String = "",
    val sha256Hash: String = "",
    val serverPingMs: Int = 42,
    val serverCluster: String = "Spribe EU-AF Live Gateway (IP: 197.149.62.14)"
) {
    val category: MultiplierCategory
        get() = MultiplierCategory.fromString(categoryName)
}
