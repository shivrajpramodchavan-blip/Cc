package com.example.model

enum class AppLanguage(val code: String, val nativeLabel: String, val shortCode: String) {
    ENGLISH("en", "English", "EN"),
    HINDI("hi", "हिन्दी", "हि"),
    MARATHI("mr", "मराठी", "म");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}
