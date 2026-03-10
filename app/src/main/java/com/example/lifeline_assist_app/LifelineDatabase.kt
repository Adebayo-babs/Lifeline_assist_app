package com.example.lifeline_assist_app

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        EmergencyContactEntity::class,
        SosLogEntity::class,
        FirstAidGuideEntity::class,
        NearbyLocationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LifelineDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun sosLogDao(): SosLogDao
    abstract fun firstAidGuideDao(): FirstAidGuideDao
    abstract fun nearbyLocationDao(): NearbyLocationDao

    companion object {
        @Volatile private var INSTANCE: LifelineDatabase? = null

        fun getInstance(context: android.content.Context): LifelineDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    LifelineDatabase::class.java,
                    "lifeline_assist_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}