package com.sun.daymemo.utils

import android.content.Context
import android.net.Uri
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.CalendarType
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import org.json.JSONArray
import org.json.JSONObject

/** 导入导出工具类 */
object ImportExportUtils {

    private const val VERSION = 1
    private const val KEY_VERSION = "version"
    private const val KEY_EXPORT_TIME = "exportTime"
    private const val KEY_ANNIVERSARIES = "anniversaries"

    /** 将纪念日列表导出为JSON字符串 */
    fun exportToJson(anniversaries: List<Anniversary>): String {
        val root = JSONObject()
        root.put(KEY_VERSION, VERSION)
        root.put(KEY_EXPORT_TIME, System.currentTimeMillis())

        val jsonArray = JSONArray()
        anniversaries.forEach { anniversary ->
            val obj =
                    JSONObject().apply {
                        put("id", anniversary.id)
                        put("name", anniversary.name)
                        put("date", anniversary.date)
                        put("notes", anniversary.notes ?: "")
                        put("weekly", anniversary.weekly)
                        put("monthly", anniversary.monthly)
                        put("yearly", anniversary.yearly)
                        put("calendarType", anniversary.calendarType.name)
                        put("lunarMonth", anniversary.lunarMonth)
                        put("lunarDay", anniversary.lunarDay)
                        put("isLeapMonth", anniversary.isLeapMonth)
                        put("isReminderEnabled", anniversary.isReminderEnabled)
                        put("reminderTime", anniversary.reminderTime)
                        put("reminderAdvanceDays", anniversary.reminderAdvanceDays)
                        put("repeatReminder", anniversary.repeatReminder)
                    }
            jsonArray.put(obj)
        }
        root.put(KEY_ANNIVERSARIES, jsonArray)

        return root.toString(2)
    }

    /** 从JSON字符串解析纪念日列表 */
    fun importFromJson(jsonString: String): List<Anniversary> {
        val result = mutableListOf<Anniversary>()
        val root = JSONObject(jsonString)

        val jsonArray = root.getJSONArray(KEY_ANNIVERSARIES)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val anniversary =
                    Anniversary(
                            id = 0, // 使用0让数据库自动生成新ID
                            name = obj.getString("name"),
                            date = obj.optString("date", ""),
                            notes = obj.optString("notes", null).takeIf { it.isNotBlank() },
                            weekly = obj.optBoolean("weekly", false),
                            monthly = obj.optBoolean("monthly", false),
                            yearly = obj.optBoolean("yearly", false),
                            calendarType =
                                    try {
                                        CalendarType.valueOf(
                                                obj.optString("calendarType", "GREGORIAN")
                                        )
                                    } catch (e: Exception) {
                                        CalendarType.GREGORIAN
                                    },
                            lunarMonth = obj.optInt("lunarMonth", 1),
                            lunarDay = obj.optInt("lunarDay", 1),
                            isLeapMonth = obj.optBoolean("isLeapMonth", false),
                            isReminderEnabled = obj.optBoolean("isReminderEnabled", false),
                            reminderTime = obj.optString("reminderTime", "09:00"),
                            reminderAdvanceDays = obj.optInt("reminderAdvanceDays", 0),
                            repeatReminder = obj.optBoolean("repeatReminder", false)
                    )
            result.add(anniversary)
        }

        return result
    }

    /** 将JSON写入到URI指向的文件 */
    fun writeToUri(context: Context, uri: Uri, content: String): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(content)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /** 从URI读取JSON内容 */
    fun readFromUri(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                    reader.readText()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
