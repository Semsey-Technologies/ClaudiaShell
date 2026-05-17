package com.semseytech.claudiashell

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

object HelpManager {
    private const val BASE_URL = "https://raw.githubusercontent.com/Semsey-Technologies/modules/main/docs/"
    private val client = OkHttpClient()

    val helpFiles = listOf(
        "how-to-build-a-module.md",
        "module-store-format.md",
        "permissions-philosophy.md",
        "security-model.md",
        "faq.md"
    )

    suspend fun fetchHelpContent(context: Context, fileName: String): Result<String> = withContext(Dispatchers.IO) {
        val cacheFile = File(context.cacheDir, "help_$fileName")
        
        try {
            val request = Request.Builder().url(BASE_URL + fileName).build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val content = response.body?.string() ?: ""
                    cacheFile.writeText(content)
                    Result.success(content)
                } else {
                    // If network fails, try cache
                    if (cacheFile.exists()) {
                        Result.success(cacheFile.readText())
                    } else {
                        Result.failure(Exception("Failed to fetch help: ${response.code}"))
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("HelpManager", "Error fetching help file $fileName", e)
            if (cacheFile.exists()) {
                Result.success(cacheFile.readText())
            } else {
                Result.failure(e)
            }
        }
    }
}
