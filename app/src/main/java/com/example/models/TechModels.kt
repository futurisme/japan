package com.example.models

enum class TechCategory { MILITARY, ECONOMY, DIPLOMACY }

data class TechNode(
    val id: String,
    val name: String,
    val category: TechCategory,
    val costResearch: Int,
    val description: String,
    val dependencies: List<String> = emptyList(),
    var isUnlocked: Boolean = false
)

object TechTree {
    val nodes = listOf(
        TechNode("T_ECO_1", "Basic Taxation", TechCategory.ECONOMY, 100, "+10% Money Income"),
        TechNode("T_ECO_2", "Industrialization", TechCategory.ECONOMY, 300, "+20% Money Income", listOf("T_ECO_1")),
        TechNode("T_ECO_3", "Advanced Logistics", TechCategory.ECONOMY, 600, "+30% Money Income", listOf("T_ECO_2")),
        
        TechNode("T_MIL_1", "Standardized Weapons", TechCategory.MILITARY, 150, "+10% Power Output"),
        TechNode("T_MIL_2", "Combined Arms", TechCategory.MILITARY, 400, "+20% Power Output", listOf("T_MIL_1")),
        TechNode("T_MIL_3", "Modern Warfare", TechCategory.MILITARY, 800, "+30% Power Output", listOf("T_MIL_2")),
        
        TechNode("T_DIP_1", "Foreign Embassies", TechCategory.DIPLOMACY, 200, "+10% Influence Gain"),
        TechNode("T_DIP_2", "Global Intelligence", TechCategory.DIPLOMACY, 500, "+20% Influence Gain", listOf("T_DIP_1"))
    )
}
