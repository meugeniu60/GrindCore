package com.neverland.grindcore.data.repository

import com.neverland.grindcore.data.local.GrindCoreDao
import com.neverland.grindcore.data.local.toDomain
import com.neverland.grindcore.data.local.toEntity
import com.neverland.grindcore.domain.PracticeSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(
    private val dao: GrindCoreDao
) {
    fun observeSessions(skillId: Long? = null, subskillId: Long? = null): Flow<List<PracticeSession>> {
        val source = when {
            skillId != null && subskillId != null -> dao.observeSessionsForSubskill(skillId, subskillId)
            skillId != null -> dao.observeSessionsForSkill(skillId)
            else -> dao.observeSessions()
        }
        return source.map { rows -> rows.map { it.toDomain() } }
    }

    suspend fun recordSession(session: PracticeSession): Long {
        val id = dao.insertSession(session.toEntity())
        dao.updateSkillLastUsed(session.skillId, session.endedAt.toEpochMilli())
        return id
    }
}
