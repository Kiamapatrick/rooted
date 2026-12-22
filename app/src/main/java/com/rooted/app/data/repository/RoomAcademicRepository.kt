package com.rooted.app.data.repository

import android.content.Context
import com.rooted.app.data.local.AcademicCheckEntity
import com.rooted.app.data.local.AcademicDao
import com.rooted.app.domain.model.AcademicPlan
import com.rooted.app.domain.repository.AcademicRepository
import com.rooted.app.domain.util.AcademicPlanParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomAcademicRepository(
    private val context: Context,
    private val academicDao: AcademicDao
) : AcademicRepository {

    @Volatile
    private var cachedPlan: AcademicPlan? = null

    override suspend fun plan(): AcademicPlan {
        cachedPlan?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedPlan?.let { return@withContext it }
            val json = context.assets.open("academics/academics_plan.json").bufferedReader().use { it.readText() }
            val parsed = AcademicPlanParser.parse(json)
            cachedPlan = parsed
            parsed
        }
    }

    override fun observeChecks(): Flow<Map<String, Boolean>> {
        return academicDao.observeAll().map { list ->
            list.associate { it.itemId to it.done }
        }
    }

    override suspend fun setDone(itemId: String, done: Boolean) {
        academicDao.upsert(
            AcademicCheckEntity(
                itemId = itemId,
                done = done,
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
