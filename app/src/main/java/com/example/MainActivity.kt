package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ServiceState
import com.example.model.BatteryStatus
import com.example.service.BatteryMonitoringService
import com.example.ui.screens.BatterySpecsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FlowHistoryScreen
import com.example.ui.screens.WidgetSettingsScreen
import com.example.ui.theme.ElegantBackground
import com.example.ui.theme.ElegantCardBorder
import com.example.ui.theme.ElegantIconBg
import com.example.ui.theme.IceBlueHero
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.BatteryViewModel

enum class MainNavigationTab(val label: String, val icon: ImageVector, val tag: String) {
    DASHBOARD("Home", Icons.Default.Dashboard, "tab_dashboard"),
    FLOW_GRAPH("History", Icons.Default.History, "tab_flow"),
    SPECS("Specs", Icons.Default.Sensors, "tab_specs"),
    WIDGET("Settings", Icons.Default.Settings, "tab_widget")
}

class MainActivity : ComponentActivity() {

    private val viewModel: BatteryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // If monitoring is active, ensure the Foreground Service is running
        if (ServiceState.isMonitoring(this)) {
            BatteryMonitoringService.startService(this)
        }

        setContent {
            MyApplicationTheme(darkTheme = true) {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Seamlessly update monitoring state on resume
        viewModel.checkServiceState()
        if (ServiceState.isMonitoring(this)) {
            BatteryMonitoringService.startService(this)
        }
        viewModel.refreshNow()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: BatteryViewModel) {
    val context = LocalContext.current

    // Request notification permission on Android 13+ to support uninterrupted background telemetry
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted && ServiceState.isMonitoring(context)) {
                BatteryMonitoringService.startService(context)
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val batteryInfo by viewModel.batteryInfo.collectAsStateWithLifecycle()
    val isMonitoring by viewModel.isMonitoring.collectAsStateWithLifecycle()
    val historyPoints by viewModel.history.collectAsStateWithLifecycle()
    val sessionStats by viewModel.stats.collectAsStateWithLifecycle()
    val eventLogs by viewModel.eventLogs.collectAsStateWithLifecycle()
    val useFahrenheit by viewModel.useFahrenheit.collectAsStateWithLifecycle()
    val refreshIntervalMs by viewModel.refreshIntervalMs.collectAsStateWithLifecycle()

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = MainNavigationTab.values()

    Scaffold(
        containerColor = ElegantBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "AmperePulse",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 24.sp,
                                    letterSpacing = (-0.5).sp,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = if (isMonitoring) "Live Service Active" else "Monitoring Paused",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isMonitoring) Color(0xFF81C784) else Color(0xFFFFB74D),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }

                        // Top right actions: Power Toggle & Refresh Sync
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Stop / Resume Service Button
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isMonitoring) Color(0xFF332020) else Color(0xFF1E3324)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isMonitoring) {
                                            viewModel.stopMonitoring()
                                        } else {
                                            viewModel.startMonitoring()
                                        }
                                    },
                                    modifier = Modifier.testTag("btn_top_toggle_monitoring")
                                ) {
                                    Icon(
                                        imageVector = if (isMonitoring) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow,
                                        contentDescription = if (isMonitoring) "Stop App Monitoring" else "Resume App Monitoring",
                                        tint = if (isMonitoring) Color(0xFFFF6B6B) else Color(0xFF81C784),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Sync Refresh Button
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ElegantIconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(
                                    onClick = { viewModel.refreshNow() },
                                    modifier = Modifier.testTag("btn_top_refresh_sync")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = "Live metrics sync",
                                        tint = IceBlueHero,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ElegantBackground
                )
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ElegantBackground)
                    .border(
                        width = 1.dp,
                        color = ElegantCardBorder
                    )
            ) {
                NavigationBar(
                    containerColor = ElegantBackground,
                    tonalElevation = 0.dp
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedTabIndex == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTabIndex = index },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                        fontSize = 11.sp
                                    )
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = IceBlueHero,
                                selectedTextColor = IceBlueHero,
                                indicatorColor = ElegantIconBg,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedTabIndex,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "TabContentAnimation",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { targetIndex ->
            when (targetIndex) {
                0 -> DashboardScreen(
                    batteryInfo = batteryInfo,
                    isMonitoring = isMonitoring,
                    useFahrenheit = useFahrenheit,
                    onToggleMonitoring = {
                        if (isMonitoring) {
                            viewModel.stopMonitoring()
                        } else {
                            viewModel.startMonitoring()
                        }
                    },
                    onRefresh = { viewModel.refreshNow() }
                )
                1 -> FlowHistoryScreen(
                    points = historyPoints,
                    stats = sessionStats,
                    eventLogs = eventLogs,
                    onResetStats = { viewModel.resetSessionStats() }
                )
                2 -> BatterySpecsScreen(
                    batteryInfo = batteryInfo
                )
                3 -> WidgetSettingsScreen(
                    batteryInfo = batteryInfo,
                    isMonitoring = isMonitoring,
                    useFahrenheit = useFahrenheit,
                    onToggleMonitoring = {
                        if (isMonitoring) {
                            viewModel.stopMonitoring()
                        } else {
                            viewModel.startMonitoring()
                        }
                    },
                    onUseFahrenheitChange = { viewModel.setUseFahrenheit(it) },
                    refreshIntervalMs = refreshIntervalMs,
                    onRefreshIntervalChange = { viewModel.setRefreshInterval(it) },
                    onSyncWidget = { viewModel.refreshNow() }
                )
            }
        }
    }
}
