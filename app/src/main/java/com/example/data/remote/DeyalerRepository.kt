package com.example.data.remote

import com.example.data.model.AccessPersonRequest
import com.example.data.model.CheckIdResponse
import com.example.data.model.CreatePersonRequest
import com.example.data.model.CreatePersonResponse
import com.example.data.model.HealthResponse
import com.example.data.model.HomepageResponse
import com.example.data.model.PersonDto
import com.example.data.model.PersonResponse
import com.example.data.model.SearchResponse
import com.example.data.model.StorageResponse
import com.example.data.model.StorageUploadFile
import com.example.data.model.StorageUploadRequest
import com.example.data.model.TreeResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class StorageEndpoint(
    val id: String,
    val uploadUrl: String,
    val viewUrl: String
)

sealed class PersonFetchResult {
    data class Success(val person: PersonDto, val familyAccess: Boolean) : PersonFetchResult()
    data class PrivateAccessRequired(val personId: String) : PersonFetchResult()
    data object NotFound : PersonFetchResult()
    data class Error(val message: String) : PersonFetchResult()
}

class DeyalerRepository {

    companion object {
        const val API_BASE = "https://deyaler.jannatsonaamar.workers.dev"

        val STORAGE_ENDPOINTS = listOf(
            StorageEndpoint(
                id = "A",
                uploadUrl = "https://script.google.com/macros/s/AKfycby-rtMQ3x0qRHD86ZvOGmgTwa9F7zmmPVUKa00ioIPNKXPI7ylMgQJs8IRUNz4WhGOsIw/exec",
                viewUrl = "https://script.google.com/macros/s/AKfycby-rtMQ3x0qRHD86ZvOGmgTwa9F7zmmPVUKa00ioIPNKXPI7ylMgQJs8IRUNz4WhGOsIw/exec"
            ),
            StorageEndpoint(
                id = "B",
                uploadUrl = "https://script.google.com/macros/s/AKfycbzzGBlbZkCuKHhBEJUg6AKkkSrvbC7txrqBklzAZNa09632dyZ14zHEnwjEdreme_Q1/exec",
                viewUrl = "https://script.google.com/macros/s/AKfycbyQPhJhTMUJqWLTf8mL9_NyO9H3xmK39XB-Z3ltuOrdc9jKtuZGnJ95lVzbBF3Y54fy/exec"
            )
        )
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val plainTextMediaType = "text/plain; charset=utf-8".toMediaType()

    suspend fun checkHealth(): Result<HealthResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$API_BASE/api/health")
                .header("Cache-Control", "no-store")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) error("HTTP ${response.code}")
                json.decodeFromString<HealthResponse>(body)
            }
        }
    }

    suspend fun fetchHomepage(): Result<HomepageResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$API_BASE/api/homepage")
                .header("Cache-Control", "no-store")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) error("সার্ভার ত্রুটি (HTTP ${response.code})")
                val parsed = json.decodeFromString<HomepageResponse>(body)
                if (!parsed.success) error("হোমপেজ ডাটা লোড করা যায়নি")
                parsed
            }
        }
    }

    suspend fun searchPeople(query: String): Result<SearchResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val request = Request.Builder()
                .url("$API_BASE/api/search?q=$encoded")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val parsed = json.decodeFromString<SearchResponse>(body)
                if (!response.isSuccessful || !parsed.success) {
                    error(parsed.message ?: "খুঁজে পাওয়া যায়নি (HTTP ${response.code})")
                }
                parsed
            }
        }
    }

    suspend fun fetchPublicPerson(id: String): PersonFetchResult = withContext(Dispatchers.IO) {
        try {
            val encoded = URLEncoder.encode(id.trim(), "UTF-8")
            val request = Request.Builder()
                .url("$API_BASE/api/person?id=$encoded")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.code == 403) {
                    return@withContext PersonFetchResult.PrivateAccessRequired(id.trim())
                }
                if (response.code == 404) {
                    return@withContext PersonFetchResult.NotFound
                }
                val parsed = runCatching { json.decodeFromString<PersonResponse>(body) }.getOrNull()
                if (response.isSuccessful && parsed?.success == true && parsed.person != null) {
                    PersonFetchResult.Success(parsed.person, familyAccess = false)
                } else {
                    PersonFetchResult.Error(parsed?.message ?: "প্রোফাইল খোলা যায়নি (HTTP ${response.code})")
                }
            }
        } catch (e: Exception) {
            PersonFetchResult.Error("ইন্টারনেট সংযোগ পরীক্ষা করুন: ${e.localizedMessage ?: "ত্রুটি"}")
        }
    }

    suspend fun unlockPrivatePerson(id: String, key: String): Result<PersonDto> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = json.encodeToString(AccessPersonRequest(id = id.trim(), key = key))
            val request = Request.Builder()
                .url("$API_BASE/api/person/access")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val parsed = runCatching { json.decodeFromString<PersonResponse>(body) }.getOrNull()
                if (response.isSuccessful && parsed?.success == true && parsed.person != null) {
                    parsed.person
                } else {
                    val msg = if (parsed?.message == "Invalid access key") {
                        "Access Key সঠিক নয়।"
                    } else {
                        parsed?.message ?: "প্রোফাইল খোলা যায়নি।"
                    }
                    error(msg)
                }
            }
        }
    }

    suspend fun checkPersonIdExists(id: String): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(id, "UTF-8")
            val request = Request.Builder()
                .url("$API_BASE/api/person/check?id=$encoded")
                .header("Cache-Control", "no-store")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) error("Person ID যাচাই করা যায়নি (HTTP ${response.code})")
                val parsed = json.decodeFromString<CheckIdResponse>(body)
                if (!parsed.success) error(parsed.message ?: "Person ID যাচাই করা যায়নি।")
                parsed.exists
            }
        }
    }

    suspend fun uploadPhotosToStorage(
        storageId: String,
        personId: String,
        files: List<StorageUploadFile>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val storage = STORAGE_ENDPOINTS.find { it.id.equals(storageId, ignoreCase = true) }
                ?: STORAGE_ENDPOINTS.first()
            val payload = json.encodeToString(StorageUploadRequest(personId = personId, files = files))
            val request = Request.Builder()
                .url(storage.uploadUrl)
                .post(payload.toRequestBody(plainTextMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                // Apps Script web apps can redirect on POST; accept 2xx/3xx as sent cleanly.
                if (response.code >= 500) {
                    error("Storage ${storage.id}-এ ছবি পাঠানো যায়নি (HTTP ${response.code})")
                }
            }
        }
    }

    suspend fun createPerson(requestBody: CreatePersonRequest): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = json.encodeToString(requestBody)
            val request = Request.Builder()
                .url("$API_BASE/api/person/create")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val parsed = runCatching { json.decodeFromString<CreatePersonResponse>(body) }.getOrNull()
                if (!response.isSuccessful || parsed?.success != true) {
                    error(parsed?.message ?: "তথ্য সংরক্ষণ করা যায়নি (HTTP ${response.code})")
                }
                parsed.id ?: requestBody.id
            }
        }
    }

    suspend fun fetchPersonStorageMedia(
        personId: String,
        preferredStorageServer: String
    ): StorageResponse? = withContext(Dispatchers.IO) {
        val preferred = STORAGE_ENDPOINTS.find {
            it.id.equals(preferredStorageServer.trim(), ignoreCase = true)
        }

        if (preferred != null) {
            return@withContext fetchFromSingleStorage(preferred, personId)
        }

        for (storage in STORAGE_ENDPOINTS) {
            val result = fetchFromSingleStorage(storage, personId)
            if (result != null && result.success && (result.images.isNotEmpty() || result.details.isNotBlank())) {
                return@withContext result
            }
        }
        null
    }

    private fun fetchFromSingleStorage(storage: StorageEndpoint, personId: String): StorageResponse? {
        return try {
            val encoded = URLEncoder.encode(personId.trim(), "UTF-8")
            val url = "${storage.viewUrl.trimEnd('/')}?id=$encoded"
            val request = Request.Builder()
                .url(url)
                .header("Cache-Control", "no-store")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val raw = response.body?.string()?.trim().orEmpty()
                if (raw.isEmpty()) return null
                val direct = runCatching { json.decodeFromString<StorageResponse>(raw) }.getOrNull()
                if (direct != null) return direct

                // Handle JSONP wrapper e.g. callback({...});
                val cleaned = raw
                    .replace(Regex("^[^(]*\\("), "")
                    .replace(Regex("\\);?\\s*$"), "")
                runCatching { json.decodeFromString<StorageResponse>(cleaned) }.getOrNull()
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchFamilyTree(requestedId: String? = null): Result<TreeResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val querySuffix = if (!requestedId.isNullOrBlank()) {
                "?id=${URLEncoder.encode(requestedId.trim(), "UTF-8")}"
            } else {
                ""
            }
            val request = Request.Builder()
                .url("$API_BASE/api/tree$querySuffix")
                .header("Cache-Control", "no-store")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val parsed = json.decodeFromString<TreeResponse>(body)
                if (!response.isSuccessful || !parsed.success) {
                    error(parsed.message ?: "Family Tree ডাটা পাওয়া যায়নি (HTTP ${response.code})")
                }
                parsed
            }
        }
    }
}
