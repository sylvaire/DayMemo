package com.sun.daymemo.data

import com.sun.daymemo.model.Anniversary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AnniversaryRepository(private val dao: AnniversaryDao) {
    val allAnniversaries: Flow<List<Anniversary>> = dao.getAllAnniversaries()

    suspend fun getById(id: Int): Anniversary? = dao.getAnniversaryById(id)

    suspend fun getAnniversariesWithReminder(): List<Anniversary> =
            dao.getAnniversariesWithReminder()

    suspend fun getCount(): Int = dao.getCount()

    suspend fun getAllAnniversariesSync(): List<Anniversary> = allAnniversaries.first()

    suspend fun insert(anniversary: Anniversary): Long = dao.insert(anniversary)

    suspend fun insertAll(anniversaries: List<Anniversary>) {
        anniversaries.forEach { dao.insert(it) }
    }

    suspend fun update(anniversary: Anniversary) = dao.update(anniversary)

    suspend fun delete(anniversary: Anniversary) = dao.delete(anniversary)

    suspend fun deleteById(id: Int) = dao.deleteById(id)
}
