package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.PersonDto
import com.example.data.model.StatisticsDto
import com.example.ui.components.BrandFooterCard
import com.example.ui.components.PersonAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.ArchiveBlue
import com.example.ui.theme.ArchiveBlueSoft
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MemorialBorder
import com.example.ui.theme.MemorialRed
import com.example.ui.theme.MemorialRedDark
import com.example.ui.theme.MemorialSoft
import com.example.util.BanglaUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSearchQuery: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onNavigateToFind: () -> Unit,
    onNavigateToUpload: () -> Unit,
    onNavigateToTree: () -> Unit,
    onNavigateToDetails: () -> Unit,
    onNavigateToContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchText by rememberSaveable { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. HERO SECTION
            item {
                HeroArchiveCard(
                    searchText = searchText,
                    onSearchChange = { searchText = it },
                    onSearchSubmit = { onSearchQuery(searchText) },
                    onFindClick = onNavigateToFind,
                    onUploadClick = onNavigateToUpload,
                    onContactClick = onNavigateToContact
                )
            }

            // 2. LIVE ARCHIVE STATISTICS
            item {
                LiveStatisticsSection(
                    uiState = uiState,
                    onRetry = { viewModel.refresh() }
                )
            }

            // 3. FEATURED MEMORY ("আজকের স্মৃতি")
            item {
                val successState = uiState as? HomeUiState.Success
                FeaturedMemorySection(
                    featured = successState?.data?.featured,
                    isLoading = uiState is HomeUiState.Loading,
                    onOpenProfile = onOpenProfile,
                    onBrowsePeople = onNavigateToFind
                )
            }

            // 4. TODAY'S BIRTHDAYS ("আজ কারও জন্মদিন?")
            item {
                val successState = uiState as? HomeUiState.Success
                TodayBirthdaysSection(
                    birthdays = successState?.data?.birthdays.orEmpty(),
                    isLoading = uiState is HomeUiState.Loading,
                    onOpenProfile = onOpenProfile
                )
            }

            // 5. PURPOSE ("কেন এই উদ্যোগ?")
            item {
                PurposeSection(onNavigateToDetails = onNavigateToDetails)
            }

            // 6. QUOTE BANNER ("স্মৃতি শুধু একটি ছবি নয়")
            item {
                MemorialPhilosophyBanner(
                    onNavigateToTree = onNavigateToTree,
                    onNavigateToUpload = onNavigateToUpload
                )
            }

            // 7. HOW IT WORKS (3 STEPS)
            item {
                HowItWorksSection()
            }

            // 8. PRIVACY LEVELS
            item {
                PrivacyLevelsSection()
            }

            // 9. FOOTER
            item {
                BrandFooterCard()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroArchiveCard(
    searchText: String,
    onSearchChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onFindClick: () -> Unit,
    onUploadClick: () -> Unit,
    onContactClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_memory_wall_banner_1795767641215),
                    contentDescription = stringResource(R.string.cd_hero_illustration),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    EmeraldDeep.copy(alpha = 0.25f),
                                    EmeraldDeep.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    StatusPill(
                        text = "✦ আমাদের মানুষ • আমাদের স্মৃতি",
                        containerColor = Color.White.copy(alpha = 0.18f),
                        contentColor = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "মানুষের ছবি, পরিচয় ও স্মৃতি সংরক্ষণের দেয়াল",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "সময় এগিয়ে যায়, মানুষ হারিয়ে যায়—কিন্তু ভালোবাসা, পরিচয় ও স্মৃতি থেকে যায়। আমাদের গ্রামের প্রিয় মানুষদের ছবি ও পরিচয় ভবিষ্যৎ প্রজন্মের জন্য সংরক্ষণ করার একটি আন্তরিক প্রচেষ্টা।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = "নাম, পিতার নাম বা গ্রাম লিখুন...",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_search_input")
                    )

                    Button(
                        onClick = onSearchSubmit,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("home_search_button")
                    ) {
                        Text("খুঁজুন", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onFindClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_cta_find")
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("মানুষ খুঁজুন")
                    }

                    OutlinedButton(
                        onClick = onUploadClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmeraldGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGreen),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_cta_upload")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("তথ্য যোগ করুন")
                    }

                    TextButton(
                        onClick = onContactClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_cta_contact")
                    ) {
                        Text("যোগাযোগ")
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveStatisticsSection(
    uiState: HomeUiState,
    onRetry: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader(
                label = "ARCHIVE OVERVIEW",
                title = "স্মৃতির দেয়ালের বর্তমান পরিসংখ্যান",
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onRetry,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_refresh_stats_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "রিফ্রেশ করুন",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        when (uiState) {
            is HomeUiState.Loading -> {
                Surface(
                    shape = RoundedCornerShape(20.dp),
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
                        Text(
                            text = "আর্কাইভের লাইভ পরিসংখ্যান আনা হচ্ছে...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is HomeUiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MemorialSoft,
                    border = BorderStroke(1.dp, MemorialBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MemorialRedDark,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onRetry) {
                            Text("আবার চেষ্টা", color = MemorialRed)
                        }
                    }
                }
            }

            is HomeUiState.Success -> {
                val stats: StatisticsDto = uiState.data.statistics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        count = BanglaUtils.toBanglaNumber(stats.total),
                        label = "মোট মানুষ",
                        containerColor = EmeraldSoft,
                        accentColor = EmeraldGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        count = BanglaUtils.toBanglaNumber(stats.alive),
                        label = "জীবিত",
                        containerColor = GoldSoft,
                        accentColor = GoldDark,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        count = BanglaUtils.toBanglaNumber(stats.deceased),
                        label = "প্রয়াত",
                        containerColor = MemorialSoft,
                        accentColor = MemorialRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    count: String,
    label: String,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FeaturedMemorySection(
    featured: PersonDto?,
    isLoading: Boolean,
    onOpenProfile: (String) -> Unit,
    onBrowsePeople: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            label = "TODAY'S MEMORY",
            title = "আজকের স্মৃতি",
            subtitle = "আমাদের কমিউনিটির একজন প্রয়াত মানুষকে প্রতিদিন শ্রদ্ধা ও দোয়ার সাথে স্মরণ করা হয়।"
        )

        if (isLoading) return

        if (featured == null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "আজকের স্মৃতিতে দেখানোর জন্য কোনো Public প্রয়াত প্রোফাইল পাওয়া যায়নি।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(onClick = onBrowsePeople) {
                        Text("সকল প্রোফাইল দেখুন")
                    }
                }
            }
            return
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MemorialSoft),
            border = BorderStroke(1.dp, MemorialBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenProfile(featured.id) }
                .testTag("home_featured_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PersonAvatar(
                        avatarUrl = featured.avatar,
                        name = featured.name,
                        isAlive = false,
                        size = 68.dp,
                        shape = RoundedCornerShape(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = "🕊️ প্রয়াত স্মরণ",
                            containerColor = Color.White,
                            contentColor = MemorialRedDark,
                            borderColor = MemorialBorder
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = featured.name.ifBlank { "নাম নেই" },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (featured.father.isNotBlank()) {
                            Text(
                                text = "পিতা: ${featured.father}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val addr = featured.formattedAddress()
                        if (addr.isNotBlank()) {
                            Text(
                                text = addr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.78f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        val dob = BanglaUtils.formatBanglaDate(featured.dateOfBirth)
                        val dod = BanglaUtils.formatBanglaDate(featured.deathDate)
                        Text(
                            text = "জন্ম: $dob  •  ইন্তেকাল: $dod",
                            style = MaterialTheme.typography.labelMedium,
                            color = MemorialRedDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ইন্না লিল্লাহি ওয়া ইন্না ইলাইহি রাজিউন — আল্লাহ তাঁকে জান্নাতুল ফেরদাউস দান করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onOpenProfile(featured.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = MemorialRed),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("home_featured_open_button")
                ) {
                    Text("সম্পূর্ণ স্মৃতি ও ছবি দেখুন")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun TodayBirthdaysSection(
    birthdays: List<PersonDto>,
    isLoading: Boolean,
    onOpenProfile: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            label = "BIRTHDAYS TODAY",
            title = "আজ কারও জন্মদিন?",
            subtitle = "আজকে যাঁদের জন্মদিন, তাঁদের জন্য স্মৃতির দেয়ালের পক্ষ থেকে আন্তরিক শুভেচ্ছা।"
        )

        if (isLoading) return

        if (birthdays.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GoldSoft,
                border = BorderStroke(1.dp, GoldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Cake, contentDescription = null, tint = GoldAccent)
                        }
                    }
                    Text(
                        text = "আজ আর্কাইভে থাকা Public প্রোফাইলগুলোর মধ্যে কারও জন্মদিন পাওয়া যায়নি।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldDark
                    )
                }
            }
        } else {
            birthdays.take(6).forEach { person ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldSoft),
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenProfile(person.id) }
                        .testTag("home_birthday_card_${person.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PersonAvatar(
                            avatarUrl = person.avatar,
                            name = person.name,
                            isAlive = true,
                            size = 54.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🎂 শুভ জন্মদিন, ${person.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldDark
                            )
                            if (person.father.isNotBlank()) {
                                Text(
                                    text = "পিতা: ${person.father}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val addr = person.formattedAddress()
                            if (addr.isNotBlank()) {
                                Text(
                                    text = addr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "প্রোফাইল খুলুন",
                            tint = GoldDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PurposeSection(onNavigateToDetails: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            label = "PURPOSE",
            title = "কেন এই উদ্যোগ?",
            subtitle = "মোবাইল হারিয়ে যায়, পুরোনো অ্যালবাম নষ্ট হয়—স্মৃতির দেয়াল মানুষের পরিচয় ও ছবি স্থায়ীভাবে সংরক্ষণের চেষ্টা করে।"
        )

        val items = listOf(
            Triple(Icons.Filled.PhotoLibrary, "পুরোনো ছবি সংরক্ষণ", "একটা ছবি হারিয়ে গেলে আর ফিরে পাওয়া যায় না। ডিজিটাল আর্কাইভে ছবিগুলো নিরাপদ থাকে।"),
            Triple(Icons.Filled.Groups, "প্রজন্মের সেতুবন্ধন", "সন্তান ও নাতি-নাতনিরা তাদের পূর্বপুরুষ ও পরিবারের মানুষদের পরিচয় জানতে পারবে।"),
            Triple(Icons.Filled.Favorite, "শ্রদ্ধা ও দোয়া", "প্রয়াত প্রিয় মানুষদের নাম, ছবি এবং সংক্ষিপ্ত জীবনী সম্মানের সঙ্গে সংরক্ষিত থাকে।")
        )

        items.forEach { (icon, title, desc) ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        color = EmeraldSoft,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = EmeraldGreen)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onNavigateToDetails,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("home_details_button")
        ) {
            Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("প্রকল্প সম্পর্কে বিস্তারিত পড়ুন")
        }
    }
}

@Composable
private fun MemorialPhilosophyBanner(
    onNavigateToTree: () -> Unit,
    onNavigateToUpload: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = EmeraldDeep,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Icon(Icons.Filled.Spa, contentDescription = null, tint = GoldSoft, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "“একজন মানুষ চলে যায়, কিন্তু তার স্মৃতি থেকে যায়। সেই স্মৃতিগুলোই আমাদের দেয়াল।”",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "আপনার পরিবার ও এলাকার মানুষদের সম্পর্ক Family Tree আকারে দেখুন অথবা নতুন স্মৃতি যুক্ত করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onNavigateToTree,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_tree_button")
                ) {
                    Icon(Icons.Filled.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Family Tree", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onNavigateToUpload,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Text("তথ্য যোগ করুন", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun HowItWorksSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            label = "HOW IT WORKS",
            title = "কীভাবে কাজ করে?"
        )
        val steps = listOf(
            Triple("১", "ছবি ও পরিচয় নির্বাচন", "মানুষের ছবি, নাম, পিতার নাম, গ্রাম, জন্ম ও মৃত্যুর তথ্য ফর্মে দিন।"),
            Triple("২", "যাচাই ও নিরাপদ সংরক্ষণ", "নতুন জমা দেওয়া তথ্য যাচাইয়ের পর নিরাপদ ক্লাউড ও স্টোরেজে সংরক্ষিত হয়।"),
            Triple("৩", "সহজে খোঁজা ও দেখা", "নাম বা আইডি দিয়ে প্রোফাইল, স্মৃতির গ্যালারি ও Family Tree দেখতে পারবেন।")
        )
        steps.forEach { (num, title, desc) ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmeraldGreen,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = num,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyLevelsSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            label = "PRIVACY & SAFETY",
            title = "তথ্যের গোপনীয়তা ও নিয়ন্ত্রণ",
            subtitle = "সব মানুষের তথ্য সবার জন্য উন্মুক্ত করা হয় না। সম্মতি ও নিরাপত্তা সবার আগে।"
        )

        val levels = listOf(
            Triple("🟢 Public Archive", EmeraldSoft, "পরিবার বা কমিউনিটির সম্মতিতে সবার জন্য অনুসন্ধানযোগ্য প্রোফাইল।"),
            Triple("🔐 Family Access", GoldSoft, "শুধু অনুমোদিত Access Key ব্যবহার করে পরিবারের সদস্যরা দেখতে পারেন।"),
            Triple("🔒 Private Archive", ArchiveBlueSoft, "নতুন বা সংবেদনশীল প্রোফাইল ব্যক্তিগত ও যাচাইয়ের অধীনে রাখা হয়।")
        )

        levels.forEach { (title, bg, desc) ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = bg,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (title.contains("Public")) Icons.Filled.Shield else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (title.contains("Private")) ArchiveBlue else EmeraldDark
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = title, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
