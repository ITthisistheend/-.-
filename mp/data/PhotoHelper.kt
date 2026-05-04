// com.example.mp.data.PhotoHelper.kt
package com.example.mp.data

import android.content.Context

object PhotoHelper {

    private val PHOTO_EXTENSIONS = listOf("jpg", "jpeg", "png", "webp")


    fun hasPhoto(context: Context, svgId: String): Boolean {
        if (svgId.isBlank() || svgId == "nan") return false

        val assetManager = context.assets
        return PHOTO_EXTENSIONS.any { ext ->
            try {
                assetManager.open("photos/$svgId.$ext").close()
                true
            } catch (e: Exception) {
                false
            }
        }
    }


    fun getPhotoFileName(context: Context, svgId: String): String? {
        if (svgId.isBlank() || svgId == "nan") return null

        val assetManager = context.assets
        return PHOTO_EXTENSIONS.firstOrNull { ext ->
            try {
                assetManager.open("photos/$svgId.$ext").close()
                true
            } catch (e: Exception) {
                false
            }
        }?.let { ext -> "photos/$svgId.$ext" }
    }
}