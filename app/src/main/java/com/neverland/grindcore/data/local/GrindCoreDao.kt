package com.neverland.grindcore.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GrindCoreDao {
    @Transaction
    @Query("SELECT * FROM skills WHERE deletedAtEpochMs IS NULL")
    fun observeSkillsWithSubskills(): Flow<List<SkillWithSubskills>>

    @Transaction
    @Query("SELECT * FROM skills WHERE id = :id AND deletedAtEpochMs IS NULL")
    fun observeSkill(id: Long): Flow<SkillWithSubskills?>

    @Query("SELECT skillId, SUM(durationSeconds) AS totalDurationSeconds, SUM(score) AS totalScore FROM practice_sessions GROUP BY skillId")
    fun observeSkillVolumes(): Flow<List<SkillVolume>>

    @Query("SELECT subskillId, SUM(durationSeconds) AS totalDurationSeconds, SUM(score) AS totalScore FROM practice_sessions WHERE subskillId IS NOT NULL GROUP BY subskillId")
    fun observeSubskillVolumes(): Flow<List<SubskillVolume>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: SkillEntity): Long

    @Update
    suspend fun updateSkill(skill: SkillEntity)

    @Query("UPDATE skills SET deletedAtEpochMs = :deletedAtEpochMs WHERE id = :skillId")
    suspend fun softDeleteSkill(skillId: Long, deletedAtEpochMs: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubskill(subskill: SubskillEntity): Long

    @Update
    suspend fun updateSubskill(subskill: SubskillEntity)

    @Delete
    suspend fun deleteSubskill(subskill: SubskillEntity)

    @Query("SELECT * FROM subskills WHERE id = :id")
    suspend fun getSubskill(id: Long): SubskillEntity?

    @Insert
    suspend fun insertSession(session: PracticeSessionEntity): Long

    @Query("UPDATE skills SET lastUsedAtEpochMs = :epochMs WHERE id = :skillId")
    suspend fun updateSkillLastUsed(skillId: Long, epochMs: Long)

    @Query("SELECT * FROM practice_sessions ORDER BY startedAtEpochMs DESC")
    fun observeSessions(): Flow<List<PracticeSessionEntity>>

    @Query("SELECT * FROM practice_sessions WHERE skillId = :skillId ORDER BY startedAtEpochMs DESC")
    fun observeSessionsForSkill(skillId: Long): Flow<List<PracticeSessionEntity>>

    @Query("SELECT * FROM practice_sessions WHERE skillId = :skillId AND subskillId = :subskillId ORDER BY startedAtEpochMs DESC")
    fun observeSessionsForSubskill(skillId: Long, subskillId: Long): Flow<List<PracticeSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Query("DELETE FROM reminders WHERE subskillId = :subskillId")
    suspend fun deleteRemindersForSubskill(subskillId: Long)

    @Query("SELECT * FROM reminders WHERE deliveredAtEpochMs IS NULL AND triggerAtEpochMs <= :nowEpochMs")
    suspend fun dueReminders(nowEpochMs: Long): List<ReminderEntity>

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("SELECT * FROM skills ORDER BY manualOrder")
    suspend fun exportSkills(): List<SkillEntity>

    @Query("SELECT * FROM subskills ORDER BY skillId, manualOrder")
    suspend fun exportSubskills(): List<SubskillEntity>

    @Query("SELECT * FROM practice_sessions ORDER BY startedAtEpochMs")
    suspend fun exportSessions(): List<PracticeSessionEntity>

    @Query("SELECT * FROM reminders ORDER BY triggerAtEpochMs")
    suspend fun exportReminders(): List<ReminderEntity>
}
