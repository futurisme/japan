package com.example

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.models.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import androidx.compose.ui.geometry.Offset

val Context.dataStore by preferencesDataStore(name = "game_autosave")

// Data Transfer Objects for Serialization
data class CoreSaveState(
    val money: Int,
    val power: Int,
    val influence: Int,
    val researchPoints: Int,
    val day: Int,
    val militaryPostureName: String,
    val homeTerritoryId: String?,
    val militaryUnits: Map<String, Int>,
    val territoryBuildings: Map<String, Map<String, Int>>
)

data class TerritorySaveState(
    val id: String,
    val isControlled: Boolean,
    val leaderName: String,
    val leaderPersonality: String,
    val leaderRelation: Int,
    val leaderTrade: Boolean,
    val leaderPact: Boolean,
    val leaderAlly: Boolean
)

data class ActiveConstructionSaveState(
    val id: String,
    val buildingTypeId: String,
    val territoryId: String,
    val territoryName: String,
    val quantity: Int,
    val progressSeconds: Float
)

data class OffsetSaveState(val x: Float, val y: Float)

data class ActiveAttackSaveState(
    val id: String,
    val targetTerritoryId: String,
    val startPos: OffsetSaveState,
    val targetPos: OffsetSaveState,
    val troopsCommitted: Int,
    val progressSeconds: Float,
    val totalSeconds: Float
)

class AutosaveManager(private val context: Context, private val viewModel: GameViewModel) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // Keys
    private val PREF_CORE = stringPreferencesKey("core")
    private val PREF_TERRITORIES = stringPreferencesKey("territories")
    private val PREF_CHARACTERS = stringPreferencesKey("characters")
    private val PREF_TECH = stringPreferencesKey("tech")
    private val PREF_WARS = stringPreferencesKey("wars")
    private val PREF_CONSTRUCTION = stringPreferencesKey("construction")

    // Adapters
    private val coreAdapter = moshi.adapter(CoreSaveState::class.java)
    private val territoriesAdapter = moshi.adapter<List<TerritorySaveState>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, TerritorySaveState::class.java)
    )
    private val charactersAdapter = moshi.adapter<List<Character>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, Character::class.java)
    )
    private val techAdapter = moshi.adapter<List<TechNode>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, TechNode::class.java)
    )
    private val warsAdapter = moshi.adapter<List<ActiveAttackSaveState>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, ActiveAttackSaveState::class.java)
    )
    private val constructionAdapter = moshi.adapter<List<ActiveConstructionSaveState>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, ActiveConstructionSaveState::class.java)
    )

    private var tickCount = 0

    // Called every game tick (approx 1 second real-time)
    fun tickGradualSave() {
        // Smart incremental saving based on a rotating priority sequence
        // This spreads the I/O workload to ensure zero UI latency
        when (tickCount % 6) {
            0 -> saveCoreState()
            1 -> saveTerritories()
            2 -> saveCharacters()
            3 -> saveTech()
            4 -> saveWars()
            5 -> saveConstruction()
        }
        tickCount++
    }

    // Called on exit/pause
    fun forceFullSaveSync() {
        runBlocking(Dispatchers.IO) {
            saveCoreStateSync()
            saveTerritoriesSync()
            saveCharactersSync()
            saveTechSync()
            saveWarsSync()
            saveConstructionSync()
        }
    }

    suspend fun loadGame() {
        try {
            val prefs = context.dataStore.data.first()
            
            // Load Core
                prefs[PREF_CORE]?.let { json ->
                    val core = coreAdapter.fromJson(json)
                    if (core != null) {
                        viewModel.money = core.money
                        viewModel.power = core.power
                        viewModel.influence = core.influence
                        viewModel.researchPoints = core.researchPoints
                        viewModel.day = core.day
                        viewModel.militaryPosture = MilitaryPosture.entries.find { it.name == core.militaryPostureName } ?: MilitaryPosture.NEUTRAL
                        
                        viewModel.militaryUnits.clear()
                        viewModel.militaryUnits.putAll(core.militaryUnits)
                        
                        viewModel.territoryBuildings.clear()
                        core.territoryBuildings.forEach { (k, v) -> 
                            viewModel.territoryBuildings[k] = v.toMutableMap() 
                        }
                        
                        if (core.homeTerritoryId != null) {
                            val home = viewModel.territories.find { it.id == core.homeTerritoryId }
                            if (home != null) {
                                viewModel.homeTerritory = home
                            }
                        }
                    }
                }
                
                // Load Territories
                prefs[PREF_TERRITORIES]?.let { json ->
                    val savedTerrs = territoriesAdapter.fromJson(json)
                    if (savedTerrs != null) {
                        savedTerrs.forEach { savedTerr ->
                            val idx = viewModel.territories.indexOfFirst { it.id == savedTerr.id }
                            if (idx != -1) {
                                val t = viewModel.territories[idx]
                                viewModel.territories[idx] = t.copy(
                                    isControlled = savedTerr.isControlled,
                                    leader = t.leader.copy(
                                        name = savedTerr.leaderName,
                                        personality = PersonalityType.entries.find { it.name == savedTerr.leaderPersonality } ?: PersonalityType.DEFENSIVE,
                                        relationWithPlayer = savedTerr.leaderRelation,
                                        hasTradeAgreement = savedTerr.leaderTrade,
                                        hasNonAggressionPact = savedTerr.leaderPact,
                                        isAlly = savedTerr.leaderAlly
                                    )
                                )
                            }
                        }
                    }
                }

                // Load Characters
                prefs[PREF_CHARACTERS]?.let { json ->
                    val chars = charactersAdapter.fromJson(json)
                    if (chars != null && chars.isNotEmpty()) {
                        viewModel.characters.clear()
                        viewModel.characters.addAll(chars)
                    }
                }

                // Load Tech
                prefs[PREF_TECH]?.let { json ->
                    val tech = techAdapter.fromJson(json)
                    if (tech != null && tech.isNotEmpty()) {
                        viewModel.techNodes.clear()
                        viewModel.techNodes.addAll(tech)
                    }
                }

                // Load Wars
                prefs[PREF_WARS]?.let { json ->
                    val wars = warsAdapter.fromJson(json)
                    if (wars != null) {
                        viewModel.activeAttacks.clear()
                        viewModel.activeAttacks.addAll(wars.map { w ->
                            ActiveAttack(
                                id = w.id,
                                targetTerritoryId = w.targetTerritoryId,
                                startPos = Offset(w.startPos.x, w.startPos.y),
                                targetPos = Offset(w.targetPos.x, w.targetPos.y),
                                troopsCommitted = w.troopsCommitted,
                                progressSeconds = w.progressSeconds,
                                totalSeconds = w.totalSeconds
                            )
                        })
                    }
                }

                // Load Construction
                prefs[PREF_CONSTRUCTION]?.let { json ->
                    val constr = constructionAdapter.fromJson(json)
                    if (constr != null) {
                        viewModel.constructionQueue.clear()
                        viewModel.constructionQueue.addAll(constr.mapNotNull { c ->
                            val type = BuildingRegistry.allBuildings.find { it.id == c.buildingTypeId }
                            if (type != null) {
                                ActiveConstruction(
                                    id = c.id,
                                    buildingType = type,
                                    territoryId = c.territoryId,
                                    territoryName = c.territoryName,
                                    quantity = c.quantity,
                                    progressSeconds = c.progressSeconds,
                                    totalSeconds = (type.buildTimeSeconds * c.quantity).toFloat()
                                )
                            } else null
                        })
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
    }

    private fun saveCoreState() = scope.launch { saveCoreStateSync() }
    private suspend fun saveCoreStateSync() {
        val state = CoreSaveState(
            money = viewModel.money,
            power = viewModel.power,
            influence = viewModel.influence,
            researchPoints = viewModel.researchPoints,
            day = viewModel.day,
            militaryPostureName = viewModel.militaryPosture.name,
            homeTerritoryId = viewModel.homeTerritory?.id,
            militaryUnits = viewModel.militaryUnits.toMap(),
            territoryBuildings = viewModel.territoryBuildings.toMap()
        )
        val json = coreAdapter.toJson(state)
        context.dataStore.edit { it[PREF_CORE] = json }
    }

    private fun saveTerritories() = scope.launch { saveTerritoriesSync() }
    private suspend fun saveTerritoriesSync() {
        val state = viewModel.territories.map { t ->
            TerritorySaveState(
                id = t.id,
                isControlled = t.isControlled,
                leaderName = t.leader.name,
                leaderPersonality = t.leader.personality.name,
                leaderRelation = t.leader.relationWithPlayer,
                leaderTrade = t.leader.hasTradeAgreement,
                leaderPact = t.leader.hasNonAggressionPact,
                leaderAlly = t.leader.isAlly
            )
        }
        val json = territoriesAdapter.toJson(state)
        context.dataStore.edit { it[PREF_TERRITORIES] = json }
    }

    private fun saveCharacters() = scope.launch { saveCharactersSync() }
    private suspend fun saveCharactersSync() {
        val json = charactersAdapter.toJson(viewModel.characters.toList())
        context.dataStore.edit { it[PREF_CHARACTERS] = json }
    }

    private fun saveTech() = scope.launch { saveTechSync() }
    private suspend fun saveTechSync() {
        val json = techAdapter.toJson(viewModel.techNodes.toList())
        context.dataStore.edit { it[PREF_TECH] = json }
    }

    private fun saveWars() = scope.launch { saveWarsSync() }
    private suspend fun saveWarsSync() {
        val state = viewModel.activeAttacks.map { w ->
            ActiveAttackSaveState(
                id = w.id,
                targetTerritoryId = w.targetTerritoryId,
                startPos = OffsetSaveState(w.startPos.x, w.startPos.y),
                targetPos = OffsetSaveState(w.targetPos.x, w.targetPos.y),
                troopsCommitted = w.troopsCommitted,
                progressSeconds = w.progressSeconds,
                totalSeconds = w.totalSeconds
            )
        }
        val json = warsAdapter.toJson(state)
        context.dataStore.edit { it[PREF_WARS] = json }
    }

    private fun saveConstruction() = scope.launch { saveConstructionSync() }
    private suspend fun saveConstructionSync() {
        val state = viewModel.constructionQueue.map { c ->
            ActiveConstructionSaveState(
                id = c.id,
                buildingTypeId = c.buildingType.id,
                territoryId = c.territoryId,
                territoryName = c.territoryName,
                quantity = c.quantity,
                progressSeconds = c.progressSeconds
            )
        }
        val json = constructionAdapter.toJson(state)
        context.dataStore.edit { it[PREF_CONSTRUCTION] = json }
    }
}
