package com.example.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

@Serializable
data class HealthResponse(
    val success: Boolean = false,
    val service: String = "",
    val status: String = ""
)

@Serializable
data class StatisticsDto(
    val total: Int = 0,
    val alive: Int = 0,
    val deceased: Int = 0
)

@Serializable
data class HomepageResponse(
    val success: Boolean = false,
    val date: String = "",
    val statistics: StatisticsDto = StatisticsDto(),
    val birthdays: List<PersonDto> = emptyList(),
    val featured: PersonDto? = null
)

@Serializable
data class SearchResponse(
    val success: Boolean = false,
    val query: String = "",
    val count: Int = 0,
    val results: List<PersonDto> = emptyList(),
    val message: String? = null
)

@Serializable
data class PersonResponse(
    val success: Boolean = false,
    val authorized: Boolean = false,
    val person: PersonDto? = null,
    val message: String? = null
)

@Serializable
data class PersonDto(
    val id: String = "",
    val name: String = "",
    val avatar: String = "",
    val gender: String = "",
    val dateOfBirth: String = "",
    val deathDate: String = "",
    val status: JsonElement? = null,
    val father: String = "",
    val village: String = "",
    val upazilla: String = "",
    val zilla: String = "",
    val joinDate: String = "",
    val todayDate: String = "",
    val reviewStatus: String = "",
    val visibility: String = "",
    val storageServer: String = ""
) {
    fun isAlive(): Boolean {
        val primitive = status as? JsonPrimitive
        val boolVal = primitive?.booleanOrNull
        if (boolVal == false) return false
        val strVal = primitive?.content?.trim()?.lowercase().orEmpty()
        if (strVal in setOf("false", "deceased", "dead", "মৃত")) return false
        if (deathDate.trim().isNotEmpty()) return false
        return true
    }

    fun formattedAddress(): String = listOf(village, upazilla, zilla)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(", ")
}

@Serializable
data class AccessPersonRequest(
    val id: String,
    val key: String
)

@Serializable
data class CheckIdResponse(
    val success: Boolean = false,
    val exists: Boolean = false,
    val id: String? = null,
    val message: String? = null
)

@Serializable
data class CreatePersonRequest(
    val id: String,
    val name: String,
    val father: String,
    val village: String,
    val upazilla: String,
    val zilla: String,
    val dateOfBirth: String,
    val deathDate: String,
    val status: Boolean,
    val key: String = "",
    val visibility: String = "private",
    val todayDate: String,
    val reviewStatus: String = "under_review",
    val storageServer: String
)

@Serializable
data class CreatePersonResponse(
    val success: Boolean = false,
    val id: String? = null,
    val message: String? = null
)

@Serializable
data class TreePersonDto(
    val name: String = "নাম নেই",
    val gender: String = ""
)

@Serializable
data class TreeRelationshipDto(
    val from: String = "",
    val to: String = "",
    val type: String = ""
)

@Serializable
data class TreeResponse(
    val success: Boolean = false,
    val rootId: String? = null,
    val people: Map<String, TreePersonDto> = emptyMap(),
    val relationships: List<TreeRelationshipDto> = emptyList(),
    val message: String? = null
)

@Serializable
data class StorageImageDto(
    val url: String = "",
    val name: String = "",
    val createdAt: String = "",
    val mimeType: String = ""
)

@Serializable
data class StorageResponse(
    val success: Boolean = false,
    val details: String = "",
    val images: List<StorageImageDto> = emptyList()
)

@Serializable
data class StorageUploadFile(
    val name: String,
    val mimeType: String,
    val data: String
)

@Serializable
data class StorageUploadRequest(
    val personId: String,
    val files: List<StorageUploadFile>
)
