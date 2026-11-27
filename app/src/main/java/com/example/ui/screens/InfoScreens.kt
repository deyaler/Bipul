package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BrandFooterCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.openDialer
import com.example.ui.components.openEmail
import com.example.ui.components.openWebUrl
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    onNavigateToTree: () -> Unit,
    onNavigateToFind: () -> Unit,
    onNavigateToContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldGreen)))
                                .padding(22.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_founder_bipul),
                                    contentDescription = stringResource(R.string.cd_founder_photo),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(CircleShape)
                                        .border(3.dp, GoldSoft, CircleShape)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                StatusPill(
                                    text = "FOUNDER & CREATOR",
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = GoldSoft
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.founder_name),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "মানুষের ছবি, পরিচয় ও পারিবারিক স্মৃতি সংরক্ষণের কারিগর",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "লেখালেখি, প্রযুক্তি এবং মানুষের হারিয়ে যাওয়া স্মৃতিকে ভবিষ্যতের জন্য ধরে রাখার আগ্রহ থেকেই ‘স্মৃতির দেয়াল’ উদ্যোগটির জন্ম। আজ যে ছবি বা পরিচয় সাধারণ মনে হয়, কয়েক দশক পর সেটাই হয়ে ওঠে একটি পরিবারের সবচেয়ে মূল্যবান ইতিহাস।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.founder_location), style = MaterialTheme.typography.bodySmall)
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onNavigateToTree,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Family Tree দেখুন")
                                }
                                OutlinedButton(
                                    onClick = { context.openWebUrl("https://en.everybodywiki.com/Bipul_Sheikh") },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("EverybodyWiki")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    label = "VISION",
                    title = "উদ্যোগের মূল লক্ষ্য",
                    subtitle = "প্রযুক্তিকে ব্যবহার করে গ্রামের ও পরিবারের সাধারণ মানুষদের ছবি, পরিচয় এবং পূর্বপুরুষদের ইতিহাস একটি নিরাপদ ডিজিটাল আর্কাইভে সাজিয়ে রাখা।"
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onNavigateToFind,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("মানুষ খুঁজুন")
                    }
                    OutlinedButton(
                        onClick = onNavigateToContact,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Text("যোগাযোগ")
                    }
                }
            }

            item { BrandFooterCard() }
        }
    }
}

@Composable
fun DetailsScreen(
    onNavigateToFind: () -> Unit,
    onNavigateToTree: () -> Unit,
    onNavigateToUpload: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = EmeraldDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        StatusPill(
                            text = "PROJECT DETAILS",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = GoldSoft
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "স্মৃতির দেয়াল কী ও কীভাবে কাজ করে?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "মানুষের ছবি, পরিচয়, পরিবার এবং জীবনের গুরুত্বপূর্ণ স্মৃতিগুলোকে ভবিষ্যৎ প্রজন্মের জন্য সংরক্ষণ করার একটি কমিউনিটি ডিজিটাল আর্কাইভ।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    label = "BENEFITS",
                    title = "মানুষের কী লাভ হবে?",
                    subtitle = "এই উদ্যোগের সবচেয়ে বড় মূল্য হলো—নিজের পরিবার ও এলাকার স্মৃতিগুলোকে ভবিষ্যতের জন্য হারিয়ে যেতে না দেওয়া।"
                )
            }

            val benefits = listOf(
                "০১ • পুরোনো ছবি খুঁজে পাওয়া" to "নির্দিষ্ট নাম বা পরিচয়ের মাধ্যমে সংরক্ষিত মানুষ ও তাদের ছবি খুঁজে পাওয়ার সুযোগ থাকবে।",
                "০২ • পরিবারের ইতিহাস জানা" to "পারিবারিক সম্পর্ক ও Family Tree-এর মাধ্যমে নিজের পরিবারের পরিচয় ও সম্পর্কগুলো বোঝা সহজ হবে।",
                "০৩ • ভবিষ্যৎ প্রজন্মের জন্য সংরক্ষণ" to "সন্তান, নাতি-নাতনি বা পরবর্তী প্রজন্ম একদিন তাদের আগের প্রজন্মের মানুষদের সম্পর্কে জানতে পারবে।",
                "০৪ • এলাকার ইতিহাস তৈরি" to "অনেক মানুষের আলাদা আলাদা স্মৃতি একত্রিত হলে একটি এলাকার সামাজিক ইতিহাসও তৈরি হতে পারে।"
            )

            benefits.forEach { (title, desc) ->
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(title, style = MaterialTheme.typography.titleMedium, color = EmeraldDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoldSoft,
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("কী ধরনের জিনিস সংরক্ষণ করা যাবে?", style = MaterialTheme.typography.titleMedium, color = GoldDark)
                        listOf(
                            "পুরোনো ও নতুন ছবি",
                            "মানুষের নাম ও পিতার পরিচয়",
                            "পরিবার ও আত্মীয়তার তথ্য",
                            "গ্রাম, উপজেলা ও জেলার পরিচয়",
                            "গুরুত্বপূর্ণ জীবনের ঘটনা ও সংক্ষিপ্ত জীবনী"
                        ).forEach { point ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(point, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onNavigateToFind,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) { Text("খুঁজুন") }
                    Button(
                        onClick = onNavigateToTree,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) { Text("Family Tree") }
                    OutlinedButton(
                        onClick = onNavigateToUpload,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) { Text("যোগ করুন") }
                }
            }

            item { BrandFooterCard() }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = EmeraldDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        StatusPill(
                            text = "CONTACT",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = GoldSoft
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "আমাদের সঙ্গে যোগাযোগ করুন",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "কোনো ছবি সংরক্ষণ, ভুল তথ্য সংশোধন, প্রাইভেসি অনুরোধ অথবা পরামর্শের জন্য সরাসরি যোগাযোগ করতে পারেন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    label = "DIRECT CONTACT",
                    title = "সরাসরি যোগাযোগ"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ContactActionTile(
                        title = "ইমেইল করুন",
                        subtitle = "bipul.mgl1@gmail.com",
                        icon = Icons.Filled.Email,
                        testTag = "contact_email_button",
                        onClick = { context.openEmail("bipul.mgl1@gmail.com", "স্মৃতির দেয়াল সম্পর্কে") }
                    )
                    ContactActionTile(
                        title = "মোবাইল (প্রাথমিক)",
                        subtitle = "01723-068952",
                        icon = Icons.Filled.Call,
                        testTag = "contact_phone1_button",
                        onClick = { context.openDialer("01723068952") }
                    )
                    ContactActionTile(
                        title = "মোবাইল (বিকল্প)",
                        subtitle = "01602-350708",
                        icon = Icons.Filled.Call,
                        testTag = "contact_phone2_button",
                        onClick = { context.openDialer("01602350708") }
                    )
                }
            }

            item {
                SectionHeader(
                    label = "SOCIAL PLATFORMS",
                    title = "সোশ্যাল মাধ্যমে যুক্ত থাকুন"
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { context.openWebUrl("https://wa.me/8801723068952") },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("contact_whatsapp_button")
                    ) { Text("WhatsApp") }

                    OutlinedButton(
                        onClick = { context.openWebUrl("https://www.facebook.com/kaloporirbor") },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("contact_facebook_button")
                    ) { Text("Facebook") }

                    OutlinedButton(
                        onClick = { context.openWebUrl("https://www.instagram.com/kaloporirbor") },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("contact_instagram_button")
                    ) { Text("Instagram") }

                    OutlinedButton(
                        onClick = { context.openWebUrl("https://t.me/kaloporirbor") },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("contact_telegram_button")
                    ) { Text("Telegram") }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GoldSoft,
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = GoldDark)
                        Column {
                            Text("গুরুত্বপূর্ণ অনুরোধ", style = MaterialTheme.typography.titleSmall, color = GoldDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "অন্য কোনো ব্যক্তির ছবি বা ব্যক্তিগত তথ্য জমা দেওয়ার আগে সংশ্লিষ্ট ব্যক্তি বা পরিবারের সম্মতি ও তথ্যের সঠিকতা নিশ্চিত করার চেষ্টা করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { BrandFooterCard() }
        }
    }
}

@Composable
private fun ContactActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldSoft,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = EmeraldGreen)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.labelLarge)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = EmeraldDark)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
