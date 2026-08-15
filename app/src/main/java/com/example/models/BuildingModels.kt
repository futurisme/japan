package com.example.models

import androidx.compose.ui.graphics.Color

enum class BuildingCategory(val displayName: String, val icon: String, val accentColor: Color) {
    MILITARY("Military", "⚔️", Color(0xFFFF5722)),
    ECONOMIC("Economic", "💼", Color(0xFF4CAF50)),
    SOCIAL("Social", "🏛️", Color(0xFF3B82F6))
}

data class BuildingType(
    val id: String,
    val name: String,
    val category: BuildingCategory,
    val icon: String,
    val description: String,
    val baseCostMoney: Int,
    val baseCostPower: Int,
    val incomeBonus: Int = 0,
    val powerBonus: Int = 0,
    val influenceBonus: Int = 0,
    val buildTimeSeconds: Int = 5
)

data class ActiveConstruction(
    val id: String = java.util.UUID.randomUUID().toString(),
    val buildingType: BuildingType,
    val territoryId: String,
    val territoryName: String,
    val quantity: Int,
    var progressSeconds: Float = 0f,
    val totalSeconds: Float
)

object BuildingRegistry {
    val militaryBuildings = listOf(
        BuildingType(
            id = "barracks",
            name = "Barracks",
            category = BuildingCategory.MILITARY,
            icon = "🎖️",
            description = "Train ground infantry forces and improve garrison readiness.",
            baseCostMoney = 1000,
            baseCostPower = 200,
            powerBonus = 15,
            buildTimeSeconds = 4
        ),
        BuildingType(
            id = "apc_depot",
            name = "APC Depot",
            category = BuildingCategory.MILITARY,
            icon = "🚛",
            description = "Armored Personnel Carrier motor pool for rapid tactical deployment.",
            baseCostMoney = 2500,
            baseCostPower = 500,
            powerBonus = 40,
            buildTimeSeconds = 6
        ),
        BuildingType(
            id = "tank_base",
            name = "Tank Base",
            category = BuildingCategory.MILITARY,
            icon = "🛡️",
            description = "Heavy armored division fortress equipped with MBTs.",
            baseCostMoney = 6000,
            baseCostPower = 1200,
            powerBonus = 100,
            buildTimeSeconds = 10
        ),
        BuildingType(
            id = "artillery_base",
            name = "Artillery Base",
            category = BuildingCategory.MILITARY,
            icon = "🎯",
            description = "Long-range precision missile and howitzer bombardment complex.",
            baseCostMoney = 8500,
            baseCostPower = 1800,
            powerBonus = 150,
            buildTimeSeconds = 12
        ),
        BuildingType(
            id = "military_airport",
            name = "Military Airport",
            category = BuildingCategory.MILITARY,
            icon = "✈️",
            description = "Strategic air superiority airbase housing strike jet squadrons.",
            baseCostMoney = 15000,
            baseCostPower = 3000,
            powerBonus = 280,
            buildTimeSeconds = 16
        ),
        BuildingType(
            id = "warship_yard",
            name = "Warship Yard",
            category = BuildingCategory.MILITARY,
            icon = "⚓",
            description = "Deep-water naval dockyard constructing destroyers and coastal patrol ships.",
            baseCostMoney = 22000,
            baseCostPower = 4500,
            powerBonus = 450,
            buildTimeSeconds = 20
        )
    )

    val economicBuildings = listOf(
        BuildingType(
            id = "grocery_store",
            name = "Grocery Store",
            category = BuildingCategory.ECONOMIC,
            icon = "🛒",
            description = "Neighborhood retail store supplying daily essentials to citizens.",
            baseCostMoney = 500,
            baseCostPower = 50,
            incomeBonus = 25,
            buildTimeSeconds = 3
        ),
        BuildingType(
            id = "market",
            name = "Market",
            category = BuildingCategory.ECONOMIC,
            icon = "🏪",
            description = "Central commercial market hub boosting trade revenues.",
            baseCostMoney = 1200,
            baseCostPower = 100,
            incomeBonus = 65,
            buildTimeSeconds = 4
        ),
        BuildingType(
            id = "office",
            name = "Office",
            category = BuildingCategory.ECONOMIC,
            icon = "🏢",
            description = "Modern corporate headquarters driving financial services.",
            baseCostMoney = 3500,
            baseCostPower = 200,
            incomeBonus = 160,
            buildTimeSeconds = 6
        ),
        BuildingType(
            id = "factory",
            name = "Factory",
            category = BuildingCategory.ECONOMIC,
            icon = "🏭",
            description = "Industrial manufacturing plant processing raw materials into high-value goods.",
            baseCostMoney = 7500,
            baseCostPower = 500,
            incomeBonus = 350,
            buildTimeSeconds = 9
        ),
        BuildingType(
            id = "gold_mine",
            name = "Gold Mine",
            category = BuildingCategory.ECONOMIC,
            icon = "🪙",
            description = "Precious gold ore extraction facility yielding substantial treasury revenues.",
            baseCostMoney = 12000,
            baseCostPower = 800,
            incomeBonus = 600,
            buildTimeSeconds = 12
        ),
        BuildingType(
            id = "uranium_mine",
            name = "Uranium Mine",
            category = BuildingCategory.ECONOMIC,
            icon = "☢️",
            description = "Ultra-rare nuclear material mine generating immense strategic wealth.",
            baseCostMoney = 25000,
            baseCostPower = 2000,
            incomeBonus = 1200,
            buildTimeSeconds = 18
        ),
        BuildingType(
            id = "iron_mine",
            name = "Iron Mine",
            category = BuildingCategory.ECONOMIC,
            icon = "⚙️",
            description = "Heavy metal quarry supplying industrial metal and military production.",
            baseCostMoney = 4000,
            baseCostPower = 300,
            incomeBonus = 180,
            powerBonus = 20,
            buildTimeSeconds = 7
        ),
        BuildingType(
            id = "stone_mine",
            name = "Stone Mine",
            category = BuildingCategory.ECONOMIC,
            icon = "🪨",
            description = "Masonry and aggregate stone quarry for fortification construction.",
            baseCostMoney = 2800,
            baseCostPower = 150,
            incomeBonus = 120,
            buildTimeSeconds = 5
        ),
        BuildingType(
            id = "wood_mine",
            name = "Wood Mine",
            category = BuildingCategory.ECONOMIC,
            icon = "🪵",
            description = "Sustainable timber logging mill providing construction lumber.",
            baseCostMoney = 2000,
            baseCostPower = 100,
            incomeBonus = 90,
            buildTimeSeconds = 4
        ),
        BuildingType(
            id = "oil_mine",
            name = "Oil Mine",
            category = BuildingCategory.ECONOMIC,
            icon = "🛢️",
            description = "Crude petroleum drilling rig yielding high commercial export profits.",
            baseCostMoney = 18000,
            baseCostPower = 1200,
            incomeBonus = 850,
            buildTimeSeconds = 15
        )
    )

    val socialBuildings = listOf(
        BuildingType(
            id = "housing",
            name = "Housing",
            category = BuildingCategory.SOCIAL,
            icon = "🏡",
            description = "Single-family residential neighborhood expanding local population.",
            baseCostMoney = 800,
            baseCostPower = 50,
            incomeBonus = 20,
            influenceBonus = 15,
            buildTimeSeconds = 3
        ),
        BuildingType(
            id = "apartments",
            name = "Apartments",
            category = BuildingCategory.SOCIAL,
            icon = "🏢",
            description = "High-density urban housing complex providing shelter to urban workers.",
            baseCostMoney = 2400,
            baseCostPower = 120,
            incomeBonus = 70,
            influenceBonus = 40,
            buildTimeSeconds = 5
        ),
        BuildingType(
            id = "mansions",
            name = "Mansions",
            category = BuildingCategory.SOCIAL,
            icon = "🏰",
            description = "Luxury estates attracting wealthy dignitaries and elite leaders.",
            baseCostMoney = 9000,
            baseCostPower = 400,
            incomeBonus = 250,
            influenceBonus = 110,
            buildTimeSeconds = 10
        ),
        BuildingType(
            id = "community_parks",
            name = "Community Parks",
            category = BuildingCategory.SOCIAL,
            icon = "🌳",
            description = "Public botanical gardens raising public morale and regional stability.",
            baseCostMoney = 3500,
            baseCostPower = 100,
            incomeBonus = 40,
            influenceBonus = 75,
            buildTimeSeconds = 6
        )
    )

    val allBuildings = militaryBuildings + economicBuildings + socialBuildings

    fun getBuildingsByCategory(category: BuildingCategory): List<BuildingType> {
        return when (category) {
            BuildingCategory.MILITARY -> militaryBuildings
            BuildingCategory.ECONOMIC -> economicBuildings
            BuildingCategory.SOCIAL -> socialBuildings
        }
    }
}
