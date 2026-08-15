package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.GameViewModel
import com.example.Territory

@Composable
fun DiplomacyScreen(viewModel: GameViewModel) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    val foreignFactions = viewModel.territories.filter { !it.isControlled }
    var selectedFaction by remember { mutableStateOf<Territory?>(null) }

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
            // Header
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
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                viewModel.gameState = com.example.GameState.PLAYING
                            },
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
                                text = "GLOBAL DIPLOMACY",
                                color = Color(0xFFFDE6D5),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Manage relations and sign treaties",
                                color = Color(0xFFCD9C74),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF8A6B53).copy(alpha = 0.5f))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(foreignFactions, key = { it.id }) { territory ->
                    FactionCard(territory) {
                        selectedFaction = territory
                    }
                }
            }
        }
    }

    selectedFaction?.let { territory ->
        DiplomacyModal(
            territory = territory,
            viewModel = viewModel,
            onDismiss = { selectedFaction = null }
        )
    }
}

@Composable
fun FactionCard(territory: Territory, onClick: () -> Unit) {
    val leader = territory.leader
    val relationColor = when {
        leader.relationWithPlayer >= 75 -> Color(0xFF4CAF50)
        leader.relationWithPlayer >= 40 -> Color(0xFF2196F3)
        leader.relationWithPlayer >= 20 -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(territory.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text("Leader: ${leader.name} • ${leader.personality.name}", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                
                // Status Badges
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (leader.isAlly) {
                        BadgeIcon("🤝", Color(0xFF4CAF50))
                    } else if (leader.hasNonAggressionPact) {
                        BadgeIcon("🛡️", Color(0xFF2196F3))
                    }
                    if (leader.hasTradeAgreement) {
                        BadgeIcon("💵", Color(0xFFFFD700))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Relationship Bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("RELATIONS", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(70.dp))
                LinearProgressIndicator(
                    progress = { leader.relationWithPlayer / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape),
                    color = relationColor,
                    trackColor = Color(0xFF334155),
                )
                Text("${leader.relationWithPlayer}", color = relationColor, fontSize = 12.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 8.dp).width(24.dp))
            }
        }
    }
}

@Composable
fun BadgeIcon(icon: String, color: Color) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(color.copy(alpha = 0.2f), CircleShape)
            .border(1.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(icon, fontSize = 12.sp)
    }
}

@Composable
fun DiplomacyModal(territory: Territory, viewModel: GameViewModel, onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val leader = territory.leader

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .clickable(enabled = false) {}, // Prevent dismiss when clicking inside
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E293B),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                shadowElevation = 16.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("DIPLOMATIC ACTIONS", color = Color(0xFFFDE6D5), fontSize = 14.sp, fontWeight = FontWeight.Black)
                    Text("Target: ${territory.name} (${leader.name})", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    val actions = listOf(
                        DiplomacyActionDef(
                            name = "Send Envoy (Gift)",
                            cost = 500,
                            reqRelation = 0,
                            currentRelation = leader.relationWithPlayer,
                            icon = "🎁",
                            description = "+10 Relations",
                            isMet = true,
                            onExecute = {
                                viewModel.money -= 500
                                val newLeader = leader.copy(relationWithPlayer = (leader.relationWithPlayer + 10).coerceAtMost(100))
                                viewModel.updateTerritory(territory.copy(leader = newLeader))
                            }
                        ),
                        DiplomacyActionDef(
                            name = "Trade Agreement",
                            cost = 1000,
                            reqRelation = 50,
                            currentRelation = leader.relationWithPlayer,
                            icon = "📈",
                            description = "+100 💵/day income",
                            isMet = !leader.hasTradeAgreement,
                            onExecute = {
                                viewModel.money -= 1000
                                val newLeader = leader.copy(hasTradeAgreement = true)
                                viewModel.updateTerritory(territory.copy(leader = newLeader))
                            }
                        ),
                        DiplomacyActionDef(
                            name = "Non-Aggression Pact",
                            cost = 2000,
                            reqRelation = 70,
                            currentRelation = leader.relationWithPlayer,
                            icon = "🛡️",
                            description = "Prevents surprise attacks",
                            isMet = !leader.hasNonAggressionPact,
                            onExecute = {
                                viewModel.money -= 2000
                                val newLeader = leader.copy(hasNonAggressionPact = true)
                                viewModel.updateTerritory(territory.copy(leader = newLeader))
                            }
                        ),
                        DiplomacyActionDef(
                            name = "Military Alliance",
                            cost = 5000,
                            reqRelation = 90,
                            currentRelation = leader.relationWithPlayer,
                            icon = "🤝",
                            description = "+5% of their Power/day",
                            isMet = !leader.isAlly,
                            onExecute = {
                                viewModel.money -= 5000
                                val newLeader = leader.copy(isAlly = true)
                                viewModel.updateTerritory(territory.copy(leader = newLeader))
                            }
                        ),
                        DiplomacyActionDef(
                            name = "Declare War & Attack",
                            cost = 100,
                            reqRelation = 0,
                            currentRelation = 100, // No relation requirement
                            icon = "⚔️",
                            description = "Deploy 50% Power to attack",
                            isMet = true, // Always can attack if not allied
                            onExecute = {
                                if (viewModel.power > 100 && viewModel.homeTerritory != null) {
                                    val troopsToDeploy = (viewModel.power * 0.5f).toInt()
                                    viewModel.power -= troopsToDeploy
                                    
                                    val startPos = androidx.compose.ui.geometry.Offset(viewModel.homeTerritory!!.bounds.center.x, viewModel.homeTerritory!!.bounds.center.y)
                                    val targetPos = androidx.compose.ui.geometry.Offset(territory.bounds.center.x, territory.bounds.center.y)
                                    
                                    viewModel.activeAttacks.add(
                                        com.example.models.ActiveAttack(
                                            id = "ATK_${System.currentTimeMillis()}",
                                            targetTerritoryId = territory.id,
                                            startPos = startPos,
                                            targetPos = targetPos,
                                            troopsCommitted = troopsToDeploy
                                        )
                                    )
                                    
                                    val newLeader = leader.copy(relationWithPlayer = 0, hasTradeAgreement = false, hasNonAggressionPact = false)
                                    viewModel.updateTerritory(territory.copy(leader = newLeader))
                                }
                            }
                        )
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        actions.forEach { action ->
                            val canAfford = viewModel.money >= action.cost
                            val meetsRelation = action.currentRelation >= action.reqRelation
                            val canExecute = canAfford && meetsRelation && action.isMet

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0F172A),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (canExecute) Color(0xFF4CAF50) else Color(0xFF334155))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Text(action.icon, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(action.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text(action.description, color = Color(0xFF94A3B8), fontSize = 10.sp)
                                            if (!action.isMet) {
                                                Text("Already active", color = Color(0xFF4CAF50), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            } else if (!meetsRelation) {
                                                Text("Requires ${action.reqRelation} Relations", color = Color(0xFFEF4444), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    
                                    Button(
                                        onClick = {
                                            if (canExecute) {
                                                action.onExecute()
                                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                                view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                            }
                                        },
                                        enabled = canExecute,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB), contentColor = Color.White),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Text("${action.cost} 💵", fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                    ) {
                        Text("CLOSE")
                    }
                }
            }
        }
    }
}

data class DiplomacyActionDef(
    val name: String,
    val cost: Int,
    val reqRelation: Int,
    val currentRelation: Int,
    val icon: String,
    val description: String,
    val isMet: Boolean,
    val onExecute: () -> Unit
)
