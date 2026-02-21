package com.app.caffy.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.caffy.data.local.database.CaffeineType
import com.app.caffy.data.local.database.IntakeEntry
import com.app.caffy.ui.theme.CaffyTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    windowSizeClass: WindowSizeClass,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
    onNavigateToSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.ShowToast -> snackbarHostState.showSnackbar(effect.message)
                is HomeEffect.NavigateToSettings -> onNavigateToSettings()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Dashboard",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.handleIntent(HomeIntent.NavigateToSettings) }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        DashboardContent(
            widthSizeClass = windowSizeClass.widthSizeClass,
            state = state,
            onAddIntake = { viewModel.handleIntent(HomeIntent.AddIntake(it)) },
            onDeleteIntake = { viewModel.handleIntent(HomeIntent.DeleteIntake(it)) },
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
private fun DashboardContent(
    widthSizeClass: WindowWidthSizeClass,
    state: HomeState,
    onAddIntake: (CaffeineType) -> Unit,
    onDeleteIntake: (IntakeEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val isExpandedScreen = widthSizeClass != WindowWidthSizeClass.Compact

    if (isExpandedScreen) {
        TwoPaneLayout(
            state = state,
            onAddIntake = onAddIntake,
            onDeleteIntake = onDeleteIntake,
            modifier = modifier
        )
    } else {
        CompactLayout(
            state = state,
            onAddIntake = onAddIntake,
            onDeleteIntake = onDeleteIntake,
            modifier = modifier
        )
    }
}

@Composable
private fun TwoPaneLayout(
    state: HomeState,
    onAddIntake: (CaffeineType) -> Unit,
    onDeleteIntake: (IntakeEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Left pane: Progress + Quick Add
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ProgressSection(state)
            QuickAddSection(state, onAddIntake)
        }

        // Right pane: History
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Today's Intake",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            HistoryList(state, onDeleteIntake)
        }
    }
}

@Composable
private fun CompactLayout(
    state: HomeState,
    onAddIntake: (CaffeineType) -> Unit,
    onDeleteIntake: (IntakeEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item { ProgressSection(state) }
        item { QuickAddSection(state, onAddIntake) }
        item {
            Text(
                text = "Today's Intake",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (state.history.isEmpty()) {
            item { EmptyHistoryView() }
        } else {
            items(state.history) { item ->
                IntakeHistoryItem(
                    item = item,
                    onDelete = { onDeleteIntake(item.entry) }
                )
            }
        }
    }
}

@Composable
private fun ProgressSection(state: HomeState) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressBar(
            percentage = if (state.dailyLimit > 0) {
                (state.todayTotal.toFloat() / state.dailyLimit.toFloat()).coerceIn(0f, 1f)
            } else 0f,
            number = state.todayTotal,
            max = state.dailyLimit,
            radius = 120.dp,
            strokeWidth = 24.dp,
            primaryColor = MaterialTheme.colorScheme.primary,
            secondaryColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun QuickAddSection(
    state: HomeState,
    onAddIntake: (CaffeineType) -> Unit
) {
    Column {
        Text(
            text = "Quick Add",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        if (state.caffeineTypes.isEmpty()) {
            EmptyCaffeineTypesView()
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.caffeineTypes) { type ->
                    QuickAddButton(
                        type = type,
                        onClick = { onAddIntake(type) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryList(
    state: HomeState,
    onDeleteIntake: (IntakeEntry) -> Unit
) {
    if (state.history.isEmpty()) {
        EmptyHistoryView()
    } else {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.history) { item ->
                IntakeHistoryItem(
                    item = item,
                    onDelete = { onDeleteIntake(item.entry) }
                )
            }
        }
    }
}

@Composable
private fun EmptyCaffeineTypesView() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No caffeine types.\nGo to Settings to add.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EmptyHistoryView() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No intake recorded today.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickAddButton(
    type: CaffeineType,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocalCafe,
                contentDescription = type.name,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = type.name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
        Text(
            text = "${type.amountMg}mg",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun IntakeHistoryItem(
    item: IntakeEntryWithIcon,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalCafe,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = item.typeName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = dateFormat.format(Date(item.entry.timestamp)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${item.entry.amountMg} mg",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

// ============== Previews ==============

@Preview(showBackground = true, device = Devices.PHONE)
@Preview(showBackground = true, device = Devices.FOLDABLE)
@Composable
private fun DashboardScreenCompactPreview() {
    CaffyTheme {
        DashboardContent(
            widthSizeClass = WindowWidthSizeClass.Compact,
            state = HomeState(
                dailyLimit = 400,
                todayTotal = 150,
                history = listOf(
                    IntakeEntryWithIcon(
                        entry = IntakeEntry(
                            id = 1,
                            caffeineTypeId = 1,
                            amountMg = 100,
                            timestamp = System.currentTimeMillis() - 3600000
                        ),
                        typeName = "Coffee",
                        typeIcon = ""
                    ),
                    IntakeEntryWithIcon(
                        entry = IntakeEntry(
                            id = 2,
                            caffeineTypeId = 2,
                            amountMg = 50,
                            timestamp = System.currentTimeMillis() - 7200000
                        ),
                        typeName = "Espresso",
                        typeIcon = ""
                    )
                ),
                caffeineTypes = listOf(
                    CaffeineType(id = 1, name = "Coffee", amountMg = 100, icon = ""),
                    CaffeineType(id = 2, name = "Espresso", amountMg = 50, icon = ""),
                    CaffeineType(id = 3, name = "Green Tea", amountMg = 30, icon = "")
                )
            ),
            onAddIntake = {},
            onDeleteIntake = {}
        )
    }
}

@Preview(showBackground = true, device = Devices.TABLET)
@Preview(showBackground = true, device = Devices.DESKTOP)
@Composable
private fun DashboardScreenExpandedPreview() {
    CaffyTheme {
        DashboardContent(
            widthSizeClass = WindowWidthSizeClass.Expanded,
            state = HomeState(
                dailyLimit = 400,
                todayTotal = 150,
                history = listOf(
                    IntakeEntryWithIcon(
                        entry = IntakeEntry(
                            id = 1,
                            caffeineTypeId = 1,
                            amountMg = 100,
                            timestamp = System.currentTimeMillis() - 3600000
                        ),
                        typeName = "Coffee",
                        typeIcon = ""
                    ),
                    IntakeEntryWithIcon(
                        entry = IntakeEntry(
                            id = 2,
                            caffeineTypeId = 2,
                            amountMg = 50,
                            timestamp = System.currentTimeMillis() - 7200000
                        ),
                        typeName = "Espresso",
                        typeIcon = ""
                    )
                ),
                caffeineTypes = listOf(
                    CaffeineType(id = 1, name = "Coffee", amountMg = 100, icon = ""),
                    CaffeineType(id = 2, name = "Espresso", amountMg = 50, icon = ""),
                    CaffeineType(id = 3, name = "Green Tea", amountMg = 30, icon = "")
                )
            ),
            onAddIntake = {},
            onDeleteIntake = {}
        )
    }
}

@Preview(showBackground = true, device = Devices.PHONE)
@Composable
private fun DashboardScreenEmptyPreview() {
    CaffyTheme {
        DashboardContent(
            widthSizeClass = WindowWidthSizeClass.Compact,
            state = HomeState(
                dailyLimit = 400,
                todayTotal = 0,
                history = emptyList(),
                caffeineTypes = emptyList()
            ),
            onAddIntake = {},
            onDeleteIntake = {}
        )
    }
}
