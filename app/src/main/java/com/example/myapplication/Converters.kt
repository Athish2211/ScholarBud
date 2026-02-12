package com.example.myapplication

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromQuestionList(questions: List<Question>?): String? {
        return gson.toJson(questions)
    }

    @TypeConverter
    fun toQuestionList(questionsString: String?): List<Question>? {
        if (questionsString == null) {
            return null
        }
        val type = object : TypeToken<List<Question>>() {}.type
        return gson.fromJson(questionsString, type)
    }
}
