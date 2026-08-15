package com.example.models

import androidx.compose.ui.graphics.Color

enum class MilitaryPosture(val title: String, val powerMult: Float, val costMult: Float, val color: Color, val icon: String) {
    DEFENSIVE("Defensive Posture", 0.7f, 0.4f, Color(0xFF3B82F6), "🛡️"),
    NEUTRAL("Neutral Readiness", 1.0f, 1.0f, Color(0xFF94A3B8), "⚖️"),
    AGGRESSIVE("Aggressive Stance", 1.5f, 2.0f, Color(0xFFFF5722), "⚔️")
}

data class MilitaryUnitType(
    val id: String,
    val name: String,
    val icon: String,
    val description: String,
    val costMoney: Int,
    val yieldPower: Int
)

object MilitaryRegistry {
    val units = listOf(
        MilitaryUnitType(
            id = "infantry", 
            name = "Motorized Infantry", 
            icon = "🪖", 
            description = "Standard ground forces equipped with modern assault rifles and ATGMs.", 
            costMoney = 500, 
            yieldPower = 15
        ),
        MilitaryUnitType(
            id = "armor", 
            name = "Armored Brigade", 
            icon = "🚜", 
            description = "Main battle tanks (MBTs) providing frontline breakthrough capabilities.", 
            costMoney = 2500, 
            yieldPower = 80
        ),
        MilitaryUnitType(
            id = "artillery", 
            name = "Artillery Battery", 
            icon = "🎯", 
            description = "Self-propelled howitzers and MLRS systems for heavy indirect bombardment.", 
            costMoney = 5000, 
            yieldPower = 180
        ),
        MilitaryUnitType(
            id = "airforce", 
            name = "Fighter Squadron", 
            icon = "✈️", 
            description = "Multirole strike fighters establishing air superiority and close air support.", 
            costMoney = 12000, 
            yieldPower = 450
        ),
        MilitaryUnitType(
            id = "navy", 
            name = "Strike Fleet", 
            icon = "⚓", 
            description = "Guided missile destroyers and submarines for coastal power projection.", 
            costMoney = 25000, 
            yieldPower = 1000
        )
    )
}
