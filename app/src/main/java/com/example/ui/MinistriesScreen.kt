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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.GameViewModel
import com.example.models.Character
import com.example.models.MinistryRole

@Composable
fun MinistriesScreen(viewModel: GameViewModel) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    var selectedRoleToAppoint by remember { mutableStateOf<MinistryRole?>(null) }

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
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                        Text("MINISTRIES & CABINET", color = Color(0xFFFDE6D5), fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Text("Appoint officials to gain national bonuses", color = Color(0xFFCD9C74), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF8A6B53).copy(alpha = 0.5f))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(MinistryRole.entries.filter { it != MinistryRole.NONE }) { role ->
                    val minister = viewModel.characters.find { it.currentRole == role }
                    MinistryCard(
                        role = role,
                        minister = minister,
                        onAppoint = { selectedRoleToAppoint = role },
                        onDismiss = { viewModel.dismissMinister(role) }
                    )
                }
            }
        }
    }

    selectedRoleToAppoint?.let { role ->
        AppointmentModal(
            role = role,
            candidates = viewModel.characters.filter { it.currentRole == MinistryRole.NONE }.sortedByDescending { it.skillEconomy + it.skillDiplomacy + it.skillMilitary },
            onAppoint = { character ->
                viewModel.appointMinister(character, role)
                selectedRoleToAppoint = null
            },
            onDismiss = { selectedRoleToAppoint = null }
        )
    }
}

@Composable
fun MinistryCard(role: MinistryRole, minister: Character?, onAppoint: () -> Unit, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(role.title.uppercase(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
            
            Row(modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)) {
                if (role.moneyBonus != 0) Text(if (role.moneyBonus > 0) "+${role.moneyBonus} 💵 " else "${role.moneyBonus} 💵 ", color = if (role.moneyBonus > 0) Color(0xFF4CAF50) else Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                if (role.powerBonus != 0) Text(if (role.powerBonus > 0) "+${role.powerBonus} ⚔️ " else "${role.powerBonus} ⚔️ ", color = if (role.powerBonus > 0) Color(0xFFEF4444) else Color(0xFF4CAF50), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                if (role.influenceBonus != 0) Text(if (role.influenceBonus > 0) "+${role.influenceBonus} 🤝 " else "${role.influenceBonus} 🤝 ", color = if (role.influenceBonus > 0) Color(0xFF2196F3) else Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            if (minister != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(minister.name, color = Color(0xFFFFD700), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${minister.romanization} • Age: ${minister.age} • From: ${minister.region}", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        Text("MIL: ${minister.skillMilitary} | ECO: ${minister.skillEconomy} | DIP: ${minister.skillDiplomacy}", color = Color(0xFFCD9C74), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("DISMISS", fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            } else {
                Button(
                    onClick = onAppoint,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Text("APPOINT MINISTER", fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun AppointmentModal(role: MinistryRole, candidates: List<Character>, onAppoint: (Character) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)).clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.85f).clickable(enabled = false) {},
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E293B),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("APPOINT ${role.title.uppercase()}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(candidates, key = { it.id }) { candidate ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onAppoint(candidate) },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(candidate.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text(candidate.romanization, color = Color(0xFF94A3B8), fontSize = 10.sp)
                                        Text("From: ${candidate.region}", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("MIL: ${candidate.skillMilitary}", color = Color(0xFFEF4444), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("ECO: ${candidate.skillEconomy}", color = Color(0xFF4CAF50), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("DIP: ${candidate.skillDiplomacy}", color = Color(0xFF2196F3), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))) {
                        Text("CANCEL")
                    }
                }
            }
        }
    }
}
