package com.example.models

import androidx.compose.ui.geometry.Offset

data class ActiveAttack(
    val id: String,
    val targetTerritoryId: String,
    val startPos: Offset,
    val targetPos: Offset,
    val troopsCommitted: Int, // The power deployed
    var progressSeconds: Float = 0f,
    val totalSeconds: Float = 15f // 15 seconds real-time travel
)
