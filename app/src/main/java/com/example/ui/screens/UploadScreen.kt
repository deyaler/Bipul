package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MemorialBorder
import com.example.ui.theme.MemorialRedDark
import com.example.ui.theme.MemorialSoft
import com.example.util.BanglaUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    viewModel: UploadViewModel,
    onOpenProfileById: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var showDobPicker by remember { mutableStateOf(false) }
    var showDeathPicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        viewModel.onPhotosPicked(context, uris)
    }

    if (uiState.step == UploadStep.FORM) {
        BackHandler {
            viewModel.backToPhotos()
        }
    }

    if (showDobPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDobPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        viewModel.updateDateOfBirth(formatUtcMillisToIso(millis))
                    }
                    showDobPicker = false
                }) { Text("নির্বাচন") }
            },
            dismissButton = {
                TextButton(onClick = { showDobPicker = false }) { Text("বাতিল") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showDeathPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDeathPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        viewModel.updateDeathDate(formatUtcMillisToIso(millis))
                    }
                    showDeathPicker = false
                }) { Text("নির্বাচন") }
            },
            dismissButton = {
                TextButton(onClick = { showDeathPicker = false }) { Text("বাতিল") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (uiState.showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissConfirmDialog() },
            title = { Text("তথ্য নিশ্চিত করুন") },
            text = {
                Text("আপনি কি নিশ্চিত যে দেওয়া সব তথ্য সঠিক এবং ছবিগুলো সঠিক ব্যক্তির?")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmAndSubmit(context) },
                    modifier = Modifier.testTag("upload_confirm_submit_button")
                ) {
                    Text("হ্যাঁ, জমা দিন")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissConfirmDialog() }) {
                    Text("বাতিল")
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                UploadHeaderCard(currentStep = uiState.step)
            }

            when (uiState.step) {
                UploadStep.PHOTOS -> {
                    item {
                        PhotoSelectionCard(
                            selectedPhotos = uiState.selectedPhotos,
                            errorText = uiState.photoSelectionError,
                            onPickPhotos = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRemoveAt = { viewModel.removePhotoAt(it) },
                            onContinue = { viewModel.proceedToForm() }
                        )
                    }
                }

                UploadStep.FORM -> {
                    item {
                        PersonFormCard(
                            uiState = uiState,
                            onRefreshId = { viewModel.generateUniqueId() },
                            onNameChange = viewModel::updateName,
                            onFatherChange = viewModel::updateFather,
                            onVillageChange = viewModel::updateVillage,
                            onUpazillaChange = viewModel::updateUpazilla,
                            onZillaChange = viewModel::updateZilla,
                            onOpenDobPicker = { showDobPicker = true },
                            onAliveChange = viewModel::updateAlive,
                            onOpenDeathPicker = { showDeathPicker = true },
                            onStorageChange = viewModel::updateStoragePreference,
                            onBack = viewModel::backToPhotos,
                            onSubmit = viewModel::requestSubmitConfirmation
                        )
                    }
                }

                UploadStep.UPLOADING -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = EmeraldGreen)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = uiState.progressMessage,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = { uiState.progressPercent / 100f },
                                    color = EmeraldGreen,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "দয়া করে অ্যাপটি বন্ধ করবেন না।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                UploadStep.SUCCESS -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = EmeraldSoft,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(52.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "তথ্য সফলভাবে সংরক্ষণ করা হয়েছে!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = EmeraldDark,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "নতুন জমা দেওয়া প্রোফাইলটি বর্তমানে Private ও Review-এর অধীনে রাখা হয়েছে। আপনার Person ID-টি সংরক্ষণ করে রাখুন:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, EmeraldGreen)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = uiState.finalPersonId,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = EmeraldGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(uiState.finalPersonId))
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "ID কপি করুন")
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.resetForm() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("upload_add_another_button")
                                    ) {
                                        Text("আরও যোগ করুন")
                                    }
                                    Button(
                                        onClick = { onOpenProfileById(uiState.finalPersonId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("upload_view_profile_button")
                                    ) {
                                        Text("প্রোফাইল দেখুন")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UploadHeaderCard(currentStep: UploadStep) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldGreen)))
                .padding(18.dp)
        ) {
            Column {
                Text(
                    text = "স্মৃতি যোগ করুন",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                val subtitle = when (currentStep) {
                    UploadStep.PHOTOS -> "ধাপ ১/২: ছবি নির্বাচন করুন (প্রতিটি সর্বোচ্চ ৬ MB)"
                    UploadStep.FORM -> "ধাপ ২/২: ব্যক্তির পরিচয় ও তথ্য পূরণ করুন"
                    UploadStep.UPLOADING -> "তথ্য ও ছবি নিরাপদে সংরক্ষণ করা হচ্ছে"
                    UploadStep.SUCCESS -> "জমা সম্পন্ন হয়েছে"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
private fun PhotoSelectionCard(
    selectedPhotos: List<SelectedPhotoItem>,
    errorText: String?,
    onPickPhotos: () -> Unit,
    onRemoveAt: (Int) -> Unit,
    onContinue: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedButton(
                onClick = onPickPhotos,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, EmeraldGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("upload_pick_photos_button")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = EmeraldGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedPhotos.isEmpty()) "গ্যালারি থেকে ছবি নির্বাচন করুন" else "আরও / নতুন ছবি নির্বাচন করুন",
                    style = MaterialTheme.typography.titleSmall,
                    color = EmeraldGreen
                )
            }

            if (errorText != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MemorialSoft,
                    border = BorderStroke(1.dp, MemorialBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MemorialRedDark,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (selectedPhotos.isNotEmpty()) {
                Text(
                    text = "${BanglaUtils.toBanglaNumber(selectedPhotos.size)}টি ছবি নির্বাচিত হয়েছে",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldDark
                )

                val rows = selectedPhotos.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEachIndexed { rIdx, row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEachIndexed { cIdx, photo ->
                                val idx = rIdx * 3 + cIdx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    AsyncImage(
                                        model = photo.uri,
                                        contentDescription = photo.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    IconButton(
                                        onClick = { onRemoveAt(idx) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(28.dp)
                                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "ছবি বাদ দিন",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            repeat(3 - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onContinue,
                enabled = selectedPhotos.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("upload_continue_to_form_button")
            ) {
                Text(if (selectedPhotos.isEmpty()) "ছবি নির্বাচন করুন" else "তথ্য পূরণ করুন")
            }
        }
    }
}

@Composable
private fun PersonFormCard(
    uiState: UploadUiState,
    onRefreshId: () -> Unit,
    onNameChange: (String) -> Unit,
    onFatherChange: (String) -> Unit,
    onVillageChange: (String) -> Unit,
    onUpazillaChange: (String) -> Unit,
    onZillaChange: (String) -> Unit,
    onOpenDobPicker: () -> Unit,
    onAliveChange: (Boolean) -> Unit,
    onOpenDeathPicker: () -> Unit,
    onStorageChange: (StoragePreference) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Generated Person ID Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldSoft,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "স্বয়ংক্রিয় Person ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = when {
                                uiState.isCheckingId -> "তৈরি হচ্ছে..."
                                uiState.idCheckError != null -> "যাচাই ব্যর্থ"
                                uiState.generatedPersonId.isNotBlank() -> uiState.generatedPersonId
                                else -> "—"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldDark
                        )
                    }
                    IconButton(
                        onClick = onRefreshId,
                        enabled = !uiState.isCheckingId,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("upload_refresh_id_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "নতুন ID তৈরি করুন", tint = EmeraldGreen)
                    }
                }
            }

            if (uiState.idCheckError != null) {
                Text(
                    text = uiState.idCheckError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MemorialRedDark
                )
            }

            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = { Text("পূর্ণ নাম *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_name_input")
            )
            OutlinedTextField(
                value = uiState.father,
                onValueChange = onFatherChange,
                label = { Text("পিতার নাম *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_father_input")
            )
            OutlinedTextField(
                value = uiState.village,
                onValueChange = onVillageChange,
                label = { Text("গ্রাম *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_village_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = uiState.upazilla,
                    onValueChange = onUpazillaChange,
                    label = { Text("উপজেলা *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("upload_upazilla_input")
                )
                OutlinedTextField(
                    value = uiState.zilla,
                    onValueChange = onZillaChange,
                    label = { Text("জেলা *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("upload_zilla_input")
                )
            }

            // DOB Date Picker trigger
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenDobPicker)
                    .testTag("upload_dob_button")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "জন্মতারিখ *",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (uiState.dateOfBirth.isBlank()) "তারিখ নির্বাচন করুন" else BanglaUtils.formatBanglaDate(uiState.dateOfBirth),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = EmeraldGreen)
                }
            }

            // Alive / Deceased Radio
            Text(
                text = "বর্তমান অবস্থা *",
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (uiState.isAlive == true) EmeraldSoft else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (uiState.isAlive == true) EmeraldGreen else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onAliveChange(true) }
                        .testTag("upload_status_alive")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        RadioButton(selected = uiState.isAlive == true, onClick = { onAliveChange(true) })
                        Text("জীবিত", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (uiState.isAlive == false) MemorialSoft else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (uiState.isAlive == false) MemorialRedDark else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onAliveChange(false) }
                        .testTag("upload_status_deceased")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        RadioButton(selected = uiState.isAlive == false, onClick = { onAliveChange(false) })
                        Text("মৃত", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (uiState.isAlive == false) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MemorialSoft,
                    border = BorderStroke(1.dp, MemorialBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenDeathPicker)
                        .testTag("upload_death_date_button")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "মৃত্যুর তারিখ *",
                                style = MaterialTheme.typography.labelSmall,
                                color = MemorialRedDark
                            )
                            Text(
                                text = if (uiState.deathDate.isBlank()) "মৃত্যুর তারিখ নির্বাচন করুন" else BanglaUtils.formatBanglaDate(uiState.deathDate),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MemorialRedDark)
                    }
                }
            }

            // Storage Preference
            Text(
                text = "ছবির Storage Server",
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StoragePreference.entries.forEach { pref ->
                    FilterChip(
                        selected = uiState.storagePreference == pref,
                        onClick = { onStorageChange(pref) },
                        label = {
                            Text(
                                text = when (pref) {
                                    StoragePreference.AUTO -> "Auto"
                                    StoragePreference.SERVER_A -> "Server A"
                                    StoragePreference.SERVER_B -> "Server B"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSoft,
                            selectedLabelColor = EmeraldDark
                        )
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GoldSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "নোট: নতুন জমা দেওয়া প্রোফাইল প্রাথমিক অবস্থায় Private থাকে এবং যাচাই শেষে প্রকাশিত হয়।",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }

            if (uiState.formError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MemorialSoft,
                    border = BorderStroke(1.dp, MemorialBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.formError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MemorialRedDark,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.42f)
                        .minimumInteractiveComponentSize()
                        .testTag("upload_back_to_photos_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ছবি")
                }
                Button(
                    onClick = onSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.58f)
                        .minimumInteractiveComponentSize()
                        .testTag("upload_submit_button")
                ) {
                    Text("তথ্য জমা দিন")
                }
            }
        }
    }
}

private fun formatUtcMillisToIso(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(millis))
}
