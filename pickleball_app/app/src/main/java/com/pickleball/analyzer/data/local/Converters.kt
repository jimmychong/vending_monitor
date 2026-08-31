package com.pickleball.analyzer.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pickleball.analyzer.domain.model.AnalysisResult
import com.pickleball.analyzer.domain.model.CourtCalibration

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromCourtCalibration(value: CourtCalibration?): String? =
        value?.let { gson.toJson(it) }

    @TypeConverter
    fun toCourtCalibration(value: String?): CourtCalibration? =
        value?.let { gson.fromJson(it, CourtCalibration::class.java) }

    @TypeConverter
    fun fromAnalysisResult(value: AnalysisResult?): String? =
        value?.let { gson.toJson(it) }

    @TypeConverter
    fun toAnalysisResult(value: String?): AnalysisResult? =
        value?.let { gson.fromJson(it, AnalysisResult::class.java) }
}
