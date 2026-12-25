package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID

object B2Config {
    private const val PLACEHOLDER_BUCKET = "YOUR_B2_BUCKET"
    private const val PLACEHOLDER_KEY_ID = "YOUR_B2_KEY_ID"
    private const val PLACEHOLDER_APP_KEY = "YOUR_B2_APPLICATION_KEY"

    val bucket: String get() = BuildConfig.B2_BUCKET.trim()
    val keyId: String get() = BuildConfig.B2_KEY_ID.trim()
    val applicationKey: String get() = BuildConfig.B2_APPLICATION_KEY.trim()

    val isConfigured: Boolean
        get() = bucket.isNotEmpty() && bucket != PLACEHOLDER_BUCKET &&
            keyId.isNotEmpty() && keyId != PLACEHOLDER_KEY_ID &&
            applicationKey.isNotEmpty() && applicationKey != PLACEHOLDER_APP_KEY
}

data class B2UploadResult(
    val fileName: String,
    val fileId: String,
    val downloadUrl: String
)

/**
 * Lightweight Backblaze B2 Native API client reading credentials exclusively from BuildConfig.
 * For production apps, proxy uploads through a backend using short-lived signed upload URLs
 * instead of shipping a B2 Application Key inside an APK.
 */
object B2MediaClient {
    suspend fun uploadImageUri(
        context: Context,
        uriString: String,
        folder: String = "campus"
    ): Result<B2UploadResult> = withContext(Dispatchers.IO) {
        runCatching {
            check(B2Config.isConfigured) {
                "Backblaze B2 credentials are not configured in the AI Studio Secrets panel."
            }
            val uri = Uri.parse(uriString)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Could not read selected image.")
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val ext = when {
                mimeType.contains("png", ignoreCase = true) -> "png"
                mimeType.contains("webp", ignoreCase = true) -> "webp"
                else -> "jpg"
            }

            // 1. Authorize account
            val basicAuth = Base64.encodeToString(
                "${B2Config.keyId}:${B2Config.applicationKey}".toByteArray(Charsets.UTF_8),
                Base64.NO_WRAP
            )
            val authJson = httpGetJson(
                url = "https://api.backblazeb2.com/b2api/v3/b2_authorize_account",
                headers = mapOf("Authorization" to "Basic $basicAuth")
            )
            val apiUrl = authJson.getJSONObject("apiInfo")
                .getJSONObject("storageApi")
                .getString("apiUrl")
            val downloadBase = authJson.getJSONObject("apiInfo")
                .getJSONObject("storageApi")
                .getString("downloadUrl")
            val authToken = authJson.getString("authorizationToken")
            val accountId = authJson.getString("accountId")

            // 2. Resolve bucketId (bucket-scoped key returns it directly under apiInfo.storageApi)
            val storageApi = authJson.getJSONObject("apiInfo").getJSONObject("storageApi")
            val bucketId = storageApi.optString("bucketId").takeIf { it.isNotBlank() }
                ?: resolveBucketId(apiUrl, authToken, accountId, B2Config.bucket)

            // 3. Get upload URL
            val uploadUrlJson = httpPostJson(
                url = "$apiUrl/b2api/v3/b2_get_upload_url",
                headers = mapOf("Authorization" to authToken),
                body = JSONObject().put("bucketId", bucketId)
            )
            val uploadUrl = uploadUrlJson.getString("uploadUrl")
            val uploadToken = uploadUrlJson.getString("authorizationToken")

            // 4. Upload file with SHA-1 integrity hash
            val fileName = "$folder/${UUID.randomUUID()}.$ext"
            val sha1 = MessageDigest.getInstance("SHA-1")
                .digest(bytes)
                .joinToString("") { "%02x".format(it) }

            val uploadConn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("Authorization", uploadToken)
                setRequestProperty("X-Bz-File-Name", Uri.encode(fileName, "/"))
                setRequestProperty("Content-Type", mimeType)
                setRequestProperty("X-Bz-Content-Sha1", sha1)
                setFixedLengthStreamingMode(bytes.size)
            }
            try {
                uploadConn.outputStream.use { it.write(bytes) }
                val code = uploadConn.responseCode
                val text = (if (code in 200..299) uploadConn.inputStream else uploadConn.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    error("B2 upload failed ($code): $text")
                }
                val resp = JSONObject(text)
                val fileId = resp.getString("fileId")
                val uploadedName = resp.getString("fileName")
                B2UploadResult(
                    fileName = uploadedName,
                    fileId = fileId,
                    downloadUrl = "$downloadBase/file/${B2Config.bucket}/$uploadedName"
                )
            } finally {
                uploadConn.disconnect()
            }
        }
    }

    private fun resolveBucketId(
        apiUrl: String,
        authToken: String,
        accountId: String,
        bucketName: String
    ): String {
        val resp = httpPostJson(
            url = "$apiUrl/b2api/v3/b2_list_buckets",
            headers = mapOf("Authorization" to authToken),
            body = JSONObject()
                .put("accountId", accountId)
                .put("bucketName", bucketName)
        )
        val buckets = resp.getJSONArray("buckets")
        if (buckets.length() == 0) {
            error("Backblaze B2 bucket '$bucketName' was not found for this key.")
        }
        return buckets.getJSONObject(0).getString("bucketId")
    }

    private fun httpGetJson(url: String, headers: Map<String, String>): JSONObject {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return readJson(conn)
    }

    private fun httpPostJson(url: String, headers: Map<String, String>, body: JSONObject): JSONObject {
        val payload = body.toString().toByteArray(Charsets.UTF_8)
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Content-Type", "application/json")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
            setFixedLengthStreamingMode(payload.size)
        }
        conn.outputStream.use { it.write(payload) }
        return readJson(conn)
    }

    private fun readJson(conn: HttpURLConnection): JSONObject {
        try {
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                error("B2 request failed ($code): $text")
            }
            return JSONObject(text)
        } finally {
            conn.disconnect()
        }
    }
}
