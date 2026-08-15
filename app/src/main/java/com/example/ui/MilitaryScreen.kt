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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GameViewModel
import com.example.models.MilitaryPosture
import com.example.models.MilitaryRegistry
import com.example.models.MilitaryUnitType

@Composable
fun MilitaryScreen(viewModel: GameViewModel) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    var baseUnitPower = 0
    var totalUnitCost = 0
    viewModel.militaryUnits.forEach { (unitId, count) ->
        val unit = MilitaryRegistry.units.find { it.id == unitId }
        if (unit != null) {
            baseUnitPower += unit.yieldPower * count
            totalUnitCost += (unit.yieldPower * viewModel.militaryPosture.costMult).toInt() * count
        }
    }
    
    val totalEffectivePower = (baseUnitPower * viewModel.militaryPosture.powerMult).toInt()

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
                                text = "MILITARY COMMAND",
                                color = Color(0xFFFDE6D5),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Train units & set strategic readiness posture",
                                color = Color(0xFFCD9C74),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF8A6B53).copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(16.dp))

            // Posture & Stats Overview
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // Posture Selector
                Text("STRATEGIC POSTURE (DEFCON)", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(8.dp))
                
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E293B),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                        MilitaryPosture.entries.forEach { posture ->
                            val isSelected = viewModel.militaryPosture == posture
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) posture.color.copy(alpha = 0.25f) else Color.Transparent)
                                    .border(if (isSelected) 1.dp else 0.dp, if (isSelected) posture.color else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.militaryPosture = posture
                                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                    }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(posture.icon, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = posture.title,
                                        color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Stats Summary
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFF5722).copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5722).copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("UNIT POWER PROJECTION", color = Color(0xFFFF5722), fontSize = 10.sp, fontWeight = FontWeight.Black)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("+$totalEffectivePower", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                                Text(" ⚡/day", color = Color(0xFFCBD5E1), fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEF4444).copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("MILITARY UPKEEP COST", color = Color(0xFFEF4444), fontSize = 10.sp, fontWeight = FontWeight.Black)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("-$totalUnitCost", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                                Text(" 💵/day", color = Color(0xFFCBD5E1), fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                text = "UNIT RECRUITMENT",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(MilitaryRegistry.units, key = { it.id }) { unit ->
                    val count = viewModel.militaryUnits[unit.id] ?: 0
                    MilitaryUnitCard(unit, count, viewModel)
                }
            }
        }
    }
}

@Composable
fun MilitaryUnitCard(unit: MilitaryUnitType, count: Int, viewModel: GameViewModel) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF334155)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(unit.icon, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(unit.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text(unit.description, color = Color(0xFF94A3B8), fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFF5722).copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5722))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Active", color = Color(0xFFFF5722), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("$count", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFF334155))
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Recruit Cost: ${unit.costMoney} 💵", color = Color(0xFF4CAF50), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Base Yield: +${unit.yieldPower} ⚡/day", color = Color(0xFFFF5722), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (count > 0) {
                                viewModel.militaryUnits[unit.id] = count - 1
                                // Refund some money
                                viewModel.money += (unit.costMoney * 0.5f).toInt()
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            }
                        },
                        enabled = count > 0,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = Color.White),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("DISBAND", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    val canAfford = viewModel.money >= unit.costMoney
                    Button(
                        onClick = {
                            if (canAfford) {
                                viewModel.money -= unit.costMoney
                                viewModel.militaryUnits[unit.id] = count + 1
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                            }
                        },
                        enabled = canAfford,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (canAfford) Color(0xFFFF5722) else Color(0xFF475569), contentColor = Color.White),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("RECRUIT", fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
