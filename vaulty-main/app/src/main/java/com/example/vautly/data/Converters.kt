package com.example.vautly.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromEntryType(value: EntryType): String {
        return value.name
    }
    
    @TypeConverter
    fun toEntryType(value: String): EntryType {
        return EntryType.valueOf(value)
    }
}
