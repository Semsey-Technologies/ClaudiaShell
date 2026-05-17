package com.semseytech.claudiashell

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

@Serializable
data class ModuleMetadata(
    val id: String,
    val name: String,
    val description: String,
    val version: String,
    val icon: String,
    val download: String
)

@Serializable
data class ModuleStoreIndex(
    val modules: List<ModuleMetadata>
)

object ModuleStoreManager {
    private const val INDEX_URL = "https://raw.githubusercontent.com/Semsey-Technologies/modules/main/store/index.json"
    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchModules(): Result<List<ModuleMetadata>> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(INDEX_URL).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext Result.failure(Exception("Failed to fetch index: ${response.code}"))
                val body = response.body?.string() ?: return@withContext Result.failure(Exception("Empty response body"))
                val index = json.decodeFromString<ModuleStoreIndex>(body)
                Result.success(index.modules)
            }
        } catch (e: Exception) {
            Log.e("ModuleStore", "Error fetching modules", e)
            Result.failure(e)
        }
    }

    suspend fun downloadModule(context: Context, metadata: ModuleMetadata): Result<File> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url(metadata.download).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext Result.failure(Exception("Failed to download module: ${response.code}"))
                
                val modulesDir = File(context.filesDir, "modules")
                if (!modulesDir.exists()) modulesDir.mkdirs()
                
                val outputFile = File(modulesDir, "${metadata.id}.jar")
                response.body?.byteStream()?.use { input ->
                    FileOutputStream(outputFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Result.success(outputFile)
            }
        } catch (e: Exception) {
            Log.e("ModuleStore", "Error downloading module ${metadata.id}", e)
            Result.failure(e)
        }
    }
}
