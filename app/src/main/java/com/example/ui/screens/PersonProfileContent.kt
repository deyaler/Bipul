package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PersonDto
import com.example.data.model.StorageImageDto
import com.example.ui.components.PersonAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MemorialBorder
import com.example.ui.theme.MemorialRed
import com.example.ui.theme.MemorialRedDark
import com.example.ui.theme.MemorialSoft
import com.example.util.BanglaUtils
import com.example.util.BirthdayStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonProfileContent(
    person: PersonDto,
    familyAccess: Boolean,
    isLoadingMedia: Boolean,
    detailsText: String,
    photos: List<StorageImageDto>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alive = person.isAlive()
    val accentColor = if (alive) EmeraldGreen else MemorialRed
    val accentDark = if (alive) EmeraldDark else MemorialRedDark
    val softSurface = if (alive) EmeraldSoft else MemorialSoft
    val borderTint = if (alive) MaterialTheme.colorScheme.outline else MemorialBorder

    var lightboxIndex by rememberSaveable { mutableIntStateOf(0) }
    var showLightbox by rememberSaveable { mutableStateOf(false) }

    if (showLightbox && photos.isNotEmpty()) {
        PhotoLightboxDialog(
            photos = photos,
            currentIndex = lightboxIndex.coerceIn(0, photos.lastIndex),
            personName = person.name,
            onIndexChange = { lightboxIndex = it },
            onDismiss = { showLightbox = false }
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
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("profile_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("খোঁজার তালিকায় ফিরে যান")
                }
            }

            // HEADER CARD
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderTint),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = if (alive) {
                                            listOf(EmeraldDeep, EmeraldGreen)
                                        } else {
                                            listOf(MemorialRedDark, MemorialRed)
                                        }
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                PersonAvatar(
                                    avatarUrl = person.avatar,
                                    name = person.name,
                                    isAlive = alive,
                                    size = 92.dp,
                                    shape = RoundedCornerShape(46.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = person.name.ifBlank { "নাম নেই" },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                val place = person.formattedAddress()
                                Text(
                                    text = if (place.isNotBlank()) "ঠিকানা: $place" else "স্মৃতির দেয়ালে সংরক্ষিত পরিচিতি",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Person ID: ${person.id.ifBlank { "—" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusPill(
                                        text = if (familyAccess) "🔐 Family Archive" else "🟢 Public Archive",
                                        containerColor = Color.White.copy(alpha = 0.18f),
                                        contentColor = Color.White
                                    )
                                    StatusPill(
                                        text = if (alive) "● জীবিত" else "🕊️ প্রয়াত",
                                        containerColor = Color.White.copy(alpha = 0.18f),
                                        contentColor = Color.White
                                    )
                                }
                            }
                        }

                        if (!alive) {
                            Surface(
                                color = MemorialSoft,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MemorialBorder)
                            ) {
                                Text(
                                    text = "ইন্না লিল্লাহি ওয়া ইন্না ইলাইহি রাজিউন\n“নিশ্চয়ই আমরা আল্লাহর এবং নিশ্চয়ই আমরা তাঁরই দিকে ফিরে যাবো।”",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MemorialRedDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // BIRTHDAY CELEBRATION BOX (only for alive profiles within window)
            if (alive) {
                val bday = BanglaUtils.getBirthdayStatus(person.dateOfBirth)
                if (bday !is BirthdayStatus.None) {
                    item {
                        BirthdayHighlightCard(name = person.name, status = bday)
                    }
                }
            }

            // BIO INFO TABLE
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderTint),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "ব্যক্তিগত তথ্য",
                            style = MaterialTheme.typography.titleMedium,
                            color = accentDark
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        BioRow("পূর্ণ নাম", person.name.ifBlank { "—" })
                        BioRow("পিতার নাম", person.father.ifBlank { "—" })
                        BioRow("জন্মতারিখ", BanglaUtils.formatBanglaDate(person.dateOfBirth))
                        if (!alive) {
                            BioRow("ইন্তেকালের তারিখ", BanglaUtils.formatBanglaDate(person.deathDate))
                        }
                        BioRow("গ্রাম", person.village.ifBlank { "—" })
                        BioRow("উপজেলা", person.upazilla.ifBlank { "—" })
                        BioRow("জেলা", person.zilla.ifBlank { "—" })
                        BioRow("Person ID", person.id.ifBlank { "—" }, showDivider = false)
                    }
                }
            }

            // TIMELINE & AGE / LIFETIME
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = softSurface,
                    border = BorderStroke(1.dp, borderTint),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = if (alive) "বর্তমান বয়স ও সময়কাল" else "জীবনকাল ও স্মৃতি",
                            style = MaterialTheme.typography.titleMedium,
                            color = accentDark
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val ageOrLifetime = if (alive) {
                            BanglaUtils.calculateAgeText(person.dateOfBirth)
                        } else {
                            BanglaUtils.calculateAgeText(person.dateOfBirth, person.deathDate)
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = ageOrLifetime,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (alive) "বর্তমান বয়স" else "জীবনকাল",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "• জন্ম: ${BanglaUtils.formatBanglaDate(person.dateOfBirth)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (!alive) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• ইন্তেকাল: ${BanglaUtils.formatBanglaDate(person.deathDate)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (alive) "• অবস্থা: আলহামদুলিল্লাহ — জীবিত" else "• অবস্থা: ইন্তেকাল করেছেন",
                            style = MaterialTheme.typography.bodySmall,
                            color = accentDark
                        )
                    }
                }
            }

            // INTRO / DETAILS.TXT
            item {
                val introMessage = if (alive) {
                    "${person.name.ifBlank { "এই ব্যক্তি" }} সম্পর্কে সংরক্ষিত পরিচিতি, জীবন ও স্মৃতির তথ্য সামাজিক ঐতিহ্য সংরক্ষণের উদ্দেশ্যে স্মৃতির দেয়ালে রাখা হয়েছে।"
                } else {
                    "${person.name.ifBlank { "এই ব্যক্তি" }} — একজন প্রয়াত মানুষ, যাঁর পরিচয় ও স্মৃতিকে সম্মানের সঙ্গে সংরক্ষণ করা হয়েছে। আল্লাহ তাঁর প্রতি রহম করুন।"
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldLight,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = introMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (detailsText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "বিস্তারিত পরিচিতি",
                                style = MaterialTheme.typography.titleSmall,
                                color = accentDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = detailsText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // RELIGIOUS HADITH CARD FOR DECEASED
            if (!alive) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GoldSoft,
                        border = BorderStroke(1.dp, GoldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "🕊️ মৃত্যু ও পরকালের স্মরণ",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldDark
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "রাসূলুল্লাহ ﷺ বলেছেন:\n“যখন মানুষ মারা যায়, তখন তার আমল বন্ধ হয়ে যায়; তবে তিনটি আমল ছাড়া—সদকায়ে জারিয়া, উপকারী জ্ঞান এবং এমন নেক সন্তান, যে তার জন্য দোয়া করে।”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF5F522F)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "— সহিহ মুসলিম, হাদিস ১৬৩১",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldDark
                            )
                        }
                    }
                }
            }

            // PHOTO GALLERY SECTION
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📷 স্মৃতির ছবি",
                            style = MaterialTheme.typography.titleMedium,
                            color = accentDark
                        )
                        if (photos.isNotEmpty()) {
                            Text(
                                text = "${BanglaUtils.toBanglaNumber(photos.size)}টি ছবি",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isLoadingMedia) {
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
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text("স্মৃতির ছবিগুলো খোঁজা হচ্ছে...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else if (photos.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoLibrary,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "এই ব্যক্তির কোনো স্মৃতির ছবি পাওয়া যায়নি।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        val rows = photos.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEachIndexed { rowIdx, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEachIndexed { colIdx, photo ->
                                        val absoluteIdx = rowIdx * 2 + colIdx
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(4f / 3f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable {
                                                    lightboxIndex = absoluteIdx
                                                    showLightbox = true
                                                }
                                                .testTag("profile_photo_$absoluteIdx")
                                        ) {
                                            AsyncImage(
                                                model = photo.url,
                                                contentDescription = photo.name.ifBlank { "স্মৃতির ছবি" },
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = "স্মৃতির দেয়াল",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.88f),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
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
private fun BioRow(
    label: String,
    value: String,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.4f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.6f)
            )
        }
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun BirthdayHighlightCard(
    name: String,
    status: BirthdayStatus
) {
    val displayName = name.ifBlank { "এই মানুষটির" }
    val (title, message, badge) = when (status) {
        BirthdayStatus.Today -> Triple(
            "🎉 শুভ জন্মদিন, $displayName!",
            "আজ $displayName এর জন্মদিন। স্মৃতির দেয়ালের পক্ষ থেকে রইল অনেক অনেক শুভেচ্ছা ও সুন্দর জীবনের দোয়া।",
            "🎈 আজই জন্মদিন • Happy Birthday"
        )
        is BirthdayStatus.Near -> Triple(
            "🎂 জন্মদিন আসছে",
            "$displayName এর জন্মদিন আর ${BanglaUtils.toBanglaNumber(status.days)} দিন পর।",
            "✨ আগাম শুভেচ্ছা ও ভালোবাসা"
        )
        is BirthdayStatus.Past -> Triple(
            "শুভ জন্মদিনের শুভেচ্ছা",
            "$displayName এর জন্মদিন ${BanglaUtils.toBanglaNumber(status.days)} দিন আগে ছিল। দেরিতে হলেও রইল আন্তরিক শুভেচ্ছা ও ভালোবাসা।",
            "🌿 জন্মদিনের শুভেচ্ছা"
        )
        is BirthdayStatus.Countdown -> Triple(
            "জন্মদিনের অপেক্ষা",
            "$displayName এর জন্মদিন আর ${BanglaUtils.toBanglaNumber(status.days)} দিন পর।",
            "🎂 জন্মদিন আসছে"
        )
        BirthdayStatus.None -> return
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (status is BirthdayStatus.Past) EmeraldSoft else GoldSoft,
        border = BorderStroke(1.dp, if (status is BirthdayStatus.Past) MaterialTheme.colorScheme.outline else GoldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Cake,
                contentDescription = null,
                tint = if (status is BirthdayStatus.Past) EmeraldDark else GoldDark,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = if (status is BirthdayStatus.Past) EmeraldDark else GoldDark,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            StatusPill(
                text = badge,
                containerColor = Color.White,
                contentColor = if (status is BirthdayStatus.Past) EmeraldDark else GoldDark
            )
        }
    }
}

@Composable
private fun PhotoLightboxDialog(
    photos: List<StorageImageDto>,
    currentIndex: Int,
    personName: String,
    onIndexChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val photo = photos[currentIndex]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .padding(16.dp)
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .background(Color.White.copy(alpha = 0.14f), CircleShape)
                    .testTag("lightbox_close_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = Color.White
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = photo.url,
                        contentDescription = photo.name.ifBlank { "স্মৃতির ছবি" },
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "স্মৃতির দেয়াল",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = personName.ifBlank { "স্মৃতির ছবি" },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = "ছবি ${BanglaUtils.toBanglaNumber(currentIndex + 1)} / ${BanglaUtils.toBanglaNumber(photos.size)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f)
                )

                if (photos.size > 1) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        IconButton(
                            onClick = {
                                val prev = if (currentIndex == 0) photos.lastIndex else currentIndex - 1
                                onIndexChange(prev)
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .background(Color.White.copy(alpha = 0.16f), CircleShape)
                                .testTag("lightbox_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.cd_previous_photo),
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                val next = if (currentIndex == photos.lastIndex) 0 else currentIndex + 1
                                onIndexChange(next)
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .background(Color.White.copy(alpha = 0.16f), CircleShape)
                                .testTag("lightbox_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.cd_next_photo),
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
