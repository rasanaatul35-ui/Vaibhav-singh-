package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.SosEmergencyDialog
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.GuidesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MapScreen
import com.example.ui.theme.DisasterShieldTheme
import com.example.ui.theme.LocalShieldPalette
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MapFilter

object ShieldRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_ALERTS = "alerts"
    const val ROUTE_MAP = "map"
    const val ROUTE_GUIDES = "guides"
    const val ROUTE_FAMILY = "family"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavDestinationItem(ShieldRoutes.ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavDestinationItem(ShieldRoutes.ROUTE_ALERTS, "Alerts", Icons.Filled.NotificationsActive, Icons.Outlined.NotificationsActive),
    NavDestinationItem(ShieldRoutes.ROUTE_MAP, "Map", Icons.Filled.Map, Icons.Outlined.Map),
    NavDestinationItem(ShieldRoutes.ROUTE_GUIDES, "Guides", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NavDestinationItem(ShieldRoutes.ROUTE_FAMILY, "Family", Icons.Filled.FamilyRestroom, Icons.Outlined.FamilyRestroom)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as DisasterShieldApp
        setContent {
            DisasterShieldTheme {
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(app.repository)
                )
                DisasterShieldRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DisasterShieldRoot(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalShieldPalette.current
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var requestedGuideTab by rememberSaveable { mutableIntStateOf(0) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    fun requestGpsPermissionOrRefresh() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            viewModel.onLocationPermissionResult(true)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            viewModel.onLocationPermissionResult(true)
        }
    }

    LaunchedEffect(uiState.syncStatusMessage) {
        uiState.syncStatusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSyncMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ShieldRoutes.ROUTE_HOME

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = palette.navyDeep,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = palette.navySurface,
                        contentColor = palette.textWhite
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = palette.navyDeep,
                                    selectedTextColor = palette.skyBlueAccent,
                                    indicatorColor = palette.skyBlueAccent,
                                    unselectedIconColor = palette.textSlate,
                                    unselectedTextColor = palette.textMuted
                                ),
                                modifier = Modifier.testTag("nav_${item.route}")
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
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = palette.navySurface,
                        contentColor = palette.textWhite,
                        header = {
                            FloatingActionButton(
                                onClick = { viewModel.openSosModal() },
                                containerColor = palette.sosRed,
                                contentColor = palette.textWhite,
                                modifier = Modifier.testTag("rail_sos_fab")
                            ) {
                                Icon(Icons.Filled.CrisisAlert, contentDescription = "SOS Emergency")
                            }
                        }
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = palette.navyDeep,
                                    selectedTextColor = palette.skyBlueAccent,
                                    indicatorColor = palette.skyBlueAccent,
                                    unselectedIconColor = palette.textSlate,
                                    unselectedTextColor = palette.textMuted
                                ),
                                modifier = Modifier.testTag("rail_${item.route}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ShieldRoutes.ROUTE_HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1100.dp)
                    ) {
                        composable(ShieldRoutes.ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                isWideScreen = isWideScreen,
                                onOpenSos = { viewModel.openSosModal() },
                                onToggleOffline = {
                                    viewModel.toggleOfflineMode(!uiState.userPrefs.offlineModeEnabled)
                                },
                                onRefresh = { viewModel.refreshData() },
                                onRequestLocation = { requestGpsPermissionOrRefresh() },
                                onNavigateAlerts = { navigateToTab(ShieldRoutes.ROUTE_ALERTS) },
                                onNavigateMapShelters = {
                                    viewModel.setMapFilter(MapFilter.SHELTERS)
                                    navigateToTab(ShieldRoutes.ROUTE_MAP)
                                },
                                onNavigateLiveMap = {
                                    viewModel.setMapFilter(MapFilter.ALL)
                                    navigateToTab(ShieldRoutes.ROUTE_MAP)
                                },
                                onNavigateSafetyGuides = {
                                    requestedGuideTab = 0
                                    navigateToTab(ShieldRoutes.ROUTE_GUIDES)
                                },
                                onNavigateFirstAid = {
                                    requestedGuideTab = 1
                                    navigateToTab(ShieldRoutes.ROUTE_GUIDES)
                                },
                                onNavigateEmergencyContacts = { navigateToTab(ShieldRoutes.ROUTE_FAMILY) },
                                onNavigateFamilySafety = { navigateToTab(ShieldRoutes.ROUTE_FAMILY) }
                            )
                        }

                        composable(ShieldRoutes.ROUTE_ALERTS) {
                            AlertsScreen(
                                uiState = uiState,
                                onSelectFilter = { viewModel.setAlertFilter(it) },
                                onRefresh = { viewModel.refreshData() },
                                onSubmitCommunityReport = { title, desc, type, sev, loc ->
                                    viewModel.submitCommunityReport(title, desc, type, sev, loc)
                                },
                                onLocateAlertOnMap = { alertId ->
                                    viewModel.setMapFilter(MapFilter.ALL)
                                    viewModel.selectAlertOnMap(alertId)
                                    navigateToTab(ShieldRoutes.ROUTE_MAP)
                                }
                            )
                        }

                        composable(ShieldRoutes.ROUTE_MAP) {
                            MapScreen(
                                uiState = uiState,
                                isWideScreen = isWideScreen,
                                onSelectFilter = { viewModel.setMapFilter(it) },
                                onSelectFacility = { viewModel.selectFacility(it) },
                                onSelectAlert = { viewModel.selectAlertOnMap(it) },
                                onRefresh = { viewModel.refreshData() },
                                onRequestLocation = { requestGpsPermissionOrRefresh() }
                            )
                        }

                        composable(ShieldRoutes.ROUTE_GUIDES) {
                            GuidesScreen(
                                uiState = uiState,
                                requestedTabIndex = requestedGuideTab,
                                onSearchChange = { viewModel.setGuideSearchQuery(it) },
                                onToggleChecklistItem = { id, checked ->
                                    viewModel.togglePreparednessItem(id, checked)
                                }
                            )
                        }

                        composable(ShieldRoutes.ROUTE_FAMILY) {
                            FamilyScreen(
                                uiState = uiState,
                                safeCheckInMessage = viewModel.buildSafeCheckInShareMessage(),
                                sosShareMessage = viewModel.buildSosShareMessage(),
                                onLogCheckIn = { status, msg ->
                                    viewModel.logFamilyCheckIn(status, msg)
                                },
                                onSaveContact = { viewModel.saveTrustedContact(it) },
                                onDeleteContact = { viewModel.deleteTrustedContact(it) },
                                onOpenSos = { viewModel.openSosModal() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showSosModal) {
        SosEmergencyDialog(
            userPrefs = uiState.userPrefs,
            trustedContacts = uiState.trustedContacts,
            sosShareMessage = viewModel.buildSosShareMessage(),
            isBeaconActive = uiState.isSosBeaconActive,
            onToggleBeacon = { viewModel.toggleSosBeacon() },
            onLogSosTriggered = {
                viewModel.logFamilyCheckIn("SOS", viewModel.buildSosShareMessage())
            },
            onDismiss = { viewModel.dismissSosModal() }
        )
    }
}
