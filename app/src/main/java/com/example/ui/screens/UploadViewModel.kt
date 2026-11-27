package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CreatePersonRequest
import com.example.data.model.StorageUploadFile
import com.example.data.remote.DeyalerRepository
import com.example.util.BanglaUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class UploadStep {
    PHOTOS, FORM, UPLOADING, SUCCESS
}

data class SelectedPhotoItem(
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long
)

enum class StoragePreference(val label: String) {
    AUTO("অটো (Random A / B)"),
    SERVER_A("Storage Server A"),
    SERVER_B("Storage Server B")
}

data class UploadUiState(
    val step: UploadStep = UploadStep.PHOTOS,
    val selectedPhotos: List<SelectedPhotoItem> = emptyList(),
    val photoSelectionError: String? = null,

    val generatedPersonId: String = "",
    val isCheckingId: Boolean = false,
    val idCheckError: String? = null,

    val name: String = "",
    val father: String = "",
    val village: String = "",
    val upazilla: String = "",
    val zilla: String = "",
    val dateOfBirth: String = "",
    val isAlive: Boolean? = null,
    val deathDate: String = "",
    val storagePreference: StoragePreference = StoragePreference.AUTO,
    val formError: String? = null,

    val showConfirmDialog: Boolean = false,
    val progressPercent: Int = 0,
    val progressMessage: String = "",
    val finalPersonId: String = ""
)

class UploadViewModel(
    private val repository: DeyalerRepository = DeyalerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    fun onPhotosPicked(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val maxBytes = 6L * 1024L * 1024L
            val items = withContext(Dispatchers.IO) {
                uris.map { uri ->
                    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                    var name = "photo_${System.currentTimeMillis()}.jpg"
                    var size = 0L
                    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (cursor.moveToFirst()) {
                            if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                            if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
                        }
                    }
                    if (size <= 0L) {
                        size = context.contentResolver.openInputStream(uri)?.use { it.available().toLong() } ?: 0L
                    }
                    SelectedPhotoItem(uri, name, mime, size)
                }
            }

            val oversized = items.firstOrNull { it.sizeBytes > maxBytes }
            if (oversized != null) {
                _uiState.update {
                    it.copy(
                        selectedPhotos = emptyList(),
                        photoSelectionError = "\"${oversized.name}\" ছবিটি ৬ MB-এর বেশি। অনুগ্রহ করে ছোট ছবি নির্বাচন করুন।"
                    )
                }
                return@launch
            }

            val nonImage = items.firstOrNull { !it.mimeType.startsWith("image/") }
            if (nonImage != null) {
                _uiState.update {
                    it.copy(
                        selectedPhotos = emptyList(),
                        photoSelectionError = "অনুগ্রহ করে শুধু ছবির ফাইল নির্বাচন করুন।"
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    selectedPhotos = items,
                    photoSelectionError = null
                )
            }
        }
    }

    fun removePhotoAt(index: Int) {
        _uiState.update { state ->
            val updated = state.selectedPhotos.toMutableList().also {
                if (index in it.indices) it.removeAt(index)
            }
            state.copy(selectedPhotos = updated)
        }
    }

    fun proceedToForm() {
        if (_uiState.value.selectedPhotos.isEmpty()) {
            _uiState.update { it.copy(photoSelectionError = "প্রথমে অন্তত একটি ছবি নির্বাচন করুন।") }
            return
        }
        _uiState.update { it.copy(step = UploadStep.FORM, photoSelectionError = null, formError = null) }
        generateUniqueId()
    }

    fun backToPhotos() {
        if (_uiState.value.step == UploadStep.UPLOADING) return
        _uiState.update { it.copy(step = UploadStep.PHOTOS, formError = null) }
    }

    fun generateUniqueId() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingId = true, generatedPersonId = "", idCheckError = null) }
            for (attempt in 1..10) {
                val candidate = BanglaUtils.generateRandomPersonId()
                val res = repository.checkPersonIdExists(candidate)
                if (res.isSuccess) {
                    val exists = res.getOrDefault(true)
                    if (!exists) {
                        _uiState.update {
                            it.copy(
                                isCheckingId = false,
                                generatedPersonId = candidate,
                                idCheckError = null
                            )
                        }
                        return@launch
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isCheckingId = false,
                            idCheckError = "Worker API দিয়ে Person ID যাচাই করা যাচ্ছে না। ইন্টারনেট সংযোগ পরীক্ষা করুন।"
                        )
                    }
                    return@launch
                }
            }
            _uiState.update {
                it.copy(
                    isCheckingId = false,
                    idCheckError = "ইউনিক Person ID তৈরি করা যায়নি। আবার চেষ্টা করুন।"
                )
            }
        }
    }

    fun updateName(v: String) = _uiState.update { it.copy(name = v, formError = null) }
    fun updateFather(v: String) = _uiState.update { it.copy(father = v, formError = null) }
    fun updateVillage(v: String) = _uiState.update { it.copy(village = v, formError = null) }
    fun updateUpazilla(v: String) = _uiState.update { it.copy(upazilla = v, formError = null) }
    fun updateZilla(v: String) = _uiState.update { it.copy(zilla = v, formError = null) }
    fun updateDateOfBirth(iso: String) = _uiState.update { it.copy(dateOfBirth = iso, formError = null) }
    fun updateAlive(alive: Boolean) = _uiState.update {
        it.copy(
            isAlive = alive,
            deathDate = if (alive) "" else it.deathDate,
            formError = null
        )
    }
    fun updateDeathDate(iso: String) = _uiState.update { it.copy(deathDate = iso, formError = null) }
    fun updateStoragePreference(pref: StoragePreference) = _uiState.update { it.copy(storagePreference = pref) }

    fun requestSubmitConfirmation() {
        val s = _uiState.value
        val err = when {
            s.name.trim().isEmpty() -> "পূর্ণ নাম অবশ্যই দিতে হবে।"
            s.father.trim().isEmpty() -> "পিতার নাম অবশ্যই দিতে হবে।"
            s.village.trim().isEmpty() -> "গ্রাম অবশ্যই দিতে হবে।"
            s.upazilla.trim().isEmpty() -> "উপজেলা অবশ্যই দিতে হবে।"
            s.zilla.trim().isEmpty() -> "জেলা অবশ্যই দিতে হবে।"
            s.dateOfBirth.trim().isEmpty() -> "জন্মতারিখ অবশ্যই দিতে হবে।"
            s.isAlive == null -> "ব্যক্তিটি জীবিত নাকি মৃত—তা নির্বাচন করুন।"
            s.isAlive == false && s.deathDate.trim().isEmpty() -> "মৃত ব্যক্তির মৃত্যুর তারিখ দিতে হবে।"
            s.isAlive == false && s.deathDate < s.dateOfBirth -> "মৃত্যুর তারিখ জন্মতারিখের আগে হতে পারে না।"
            s.generatedPersonId.isBlank() -> "Person ID এখনো তৈরি হয়নি। অনুগ্রহ করে আবার যাচাই করুন।"
            else -> null
        }

        if (err != null) {
            _uiState.update { it.copy(formError = err) }
            return
        }
        _uiState.update { it.copy(formError = null, showConfirmDialog = true) }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(showConfirmDialog = false) }
    }

    fun confirmAndSubmit(context: Context) {
        val state = _uiState.value
        val personId = state.generatedPersonId
        val alive = state.isAlive ?: return

        _uiState.update {
            it.copy(
                showConfirmDialog = false,
                step = UploadStep.UPLOADING,
                progressPercent = 8,
                progressMessage = "তথ্য প্রস্তুত করা হচ্ছে..."
            )
        }

        viewModelScope.launch {
            try {
                val chosenStorage = when (state.storagePreference) {
                    StoragePreference.SERVER_A -> "A"
                    StoragePreference.SERVER_B -> "B"
                    StoragePreference.AUTO -> listOf("A", "B").random()
                }

                _uiState.update {
                    it.copy(
                        progressPercent = 18,
                        progressMessage = "Storage $chosenStorage নির্বাচন করা হয়েছে..."
                    )
                }

                val uploadFiles = mutableListOf<StorageUploadFile>()
                val total = state.selectedPhotos.size
                for ((idx, item) in state.selectedPhotos.withIndex()) {
                    _uiState.update {
                        it.copy(
                            progressPercent = 20 + ((idx * 25) / total.coerceAtLeast(1)),
                            progressMessage = "ছবি প্রস্তুত হচ্ছে (${idx + 1}/$total)..."
                        )
                    }
                    val base64 = withContext(Dispatchers.IO) {
                        val bytes = context.contentResolver.openInputStream(item.uri)?.use { it.readBytes() }
                            ?: error("ছবির ফাইল পড়া যায়নি।")
                        Base64.encodeToString(bytes, Base64.NO_WRAP)
                    }
                    uploadFiles.add(
                        StorageUploadFile(
                            name = item.name,
                            mimeType = item.mimeType,
                            data = base64
                        )
                    )
                }

                _uiState.update {
                    it.copy(
                        progressPercent = 50,
                        progressMessage = "Storage $chosenStorage-এ ছবি পাঠানো হচ্ছে..."
                    )
                }

                repository.uploadPhotosToStorage(chosenStorage, personId, uploadFiles).getOrThrow()

                _uiState.update {
                    it.copy(
                        progressPercent = 78,
                        progressMessage = "Worker API দিয়ে তথ্য সংরক্ষণ করা হচ্ছে..."
                    )
                }

                val request = CreatePersonRequest(
                    id = personId,
                    name = state.name.trim(),
                    father = state.father.trim(),
                    village = state.village.trim(),
                    upazilla = state.upazilla.trim(),
                    zilla = state.zilla.trim(),
                    dateOfBirth = state.dateOfBirth,
                    deathDate = if (alive) "" else state.deathDate,
                    status = alive,
                    todayDate = BanglaUtils.getDhakaTodayIso(),
                    storageServer = chosenStorage
                )

                val createdId = repository.createPerson(request).getOrThrow()

                _uiState.update {
                    it.copy(
                        step = UploadStep.SUCCESS,
                        progressPercent = 100,
                        progressMessage = "তথ্য সফলভাবে সংরক্ষণ করা হয়েছে।",
                        finalPersonId = createdId
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        step = UploadStep.FORM,
                        formError = "তথ্য জমা দেওয়ার সময় সমস্যা হয়েছে: ${e.localizedMessage ?: "ইন্টারনেট সংযোগ পরীক্ষা করুন।"}"
                    )
                }
            }
        }
    }

    fun resetForm() {
        _uiState.value = UploadUiState()
    }
}
