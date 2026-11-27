package com.example.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.FounderDrawerContent
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.DetailsScreen
import com.example.ui.screens.FamilyTreeScreen
import com.example.ui.screens.FamilyTreeViewModel
import com.example.ui.screens.FindScreen
import com.example.ui.screens.FindViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HomeViewModel
import com.example.ui.screens.UploadScreen
import com.example.ui.screens.UploadViewModel
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable data object Home : AppRoute
    @Serializable data object Find : AppRoute
    @Serializable data object Upload : AppRoute
    @Serializable data object FamilyTree : AppRoute
    @Serializable data object About : AppRoute
    @Serializable data object Details : AppRoute
    @Serializable data object Contact : AppRoute
}

private data class TopLevelTab(
    val route: AppRoute,
    val routeKey: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmritirDeyalApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val homeViewModel: HomeViewModel = viewModel()
    val findViewModel: FindViewModel = viewModel()
    val uploadViewModel: UploadViewModel = viewModel()
    val treeViewModel: FamilyTreeViewModel = viewModel()

    var pendingFindQuery by remember { mutableStateOf<String?>(null) }
    var pendingFindPersonId by remember { mutableStateOf<String?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination

    val currentKey = when {
        currentDest?.hasRoute<AppRoute.Home>() == true -> "home"
        currentDest?.hasRoute<AppRoute.Find>() == true -> "find"
        currentDest?.hasRoute<AppRoute.Upload>() == true -> "upload"
        currentDest?.hasRoute<AppRoute.FamilyTree>() == true -> "tree"
        currentDest?.hasRoute<AppRoute.About>() == true -> "about"
        currentDest?.hasRoute<AppRoute.Details>() == true -> "details"
        currentDest?.hasRoute<AppRoute.Contact>() == true -> "contact"
        else -> "home"
    }

    val topLevelTabs = listOf(
        TopLevelTab(AppRoute.Home, "home", stringResource(R.string.nav_home), Icons.Filled.Home, Icons.Outlined.Home),
        TopLevelTab(AppRoute.Find, "find", stringResource(R.string.nav_find), Icons.Filled.Search, Icons.Outlined.Search),
        TopLevelTab(AppRoute.Upload, "upload", stringResource(R.string.nav_upload), Icons.Filled.AddPhotoAlternate, Icons.Outlined.AddPhotoAlternate),
        TopLevelTab(AppRoute.FamilyTree, "tree", stringResource(R.string.nav_tree), Icons.Filled.AccountTree, Icons.Outlined.AccountTree)
    )

    val isTopLevel = currentKey in setOf("home", "find", "upload", "tree")

    fun navigateTopLevel(route: AppRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateByKey(key: String) {
        when (key) {
            "home" -> navigateTopLevel(AppRoute.Home)
            "find" -> navigateTopLevel(AppRoute.Find)
            "upload" -> navigateTopLevel(AppRoute.Upload)
            "tree" -> navigateTopLevel(AppRoute.FamilyTree)
            "about" -> navController.navigate(AppRoute.About) { launchSingleTop = true }
            "details" -> navController.navigate(AppRoute.Details) { launchSingleTop = true }
            "contact" -> navController.navigate(AppRoute.Contact) { launchSingleTop = true }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            FounderDrawerContent(
                currentRouteKey = currentKey,
                onNavigate = ::navigateByKey,
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        navigationIcon = {
                            if (isTopLevel) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("topbar_drawer_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Menu,
                                        contentDescription = stringResource(R.string.cd_open_drawer)
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("topbar_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back)
                                    )
                                }
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.smriti_wall_launcher_1795767640118),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = when (currentKey) {
                                            "about" -> "প্রতিষ্ঠাতা — বিপুল শেখ"
                                            "details" -> "প্রকল্পের বিস্তারিত"
                                            "contact" -> "যোগাযোগ"
                                            else -> stringResource(R.string.app_name)
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.app_subtitle),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail && isTopLevel) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topLevelTabs.forEach { tab ->
                                val selected = currentKey == tab.routeKey
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmeraldGreen,
                                        selectedTextColor = EmeraldGreen,
                                        indicatorColor = EmeraldSoft
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${tab.routeKey}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail && isTopLevel) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                topLevelTabs.forEach { tab ->
                                    val selected = currentKey == tab.routeKey
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = EmeraldGreen,
                                            selectedTextColor = EmeraldGreen,
                                            indicatorColor = EmeraldSoft
                                        ),
                                        modifier = Modifier.testTag("rail_nav_${tab.routeKey}")
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoute.Home
                        ) {
                            composable<AppRoute.Home> {
                                HomeScreen(
                                    viewModel = homeViewModel,
                                    onSearchQuery = { q ->
                                        pendingFindQuery = q
                                        pendingFindPersonId = null
                                        navigateTopLevel(AppRoute.Find)
                                    },
                                    onOpenProfile = { id ->
                                        pendingFindPersonId = id
                                        pendingFindQuery = null
                                        navigateTopLevel(AppRoute.Find)
                                    },
                                    onNavigateToFind = { navigateTopLevel(AppRoute.Find) },
                                    onNavigateToUpload = { navigateTopLevel(AppRoute.Upload) },
                                    onNavigateToTree = { navigateTopLevel(AppRoute.FamilyTree) },
                                    onNavigateToDetails = { navigateByKey("details") },
                                    onNavigateToContact = { navigateByKey("contact") }
                                )
                            }

                            composable<AppRoute.Find> {
                                FindScreen(
                                    viewModel = findViewModel,
                                    initialQuery = pendingFindQuery,
                                    initialPersonId = pendingFindPersonId,
                                    onConsumeNavArgs = {
                                        pendingFindQuery = null
                                        pendingFindPersonId = null
                                    }
                                )
                            }

                            composable<AppRoute.Upload> {
                                UploadScreen(
                                    viewModel = uploadViewModel,
                                    onOpenProfileById = { createdId ->
                                        pendingFindPersonId = createdId
                                        pendingFindQuery = null
                                        navigateTopLevel(AppRoute.Find)
                                    }
                                )
                            }

                            composable<AppRoute.FamilyTree> {
                                FamilyTreeScreen(viewModel = treeViewModel)
                            }

                            composable<AppRoute.About> {
                                AboutScreen(
                                    onNavigateToTree = { navigateTopLevel(AppRoute.FamilyTree) },
                                    onNavigateToFind = { navigateTopLevel(AppRoute.Find) },
                                    onNavigateToContact = { navigateByKey("contact") }
                                )
                            }

                            composable<AppRoute.Details> {
                                DetailsScreen(
                                    onNavigateToFind = { navigateTopLevel(AppRoute.Find) },
                                    onNavigateToTree = { navigateTopLevel(AppRoute.FamilyTree) },
                                    onNavigateToUpload = { navigateTopLevel(AppRoute.Upload) }
                                )
                            }

                            composable<AppRoute.Contact> {
                                ContactScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
