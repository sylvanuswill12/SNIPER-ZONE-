package com.example.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerEntity::class,
        WeaponProgressEntity::class,
        MissionRecordEntity::class,
        SkillRankEntity::class,
        MissionEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SniperDatabase : RoomDatabase() {
    abstract fun sniperDao(): SniperDao
    abstract fun missionDao(): MissionDao

    companion object {
        @Volatile
        private var INSTANCE: SniperDatabase? = null

        fun getInstance(context: Context): SniperDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SniperDatabase::class.java,
                    "sniper_zone_elite_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
