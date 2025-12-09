package com.sun.daymemo.data

import androidx.room.TypeConverter
import com.sun.daymemo.model.CalendarType

class Converters {
    @TypeConverter
    fun fromCalendarType(value: CalendarType): String = value.name

    @TypeConverter
    fun toCalendarType(value: String): CalendarType = CalendarType.valueOf(value)
}
