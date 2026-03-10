package com.example.lifeline_assist_app

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserById(id: Int): Flow<UserEntity?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getFirstUser(): UserEntity?

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUser(id: Int)
}

@Dao
interface EmergencyContactDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContactEntity): Long

    @Update
    suspend fun updateContact(contact: EmergencyContactEntity)

    @Delete
    suspend fun deleteContact(contact: EmergencyContactEntity)

    @Query("SELECT * FROM emergency_contacts WHERE userId = :userId AND isActive = 1 ORDER BY priority ASC")
    fun getContactsByUser(userId: Int): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts WHERE userId = :userId AND isActive = 1 ORDER BY priority ASC")
    suspend fun getContactsByUserOnce(userId: Int): List<EmergencyContactEntity>

    @Query("SELECT COUNT(*) FROM emergency_contacts WHERE userId = :userId AND isActive = 1")
    fun getContactCount(userId: Int): Flow<Int>
}

@Dao
interface SosLogDao {
    @Insert
    suspend fun insertLog(log: SosLogEntity): Long

    @Update
    suspend fun updateLog(log: SosLogEntity)

    @Query("SELECT * FROM sos_logs WHERE userId = :userId ORDER BY timestamp DESC")
    fun getLogsByUser(userId: Int): Flow<List<SosLogEntity>>

    @Query("SELECT * FROM sos_logs ORDER BY timestamp DESC LIMIT 10")
    fun getRecentLogs(): Flow<List<SosLogEntity>>
}

@Dao
interface FirstAidGuideDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuide(guide: FirstAidGuideEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(guides: List<FirstAidGuideEntity>)

    @Query("SELECT * FROM first_aid_guides ORDER BY category ASC")
    fun getAllGuides(): Flow<List<FirstAidGuideEntity>>

    @Query("SELECT * FROM first_aid_guides WHERE category = :category")
    fun getGuidesByCategory(category: String): Flow<List<FirstAidGuideEntity>>

    @Query("SELECT * FROM first_aid_guides WHERE id = :id LIMIT 1")
    suspend fun getGuideById(id: Int): FirstAidGuideEntity?

    @Query("SELECT * FROM first_aid_guides WHERE title LIKE '%' || :query || '%' OR symptoms LIKE '%' || :query || '%'")
    fun searchGuides(query: String): Flow<List<FirstAidGuideEntity>>

    @Query("SELECT COUNT(*) FROM first_aid_guides")
    suspend fun getCount(): Int

    @Query("SELECT DISTINCT category FROM first_aid_guides ORDER BY category ASC")
    fun getCategories(): Flow<List<String>>
}

@Dao
interface NearbyLocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(locations: List<NearbyLocationEntity>)

    @Query("SELECT * FROM nearby_locations ORDER BY distanceKm ASC")
    fun getAllLocations(): Flow<List<NearbyLocationEntity>>

    @Query("SELECT * FROM nearby_locations WHERE type = :type ORDER BY distanceKm ASC")
    fun getLocationsByType(type: String): Flow<List<NearbyLocationEntity>>

    @Query("DELETE FROM nearby_locations")
    suspend fun clearAll()
}
