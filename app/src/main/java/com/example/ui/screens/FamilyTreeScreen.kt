package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MemorialBorder
import com.example.ui.theme.MemorialRedDark
import com.example.ui.theme.MemorialSoft
import com.example.util.BanglaUtils
import com.example.util.FamilyTreeViewData
import com.example.util.RelativeItem

@Composable
fun FamilyTreeScreen(
    viewModel: FamilyTreeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.historyCount > 0) {
        viewModel.navigateBackInTree()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                TreeHeaderAndSearchCard(
                    searchQuery = uiState.searchQuery,
                    showDropdown = uiState.showDropdown,
                    matches = uiState.searchMatches,
                    historyCount = uiState.historyCount,
                    onSearchInput = viewModel::onSearchInput,
                    onClearSearch = { viewModel.onSearchInput("") },
                    onSelectCandidate = viewModel::selectMainPerson,
                    onBackInTree = { viewModel.navigateBackInTree() },
                    onRefresh = { viewModel.loadTree() }
                )
            }

            if (uiState.isLoading) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text("Family Tree তথ্য লোড হচ্ছে...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else if (uiState.error != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MemorialSoft,
                        border = BorderStroke(1.dp, MemorialBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiState.error ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MemorialRedDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { viewModel.loadTree() }) {
                                Text("আবার চেষ্টা করুন")
                            }
                        }
                    }
                }
            } else {
                val data = uiState.treeData
                if (data == null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "কোনো ব্যক্তির তথ্য পাওয়া যায়নি।",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(22.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    item {
                        TreeSummaryGrid(data = data)
                    }

                    item {
                        MainPersonHighlightCard(
                            mainPerson = data.mainPerson,
                            spouses = data.spouses,
                            onSelectMain = viewModel::selectMainPerson
                        )
                    }

                    val sections = listOf(
                        "দাদা-দাদি / নানা-নানি" to data.grandparents,
                        "বাবা-মা" to data.parents,
                        "ভাই-বোন" to data.siblings,
                        "সন্তান" to data.children,
                        "নাতি-নাতনি" to data.grandchildren,
                        "চাচা-ফুফু / মামা-খালা" to data.unclesAunts,
                        "ভাইপো-ভাতিজি / ভাগনে-ভাগনি" to data.niecesNephews,
                        "চাচাতো / ফুফাতো / মামাতো / খালাতো ভাই-বোন" to data.cousins
                    ).filter { it.second.isNotEmpty() }

                    if (sections.isEmpty() && data.spouses.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = GoldSoft,
                                border = BorderStroke(1.dp, GoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "এই ব্যক্তির সাথে যুক্ত কোনো পারিবারিক সম্পর্ক এখনো যোগ করা হয়নি।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GoldDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        sections.forEach { (title, items) ->
                            item {
                                RelationshipSectionCard(
                                    title = title,
                                    items = items,
                                    onMakeMain = viewModel::selectMainPerson
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TreeHeaderAndSearchCard(
    searchQuery: String,
    showDropdown: Boolean,
    matches: List<TreeSearchCandidate>,
    historyCount: Int,
    onSearchInput: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSelectCandidate: (String) -> Unit,
    onBackInTree: () -> Unit,
    onRefresh: () -> Unit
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🌳 পরিবারের গাছ (Family Tree)",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "নাম লিখে মানুষ খুঁজুন এবং যেকোনো সদস্যকে Main করে সম্পর্ক দেখুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "রিফ্রেশ", tint = Color.White)
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (historyCount > 0) {
                    OutlinedButton(
                        onClick = onBackInTree,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("tree_back_history_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("আগের ব্যক্তিতে ফিরে যান")
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchInput,
                    label = { Text("ব্যক্তির নাম লিখুন") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = onClearSearch,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tree_search_input")
                )

                if (showDropdown) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldSoft,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (matches.isEmpty()) {
                            Text(
                                text = "কোনো ব্যক্তি পাওয়া যায়নি।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        } else {
                            Column {
                                matches.take(8).forEachIndexed { idx, candidate ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clickable { onSelectCandidate(candidate.id) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                            .testTag("tree_candidate_${candidate.id}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = null,
                                            tint = EmeraldGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = candidate.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (idx < matches.take(8).lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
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
private fun TreeSummaryGrid(data: FamilyTreeViewData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TreeCountBox("বাবা/মা", data.parents.size, Modifier.weight(1f))
        TreeCountBox("সন্তান", data.children.size, Modifier.weight(1f))
        TreeCountBox("ভাই/বোন", data.siblings.size, Modifier.weight(1f))
        TreeCountBox("স্বামী/স্ত্রী", data.spouses.size, Modifier.weight(1f))
    }
}

@Composable
private fun TreeCountBox(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = BanglaUtils.toBanglaNumber(count),
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldGreen,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainPersonHighlightCard(
    mainPerson: RelativeItem,
    spouses: List<RelativeItem>,
    onSelectMain: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = EmeraldSoft,
        border = BorderStroke(1.5.dp, EmeraldGreen),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AccountTree, contentDescription = null, tint = EmeraldDark)
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(
                    text = "Main Person",
                    containerColor = EmeraldGreen,
                    contentColor = Color.White
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = mainPerson.name,
                style = MaterialTheme.typography.headlineSmall,
                color = EmeraldDeep
            )

            if (spouses.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "স্বামী / স্ত্রী",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    spouses.forEach { spouse ->
                        RelativeMemberCard(
                            item = spouse,
                            isSpouse = true,
                            onMakeMain = { onSelectMain(spouse.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelationshipSectionCard(
    title: String,
    items: List<RelativeItem>,
    onMakeMain: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldDark,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    text = "${BanglaUtils.toBanglaNumber(items.size)} জন",
                    containerColor = EmeraldSoft,
                    contentColor = EmeraldDark
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items.forEach { item ->
                    RelativeMemberCard(
                        item = item,
                        isSpouse = false,
                        onMakeMain = { onMakeMain(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RelativeMemberCard(
    item: RelativeItem,
    isSpouse: Boolean,
    onMakeMain: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSpouse) GoldSoft else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isSpouse) GoldBorder else MaterialTheme.colorScheme.outline),
        modifier = Modifier.widthIn(min = 150.dp, max = 240.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = item.relationLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSpouse) GoldDark else EmeraldGreen,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onMakeMain,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSpouse) GoldAccent else EmeraldGreen
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("tree_make_main_${item.id}")
            ) {
                Text("Main করুন", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
