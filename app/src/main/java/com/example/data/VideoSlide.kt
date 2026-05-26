package com.example.data

import android.os.Parcelable
import androidx.annotation.Keep

@Keep
data class VideoSlide(
    val id: String,
    val type: String, // "IMAGE", "VIDEO_CLIP", "SOLID"
    val titleText: String = "",
    val subtitleText: String = "",
    val durationSec: Float = 3.0f,
    val transitionType: String = "CROSSFADE", // "CROSSFADE", "SLIDE_LEFT", "ZOOM", "BLUR", "NONE"
    val filterType: String = "NORMAL", // "NORMAL", "SEPIA", "RETRO", "NOIR", "WARM"
    val mediaUrl: String, // Hex color or preset drawable name
    val presetNameKhmer: String = "" // Display title in Khmer
)
