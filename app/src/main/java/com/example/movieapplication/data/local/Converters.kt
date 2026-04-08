package com.example.movieapplication.data.local
import androidx.room.TypeConverter
import com.example.movieapplication.data.model.Part
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    @TypeConverter
    fun fromPartList(parts: List<Part>): String {
        return Gson().toJson(parts)
    }

    @TypeConverter
    fun toPartList(partsJson: String): List<Part> {
        val type = object : TypeToken<List<Part>>() {}.type
        return Gson().fromJson(partsJson, type)
    }
}