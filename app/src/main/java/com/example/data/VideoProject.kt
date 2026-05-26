package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "video_projects")
data class VideoProject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val musicTrack: String = "MELODIC",
    val musicVolume: Float = 0.5f,
    val ratio: String = "16_9", // "16_9", "9_16", "1_1"
    val slidesJson: String, // Stringified list of VideoSlide
    val lastUpdated: Long = System.currentTimeMillis()
)

class Converters {
    @TypeConverter
    fun fromSlidesList(slides: List<VideoSlide>): String {
        val array = JSONArray()
        for (slide in slides) {
            val obj = JSONObject()
            obj.put("id", slide.id)
            obj.put("type", slide.type)
            obj.put("titleText", slide.titleText)
            obj.put("subtitleText", slide.subtitleText)
            obj.put("durationSec", slide.durationSec.toDouble())
            obj.put("transitionType", slide.transitionType)
            obj.put("filterType", slide.filterType)
            obj.put("mediaUrl", slide.mediaUrl)
            obj.put("presetNameKhmer", slide.presetNameKhmer)
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toSlidesList(jsonStr: String?): List<VideoSlide> {
        if (jsonStr.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<VideoSlide>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    VideoSlide(
                        id = obj.optString("id", ""),
                        type = obj.optString("type", "IMAGE"),
                        titleText = obj.optString("titleText", ""),
                        subtitleText = obj.optString("subtitleText", ""),
                        durationSec = obj.optDouble("durationSec", 3.0).toFloat(),
                        transitionType = obj.optString("transitionType", "CROSSFADE"),
                        filterType = obj.optString("filterType", "NORMAL"),
                        mediaUrl = obj.optString("mediaUrl", ""),
                        presetNameKhmer = obj.optString("presetNameKhmer", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
