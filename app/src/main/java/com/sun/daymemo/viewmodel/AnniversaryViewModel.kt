package com.sun.daymemo.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sun.daymemo.data.AnniversaryRepository
import com.sun.daymemo.data.AppDatabase
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.generateSampleData
import com.sun.daymemo.notification.NotificationScheduler
import com.sun.daymemo.utils.ImportExportUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel 用于管理纪念日数据 */
class AnniversaryViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AnniversaryRepository(database.anniversaryDao())

    // 纪念日列表状态 (从数据库实时获取，并按智能排序)
    val anniversaries: StateFlow<List<Anniversary>> =
            repository
                    .allAnniversaries
                    .map { list -> sortAnniversaries(list) }
                    .stateIn(
                            scope = viewModelScope,
                            started = SharingStarted.WhileSubscribed(5000),
                            initialValue = emptyList()
                    )

    /**
     * 智能排序纪念日列表 排序优先级：
     * 1. 今天的纪念日（最高优先）
     * 2. 即将到来的纪念日（按剩余天数升序）
     * 3. 已过去且不重复的纪念日（按过去天数升序）
     */
    private fun sortAnniversaries(list: List<Anniversary>): List<Anniversary> {
        return list.sortedWith(
                compareBy(
                        // 第一优先级：今天的排最前
                        { anniversary ->
                            val days = anniversary.calculateDaysRemaining()
                            if (days == 0) -1 else 0
                        },
                        // 第二优先级：未来的在前，过去的在后
                        { anniversary ->
                            val days = anniversary.calculateDaysRemaining()
                            val isRepeatable =
                                    anniversary.yearly || anniversary.monthly || anniversary.weekly
                            when {
                                days == 0 -> 0 // 今天
                                days > 0 -> 1 // 未来
                                isRepeatable -> 1 // 重复的过去纪念日（会有下次，算未来）
                                else -> 2 // 已过去且不重复
                            }
                        },
                        // 第三优先级：按剩余天数排序
                        { anniversary ->
                            val days = anniversary.calculateDaysRemaining()
                            val isRepeatable =
                                    anniversary.yearly || anniversary.monthly || anniversary.weekly
                            when {
                                days >= 0 -> days // 未来和今天：按天数升序
                                isRepeatable -> days // 重复的：按天数
                                else -> 1000 + (-days) // 已过去：放后面，按过去天数排序
                            }
                        }
                )
        )
    }

    init {
        // 初始化通知调度
        NotificationScheduler.scheduleDailyCheck(application)

        // 如果数据库为空，插入示例数据
        viewModelScope.launch {
            // 等待一下让数据加载完成
            kotlinx.coroutines.delay(500)
            // 检查数据库中是否有数据
            val count = repository.getCount()
            if (count == 0) {
                generateSampleData().forEach { anniversary -> repository.insert(anniversary) }
            }
        }
    }

    /** 添加新的纪念日 */
    fun addAnniversary(anniversary: Anniversary) {
        viewModelScope.launch {
            repository.insert(anniversary)
            // 如果开启了提醒，立即触发一次检查
            if (anniversary.isReminderEnabled) {
                NotificationScheduler.triggerImmediateCheck(getApplication())
            }
        }
    }

    /** 更新现有的纪念日 */
    fun updateAnniversary(anniversary: Anniversary) {
        viewModelScope.launch {
            repository.update(anniversary)
            // 如果开启了提醒，立即触发一次检查
            if (anniversary.isReminderEnabled) {
                NotificationScheduler.triggerImmediateCheck(getApplication())
            }
        }
    }

    /** 删除纪念日 */
    fun deleteAnniversary(id: Int) {
        viewModelScope.launch { repository.deleteById(id) }
    }

    /** 获取指定ID的纪念日 */
    suspend fun getAnniversaryById(id: Int): Anniversary? {
        return repository.getById(id)
    }

    /** 同步获取指定ID的纪念日（在当前列表中查找） */
    fun getAnniversaryByIdSync(id: Int): Anniversary? {
        return anniversaries.value.find { it.id == id }
    }

    /** 导出数据到指定URI */
    fun exportData(uri: Uri, onResult: (Boolean, Int) -> Unit) {
        viewModelScope.launch {
            try {
                val allData = repository.getAllAnniversariesSync()
                val json = ImportExportUtils.exportToJson(allData)
                val success = ImportExportUtils.writeToUri(getApplication(), uri, json)
                onResult(success, allData.size)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false, 0)
            }
        }
    }

    /** 从指定URI导入数据 */
    fun importData(uri: Uri, onResult: (Boolean, Int) -> Unit) {
        viewModelScope.launch {
            try {
                val json = ImportExportUtils.readFromUri(getApplication(), uri)
                if (json != null) {
                    val importedList = ImportExportUtils.importFromJson(json)
                    repository.insertAll(importedList)
                    onResult(true, importedList.size)
                } else {
                    onResult(false, 0)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false, 0)
            }
        }
    }
}
