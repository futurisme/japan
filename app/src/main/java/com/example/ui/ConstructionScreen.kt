package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.GameViewModel
import com.example.Territory
import com.example.models.ActiveConstruction
import com.example.models.BuildingCategory
import com.example.models.BuildingRegistry
import com.example.models.BuildingType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConstructionScreen(viewModel: GameViewModel) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    var selectedCategory by remember { mutableStateOf(BuildingCategory.MILITARY) }
    var selectedTerritoryForBuild by remember {
        mutableStateOf(
            viewModel.selectedTerritory ?: viewModel.territories.firstOrNull { it.isControlled } ?: viewModel.territories.firstOrNull()
        )
    }
    var buildingForModal by remember { mutableStateOf<BuildingType?>(null) }
    var showOnlyControlledTerritories by remember { mutableStateOf(true) }

    val availableTerritories = remember(viewModel.territories, showOnlyControlledTerritories) {
        if (showOnlyControlledTerritories) {
            viewModel.territories.filter { it.isControlled }
        } else {
            viewModel.territories
        }
    }

    // Keep selected territory valid
    LaunchedEffect(availableTerritories) {
        if (selectedTerritoryForBuild == null || !availableTerritories.contains(selectedTerritoryForBuild)) {
            selectedTerritoryForBuild = availableTerritories.firstOrNull()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF101C2B)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // --- TOP HEADER BAR ---
            TopHeaderBar(
                viewModel = viewModel,
                onBack = {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                    view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                    viewModel.gameState = com.example.GameState.PLAYING
                }
            )

            HorizontalDivider(color = Color(0xFF8A6B53).copy(alpha = 0.5f))

            // --- REGION / PREFECTURE SELECTOR SECTION ---
            RegionSelectorSection(
                territories = availableTerritories,
                selectedTerritory = selectedTerritoryForBuild,
                showOnlyControlled = showOnlyControlledTerritories,
                onToggleFilter = {
                    showOnlyControlledTerritories = !showOnlyControlledTerritories
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                },
                onSelectTerritory = { terr ->
                    selectedTerritoryForBuild = terr
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                    view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- CATEGORY SWITCHER (Military / Economic / Social) ---
            CategorySwitcherBar(
                selectedCategory = selectedCategory,
                onCategorySelected = { cat ->
                    if (selectedCategory != cat) {
                        selectedCategory = cat
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                        view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // --- ACTIVE CONSTRUCTION QUEUE BAR (If any) ---
            if (viewModel.constructionQueue.isNotEmpty()) {
                ConstructionQueueSection(
                    queue = viewModel.constructionQueue,
                    onCancel = { item -> viewModel.cancelConstruction(item) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // --- BUILDINGS SCROLLING LIST ---
            val activeBuildings = remember(selectedCategory) {
                BuildingRegistry.getBuildingsByCategory(selectedCategory)
            }

            AnimatedContent(
                targetState = selectedCategory,
                transitionSpec = {
                    fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                },
                modifier = Modifier.weight(1f)
            ) { category ->
                val buildings = BuildingRegistry.getBuildingsByCategory(category)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(buildings, key = { it.id }) { building ->
                        val targetId = selectedTerritoryForBuild?.id ?: ""
                        val currentCount = viewModel.getBuildingCount(targetId, building.id)
                        
                        BuildingCard(
                            building = building,
                            currentCount = currentCount,
                            targetTerritory = selectedTerritoryForBuild,
                            onBuildClick = {
                                buildingForModal = building
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                            }
                        )
                    }
                }
            }
        }

        // --- FULL SCREEN MODAL POPUP FOR QUANTITY & RESOURCE PREVIEW ---
        buildingForModal?.let { building ->
            BuildingConfirmationModal(
                building = building,
                targetTerritory = selectedTerritoryForBuild,
                viewModel = viewModel,
                onDismiss = { buildingForModal = null },
                onConfirm = { qty ->
                    selectedTerritoryForBuild?.let { terr ->
                        viewModel.startConstruction(building, terr, qty)
                    }
                    buildingForModal = null
                }
            )
        }
    }
}

@Composable
fun TopHeaderBar(viewModel: GameViewModel, onBack: () -> Unit) {
    Surface(
        color = Color(0xE62A0815),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFF5A1423), CircleShape)
                        .border(1.dp, Color(0xFF8A6B53), CircleShape)
                ) {
                    Text("←", color = Color(0xFFFDE6D5), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "BUILDING CONSTRUCTION",
                        color = Color(0xFFFDE6D5),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Develop prefecture infrastructure & boost yields",
                        color = Color(0xFFCD9C74),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Resources preview chips
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4CAF50).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("💵", fontSize = 11.sp)
                        Text("${viewModel.money}", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFF5722).copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5722).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("⚡", fontSize = 11.sp)
                        Text("${viewModel.power}", color = Color(0xFFFF5722), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun RegionSelectorSection(
    territories: List<Territory>,
    selectedTerritory: Territory?,
    showOnlyControlled: Boolean,
    onToggleFilter: () -> Unit,
    onSelectTerritory: (Territory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1B2A47).copy(alpha = 0.5f))
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TARGET PREFECTURE / REGION:",
                color = Color(0xFF8A6B53),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )

            // Filter Chip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (showOnlyControlled) Color(0xFF4CAF50).copy(alpha = 0.2f) else Color(0xFF5A1423),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (showOnlyControlled) Color(0xFF4CAF50) else Color(0xFF8A6B53)
                ),
                modifier = Modifier.clickable { onToggleFilter() }
            ) {
                Text(
                    text = if (showOnlyControlled) "✔ Controlled Only (${territories.size})" else "🌐 All Regions (${territories.size})",
                    color = if (showOnlyControlled) Color(0xFF6EE7B7) else Color(0xFFFDE6D5),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (territories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No controlled territories yet. Conquer a region to construct buildings!",
                    color = Color(0xFFFF5722),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(territories, key = { it.id }) { territory ->
                    val isSelected = territory.id == selectedTerritory?.id
                    val isControlled = territory.isControlled

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isSelected -> Color(0xFF5A1423)
                            isControlled -> Color(0xFF2A0815)
                            else -> Color(0xFF1E293B)
                        },
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = when {
                                isSelected -> Color(0xFFFFD700)
                                isControlled -> Color(0xFF4CAF50).copy(alpha = 0.6f)
                                else -> Color(0xFF475569)
                            }
                        ),
                        modifier = Modifier
                            .widthIn(min = 120.dp)
                            .clickable { onSelectTerritory(territory) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isControlled) "🏛️" else "🔒",
                                fontSize = 12.sp
                            )
                            Column {
                                Text(
                                    text = territory.name,
                                    color = if (isSelected) Color(0xFFFFD700) else Color(0xFFFDE6D5),
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isControlled) "Yield: +${territory.income}/d" else "Independent",
                                    color = if (isControlled) Color(0xFF4CAF50) else Color(0xFF94A3B8),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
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
fun CategorySwitcherBar(
    selectedCategory: BuildingCategory,
    onCategorySelected: (BuildingCategory) -> Unit
) {
    val categories = BuildingCategory.entries

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1E293B),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            categories.forEach { category ->
                val isSelected = category == selectedCategory

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) category.accentColor.copy(alpha = 0.25f) else Color.Transparent
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 0.dp,
                            color = if (isSelected) category.accentColor else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onCategorySelected(category) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(category.icon, fontSize = 15.sp)
                        Text(
                            text = category.displayName,
                            color = if (isSelected) Color(0xFFFDE6D5) else Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BuildingCard(
    building: BuildingType,
    currentCount: Int,
    targetTerritory: Territory?,
    onBuildClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xF52A0815)),
        border = androidx.compose.foundation.BorderStroke(1.dp, building.category.accentColor.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Frame
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                building.category.accentColor.copy(alpha = 0.35f),
                                Color(0xFF1E293B)
                            )
                        )
                    )
                    .border(1.dp, building.category.accentColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(building.icon, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Details Column
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = building.name,
                        color = Color(0xFFFDE6D5),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )

                    if (currentCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = building.category.accentColor.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, building.category.accentColor)
                        ) {
                            Text(
                                text = "Built: $currentCount",
                                color = building.category.accentColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = building.description,
                    color = Color(0xFFCD9C74),
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Stats & Yields Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (building.incomeBonus > 0) {
                        Text(
                            text = "+${building.incomeBonus} 💵/d",
                            color = Color(0xFF4CAF50),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (building.powerBonus > 0) {
                        Text(
                            text = "+${building.powerBonus} ⚡/d",
                            color = Color(0xFFFF5722),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (building.influenceBonus > 0) {
                        Text(
                            text = "+${building.influenceBonus} 🏛️/d",
                            color = Color(0xFF3B82F6),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "⏱️ ${building.buildTimeSeconds}s",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Cost & Construct Button Column
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "💵 ${building.baseCostMoney}",
                    color = Color(0xFF4CAF50),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
                if (building.baseCostPower > 0) {
                    Text(
                        text = "⚡ ${building.baseCostPower}",
                        color = Color(0xFFFF5722),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onBuildClick,
                    enabled = targetTerritory != null && targetTerritory.isControlled,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (targetTerritory?.isControlled == true) building.category.accentColor else Color(0xFF475569),
                        contentColor = Color(0xFFFDE6D5)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (targetTerritory?.isControlled == true) "CONSTRUCT" else "LOCKED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun BuildingConfirmationModal(
    building: BuildingType,
    targetTerritory: Territory?,
    viewModel: GameViewModel,
    onDismiss: () -> Unit,
    onConfirm: (quantity: Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    var quantity by remember { mutableIntStateOf(1) }

    val totalCostMoney = building.baseCostMoney * quantity
    val totalCostPower = building.baseCostPower * quantity
    val totalIncomeBonus = building.incomeBonus * quantity
    val totalPowerBonus = building.powerBonus * quantity
    val totalInfluenceBonus = building.influenceBonus * quantity
    val totalTimeSeconds = building.buildTimeSeconds * quantity

    val canAfford = viewModel.money >= totalCostMoney && viewModel.power >= totalCostPower

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1E293B),
                border = androidx.compose.foundation.BorderStroke(2.dp, building.category.accentColor),
                shadowElevation = 24.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Modal Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(building.category.accentColor.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(building.icon, fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = building.name,
                                    color = Color(0xFFFDE6D5),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "${building.category.displayName} Category",
                                    color = building.category.accentColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFF334155), CircleShape)
                        ) {
                            Text("✕", color = Color(0xFFFDE6D5), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    HorizontalDivider(color = Color(0xFF334155), modifier = Modifier.padding(vertical = 12.dp))

                    // Target Location Info
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0F172A),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Construction Site:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text(
                                text = targetTerritory?.name ?: "None Selected",
                                color = Color(0xFFFFD700),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quantity Selection Control
                    Text(
                        text = "SELECT QUANTITY TO BUILD:",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = {
                                if (quantity > 1) {
                                    quantity--
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                            modifier = Modifier.size(40.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("−", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = "$quantity",
                            color = Color(0xFFFFD700),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        )

                        Button(
                            onClick = {
                                if (quantity < 99) {
                                    quantity++
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                            modifier = Modifier.size(40.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("+", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick Quantity Presets
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 5, 10, 25).forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (quantity == preset) building.category.accentColor else Color(0xFF334155),
                                modifier = Modifier.clickable {
                                    quantity = preset
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                }
                            ) {
                                Text(
                                    text = "+$preset",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dynamic Cost & Yield Preview Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "RESOURCE REQUIREMENT & YIELD PREVIEW",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )

                            HorizontalDivider(color = Color(0xFF1E293B))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Required Capital:", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                                Text(
                                    text = "💵 $totalCostMoney (Have: ${viewModel.money})",
                                    color = if (viewModel.money >= totalCostMoney) Color(0xFF4CAF50) else Color(0xFFEF4444),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (totalCostPower > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Required Power:", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                                    Text(
                                        text = "⚡ $totalCostPower (Have: ${viewModel.power})",
                                        color = if (viewModel.power >= totalCostPower) Color(0xFFFF5722) else Color(0xFFEF4444),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Construction Duration:", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                                Text(
                                    text = "⏱️ ${totalTimeSeconds}s",
                                    color = Color(0xFF38BDF8),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            HorizontalDivider(color = Color(0xFF1E293B))

                            Text(
                                text = "EXPECTED REGIONAL YIELDS:",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )

                            if (totalIncomeBonus > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Daily Revenue Yield:", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                                    Text("+$totalIncomeBonus 💵/day", color = Color(0xFF4CAF50), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (totalPowerBonus > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Daily Military Power:", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                                    Text("+$totalPowerBonus ⚡/day", color = Color(0xFFFF5722), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (totalInfluenceBonus > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Daily Influence Boost:", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                                    Text("+$totalInfluenceBonus 🏛️/day", color = Color(0xFF3B82F6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569))
                        ) {
                            Text("CANCEL", color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                if (canAfford) {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                    view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                    onConfirm(quantity)
                                }
                            },
                            enabled = canAfford,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canAfford) building.category.accentColor else Color(0xFF334155),
                                contentColor = Color(0xFFFDE6D5)
                            )
                        ) {
                            Text(
                                text = if (canAfford) "CONFIRM BUILD" else "INSUFFICIENT FUNDS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConstructionQueueSection(
    queue: List<ActiveConstruction>,
    onCancel: (ActiveConstruction) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1E293B),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏗️", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ACTIVE CONSTRUCTION QUEUE (${queue.size})",
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                queue.forEach { item ->
                    val progressFraction = (item.progressSeconds / item.totalSeconds).coerceIn(0f, 1f)
                    val remainingSeconds = (item.totalSeconds - item.progressSeconds).coerceAtLeast(0f).toInt()

                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.buildingType.icon, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${item.quantity}x ${item.buildingType.name}",
                                        color = Color(0xFFFDE6D5),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = " @ ${item.territoryName}",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.sp
                                    )
                                }

                                Text(
                                    text = "⏱️ ${remainingSeconds}s left",
                                    color = Color(0xFFFFD700),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = item.buildingType.category.accentColor,
                                trackColor = Color(0xFF334155)
                            )
                        }
                    }
                }
            }
        }
    }
}
