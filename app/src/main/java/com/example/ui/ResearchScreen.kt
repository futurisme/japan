package com.example.ui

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
import com.example.GameViewModel
import com.example.models.TechCategory
import com.example.models.TechNode

@Composable
fun ResearchScreen(viewModel: GameViewModel) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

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
                            Text("TECHNOLOGY", color = Color(0xFFFDE6D5), fontSize = 17.sp, fontWeight = FontWeight.Black)
                            Text("Unlock upgrades using Research Points", color = Color(0xFFCD9C74), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Surface(
                        color = Color(0xFF0F172A),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🔬", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${viewModel.researchPoints}", color = Color(0xFF3B82F6), fontSize = 14.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF8A6B53).copy(alpha = 0.5f))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TechCategory.entries.forEach { category ->
                    item {
                        Text(category.name.uppercase() + " TECH TREE", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    val categoryNodes = viewModel.techNodes.filter { it.category == category }
                    items(categoryNodes) { node ->
                        TechNodeCard(node, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun TechNodeCard(node: TechNode, viewModel: GameViewModel) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    val isUnlocked = node.isUnlocked
    val dependenciesMet = node.dependencies.isEmpty() || node.dependencies.all { depId ->
        viewModel.techNodes.find { it.id == depId }?.isUnlocked == true
    }
    val canAfford = viewModel.researchPoints >= node.costResearch
    val canUnlock = !isUnlocked && dependenciesMet && canAfford

    val borderColor = when {
        isUnlocked -> Color(0xFF4CAF50)
        canUnlock -> Color(0xFF3B82F6)
        else -> Color(0xFF334155)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (isUnlocked) Color(0xFF0F172A) else Color(0xFF1E293B)),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(node.name, color = if (isUnlocked) Color(0xFF4CAF50) else Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(node.description, color = Color(0xFF94A3B8), fontSize = 11.sp)
                if (!dependenciesMet) {
                    Text("Missing Dependencies", color = Color(0xFFEF4444), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (isUnlocked) {
                Text("UNLOCKED", color = Color(0xFF4CAF50), fontSize = 12.sp, fontWeight = FontWeight.Black)
            } else {
                Button(
                    onClick = {
                        if (canUnlock) {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                            viewModel.researchPoints -= node.costResearch
                            val idx = viewModel.techNodes.indexOf(node)
                            if (idx != -1) {
                                viewModel.techNodes[idx] = node.copy(isUnlocked = true)
                            }
                        }
                    },
                    enabled = canUnlock,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("${node.costResearch} 🔬", fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
