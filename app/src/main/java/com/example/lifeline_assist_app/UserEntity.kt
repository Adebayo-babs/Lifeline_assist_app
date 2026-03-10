package com.example.lifeline_assist_app

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,         // store bcrypt/SHA-256 hash, never plain text
    val bloodType: String = "",
    val allergies: String = "",
    val medicalNotes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,                  // FK → users.id
    val name: String,
    val phone: String,
    val relationship: String,         // e.g. "Mother", "Friend", "Doctor"
    val priority: Int = 1,            // 1 = highest priority
    val isActive: Boolean = true
)

@Entity(tableName = "sos_logs")
data class SosLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val status: String = "SENT",      // SENT | DELIVERED | FAILED
    val contactsNotified: Int = 0
)

@Entity(tableName = "first_aid_guides")
data class FirstAidGuideEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,             // e.g. "Cardiac", "Burns", "Choking"
    val title: String,
    val symptoms: String,             // pipe-separated list: "chest pain|shortness of breath"
    val steps: String,                // JSON array of step strings
    val severity: String = "HIGH",    // HIGH | MEDIUM | LOW
    val iconName: String = "",        // maps to a Compose icon
    val isOfflineAvailable: Boolean = true
)

@Entity(tableName = "nearby_locations")
data class NearbyLocationEntity(
    @PrimaryKey val placeId: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String = "",
    val type: String = "HOSPITAL",    // HOSPITAL | CLINIC | PHARMACY
    val distanceKm: Double = 0.0,
    val cachedAt: Long = System.currentTimeMillis()
)


