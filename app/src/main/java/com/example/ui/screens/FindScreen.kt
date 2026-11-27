package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.PersonDto
import com.example.ui.components.PersonAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MemorialBorder
import com.example.ui.theme.MemorialRedDark
import com.example.ui.theme.MemorialSoft
import com.example.util.BanglaUtils

@Composable
fun FindScreen(
    viewModel: FindViewModel,
    initialQuery: String?,
    initialPersonId: String?,
    onConsumeNavArgs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialQuery, initialPersonId) {
        if (!initialPersonId.isNullOrBlank()) {
            viewModel.openProfile(initialPersonId)
            onConsumeNavArgs()
        } else if (!initialQuery.isNullOrBlank()) {
            viewModel.search(initialQuery)
            onConsumeNavArgs()
        }
    }

    if (uiState.selectedPerson != null) {
        BackHandler {
            viewModel.clearSelectedProfile()
        }
        PersonProfileContent(
            person = uiState.selectedPerson!!,
            familyAccess = uiState.isFamilyAccessGranted,
            isLoadingMedia = uiState.isLoadingMedia,
            detailsText = uiState.personDetails,
            photos = uiState.photos,
            onBack = { viewModel.clearSelectedProfile() },
            modifier = modifier
        )
        return
    }

    if (uiState.pendingPrivatePersonId != null) {
        PrivateAccessKeyDialog(
            isUnlocking = uiState.isUnlockingPrivate,
            errorText = uiState.accessKeyError,
            onSubmit = { key -> viewModel.submitAccessKey(key) },
            onDismiss = { viewModel.dismissPrivateAccessDialog() }
        )
    }

    if (uiState.profileError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissProfileError() },
            title = { Text("প্রোফাইল তথ্য") },
            text = { Text(uiState.profileError ?: "") },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissProfileError() }) {
                    Text("ঠিক আছে")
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SearchHeroCard(
                    query = uiState.query,
                    serverOnline = uiState.serverOnline,
                    serverStatusText = uiState.serverStatusText,
                    onQueryChange = { viewModel.updateQuery(it) },
                    onSearch = { viewModel.search() },
                    onClear = { viewModel.updateQuery("") }
                )
            }

            if (uiState.isLoadingProfile) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text("প্রোফাইল খোলা হচ্ছে...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (uiState.isSearching) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text("খোঁজা হচ্ছে...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else if (uiState.searchError != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MemorialSoft,
                        border = BorderStroke(1.dp, MemorialBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.searchError ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MemorialRedDark,
                            modifier = Modifier.padding(18.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (uiState.hasSearched && uiState.results.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "কোনো Public প্রোফাইল পাওয়া যায়নি",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "অন্য নাম, পিতার নাম বা গ্রামের নাম লিখে আবার চেষ্টা করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else if (uiState.results.isNotEmpty()) {
                item {
                    Text(
                        text = "${BanglaUtils.toBanglaNumber(uiState.results.size)} জনের তথ্য পাওয়া গেছে",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                items(uiState.results, key = { it.id }) { person ->
                    PersonSearchResultCard(
                        person = person,
                        onClick = { viewModel.openProfile(person.id) }
                    )
                }
            } else {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSoft,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "মানুষের পরিচয় ও স্মৃতি খুঁজুন",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "সবার জন্য উন্মুক্ত (Public) প্রোফাইলগুলো নাম, পিতার নাম, গ্রাম, উপজেলা, জেলা বা Person ID দিয়ে খুঁজে পাওয়া যাবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHeroCard(
    query: String,
    serverOnline: Boolean?,
    serverStatusText: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldGreen)))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "মানুষ খুঁজুন",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        StatusPill(
                            text = when (serverOnline) {
                                true -> "● অনলাইন"
                                false -> "● অফলাইন"
                                null -> "যাচাই হচ্ছে..."
                            },
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = serverStatusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = onClear,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("find_search_input")
                    )

                    Button(
                        onClick = onSearch,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("find_search_button")
                    ) {
                        Text(stringResource(R.string.search_button))
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonSearchResultCard(
    person: PersonDto,
    onClick: () -> Unit
) {
    val alive = person.isAlive()
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("find_result_card_${person.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PersonAvatar(
                avatarUrl = person.avatar,
                name = person.name,
                isAlive = alive,
                size = 56.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = person.name.ifBlank { "নাম নেই" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "পিতা: ${person.father.ifBlank { "পিতার নাম নেই" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val place = person.formattedAddress()
                if (place.isNotBlank()) {
                    Text(
                        text = place,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        text = "🟢 Public",
                        containerColor = EmeraldSoft,
                        contentColor = EmeraldDark
                    )
                    StatusPill(
                        text = if (alive) "● জীবিত" else "🕊️ প্রয়াত",
                        containerColor = if (alive) GoldSoft else MemorialSoft,
                        contentColor = if (alive) GoldDark else MemorialRedDark
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "প্রোফাইল দেখুন",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PrivateAccessKeyDialog(
    isUnlocking: Boolean,
    errorText: String?,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var keyInput by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Filled.Key, contentDescription = null, tint = EmeraldGreen)
        },
        title = {
            Text("অনুমোদিত Access Key প্রয়োজন")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "এই প্রোফাইলটি সবার জন্য উন্মুক্ত নয়। অনুমোদিত Access Key লিখুন:",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Access Key") },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("private_access_key_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(keyInput) },
                enabled = !isUnlocking,
                modifier = Modifier.testTag("private_access_submit_button")
            ) {
                if (isUnlocking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("প্রোফাইল খুলুন")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
