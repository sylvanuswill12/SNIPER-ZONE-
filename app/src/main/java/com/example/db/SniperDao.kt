package com.example.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SniperDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun getPlayerProfile(): Flow<PlayerEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayerProfile(player: PlayerEntity)

    @Update
    suspend fun updatePlayerProfile(player: PlayerEntity)

    @Query("SELECT * FROM weapon_progress")
    fun getAllWeapons(): Flow<List<WeaponProgressEntity>>

    @Query("SELECT * FROM weapon_progress WHERE weaponId = :weaponId")
    suspend fun getWeaponById(weaponId: String): WeaponProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeapons(weapons: List<WeaponProgressEntity>)

    @Update
    suspend fun updateWeapon(weapon: WeaponProgressEntity)

    @Query("SELECT * FROM mission_records")
    fun getAllMissionRecords(): Flow<List<MissionRecordEntity>>

    @Query("SELECT * FROM mission_records WHERE missionId = :missionId")
    suspend fun getMissionRecord(missionId: String): MissionRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissionRecords(records: List<MissionRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateMissionRecord(record: MissionRecordEntity)

    @Query("SELECT * FROM skill_ranks")
    fun getAllSkillRanks(): Flow<List<SkillRankEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkillRanks(ranks: List<SkillRankEntity>)

    @Update
    suspend fun updateSkillRank(rank: SkillRankEntity)
}
