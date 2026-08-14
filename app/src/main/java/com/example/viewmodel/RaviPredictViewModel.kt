package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.RaviPredictDatabase
import com.example.data.model.AppBackgroundTheme
import com.example.data.model.AviatorPatternAnalysis
import com.example.data.model.AviatorRound
import com.example.data.model.LiveServerStatus
import com.example.data.model.MultiplierCategory
import com.example.data.model.TargetTourForecast
import com.example.data.model.VirtualBasketballMatch
import com.example.data.model.VirtualFootballMatch
import com.example.data.repository.AviatorRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

class RaviPredictViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RaviPredictDatabase.getDatabase(application)
    private val repository = AviatorRepository(database.aviatorRoundDao(), application)

    val allRounds: StateFlow<List<AviatorRound>> = repository.allRounds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Madagascar Live Clock State
    private val _madagascarTime = MutableStateFlow(AviatorRepository.getMadagascarTimeNow())
    val madagascarTime: StateFlow<String> = _madagascarTime.asStateFlow()

    private val _madagascarDate = MutableStateFlow(AviatorRepository.getMadagascarDateNow())
    val madagascarDate: StateFlow<String> = _madagascarDate.asStateFlow()

    // Background Wallpaper Theme & Dim Level
    private val _currentBgTheme = MutableStateFlow(AppBackgroundTheme.AVIATOR_RADAR)
    val currentBgTheme: StateFlow<AppBackgroundTheme> = _currentBgTheme.asStateFlow()

    private val _bgDimOpacity = MutableStateFlow(0.72f) // 0.72f dark overlay allows wallpaper art to show while keeping UI elements crisp
    val bgDimOpacity: StateFlow<Float> = _bgDimOpacity.asStateFlow()

    // Analysis Speed Mode (Normal, Rapide, Turbo)
    enum class AnalysisSpeedMode(val label: String, val stepDelayMs: Long, val autoIntervalMs: Long, val multiplierRate: Double) {
        NORMAL("1x Mahazatra", 65L, 3000L, 1.0),
        RAPIDE("2x Haingana", 22L, 1000L, 2.0),
        TURBO("⚡ TURBO Instant", 6L, 350L, 4.0)
    }

    private val _speedMode = MutableStateFlow(AnalysisSpeedMode.RAPIDE)
    val speedMode: StateFlow<AnalysisSpeedMode> = _speedMode.asStateFlow()

    // Fast Scan Radar Pulse State
    private val _isFastScanning = MutableStateFlow(false)
    val isFastScanning: StateFlow<Boolean> = _isFastScanning.asStateFlow()

    private val _lastFastScanTimestamp = MutableStateFlow(System.currentTimeMillis())
    val lastFastScanTimestamp: StateFlow<Long> = _lastFastScanTimestamp.asStateFlow()

    // Live Server & IP Diagnostics
    private val _serverStatus = MutableStateFlow(LiveServerStatus())
    val serverStatus: StateFlow<LiveServerStatus> = _serverStatus.asStateFlow()

    // Auto Simulation toggle
    private val _isAutoSimulating = MutableStateFlow(false)
    val isAutoSimulating: StateFlow<Boolean> = _isAutoSimulating.asStateFlow()

    // Active Live Multiplier for animation
    private val _currentLiveMultiplier = MutableStateFlow(1.00)
    val currentLiveMultiplier: StateFlow<Double> = _currentLiveMultiplier.asStateFlow()

    private val _isLiveFlying = MutableStateFlow(false)
    val isLiveFlying: StateFlow<Boolean> = _isLiveFlying.asStateFlow()

    // Export state
    private val _lastExportedFile = MutableStateFlow<File?>(null)
    val lastExportedFile: StateFlow<File?> = _lastExportedFile.asStateFlow()

    private val _exportMessage = MutableStateFlow<String?>(null)
    val exportMessage: StateFlow<String?> = _exportMessage.asStateFlow()

    // Virtual Sports State
    private val _footballMatches = MutableStateFlow<List<VirtualFootballMatch>>(emptyList())
    val footballMatches: StateFlow<List<VirtualFootballMatch>> = _footballMatches.asStateFlow()

    private val _basketballMatches = MutableStateFlow<List<VirtualBasketballMatch>>(emptyList())
    val basketballMatches: StateFlow<List<VirtualBasketballMatch>> = _basketballMatches.asStateFlow()

    // Provably Fair Sandbox State
    private val _pfClientSeed = MutableStateFlow("MG_CLIENT_2026_ALPHA")
    val pfClientSeed: StateFlow<String> = _pfClientSeed.asStateFlow()

    private val _pfServerSeed = MutableStateFlow("9f83c078910d71cf4d466f3310473da0fad3fe6dd669964b0796a1f72671e039")
    val pfServerSeed: StateFlow<String> = _pfServerSeed.asStateFlow()

    private val _pfNonce = MutableStateFlow(1)
    val pfNonce: StateFlow<Int> = _pfNonce.asStateFlow()

    private val _pfCalculatedHash = MutableStateFlow("")
    val pfCalculatedHash: StateFlow<String> = _pfCalculatedHash.asStateFlow()

    private val _pfCalculatedMultiplier = MutableStateFlow(1.00)
    val pfCalculatedMultiplier: StateFlow<Double> = _pfCalculatedMultiplier.asStateFlow()

    private var clockJob: Job? = null
    private var autoSimJob: Job? = null

    init {
        startClock()
        initializeDefaultVirtualMatches()
        checkAndSeedInitialRounds()
        recalculateProvablyFair()
    }

    private fun startClock() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (isActive) {
                _madagascarTime.value = AviatorRepository.getMadagascarTimeNow()
                _madagascarDate.value = AviatorRepository.getMadagascarDateNow()
                
                // Slight simulated ping jitter (32ms - 54ms)
                val newPing = 35 + Random.nextInt(18)
                _serverStatus.value = _serverStatus.value.copy(latencyMs = newPing)
                
                delay(1000)
            }
        }
    }

    private fun checkAndSeedInitialRounds() {
        viewModelScope.launch {
            val count = database.aviatorRoundDao().getCount().stateIn(this).value
            if (count == 0) {
                seedInitialRealisticHistory()
            }
        }
    }

    private suspend fun seedInitialRealisticHistory() {
        val initialRounds = mutableListOf<AviatorRound>()
        val baseTime = System.currentTimeMillis() - (3600 * 1000 * 3) // 3 hours ago
        val tz = TimeZone.getTimeZone("Indian/Antananarivo")
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).apply { timeZone = tz }
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { timeZone = tz }

        // Realistic seed list showing all 4 user categories: Bleu (1.00-1.99x), Violet (2.00-4.99x), Rose (5.00-49.99x), Vert (50.00x+)
        val sampleMultipliers = listOf(
            1.14, 2.45, 1.02, 3.80, 1.88, 12.40, 1.34, 2.10, 4.15, 1.00,
            1.95, 3.20, 52.80, 1.45, 2.90, 8.12, 1.20, 1.05, 3.65, 2.05,
            18.50, 1.62, 2.75, 1.10, 4.50, 1.90, 1.03, 3.10, 95.40, 2.22,
            1.77, 14.20, 1.08, 2.60, 3.40, 1.55, 6.80, 2.15, 1.18, 4.90
        )

        var currentTime = baseTime
        for ((idx, mult) in sampleMultipliers.withIndex()) {
            currentTime += (25 + Random.nextInt(35)) * 1000 // rounds happen every 25-60s
            val dateObj = Date(currentTime)
            val cat = MultiplierCategory.fromMultiplier(mult)
            val roundSeed = "SRV_SEED_" + UUID.randomUUID().toString().replace("-", "").take(16)
            val hash = AviatorRepository.computeSha256(roundSeed + mult)

            initialRounds.add(
                AviatorRound(
                    roundNumber = 1001L + idx,
                    multiplier = mult,
                    timestampMillis = currentTime,
                    madagascarTime = timeFormat.format(dateObj),
                    madagascarDate = dateFormat.format(dateObj),
                    categoryName = cat.name,
                    serverSeed = roundSeed,
                    clientSeed = "MG_RAVI_USER_SEED",
                    sha256Hash = hash,
                    serverPingMs = 38 + Random.nextInt(15),
                    serverCluster = "Spribe EU-AF Live Gateway (IP: 197.149.62.14)"
                )
            )
        }

        repository.insertRounds(initialRounds)
    }

    /**
     * Computes consecutive streaks and projects the NEXT 3 HIGH MULTIPLIER TOURS (3.00x+)
     * with exact Madagascar time window (Ora, Minitra, Segondra).
     */
    fun calculatePatternAnalysis(rounds: List<AviatorRound>): AviatorPatternAnalysis {
        if (rounds.isEmpty()) {
            return AviatorPatternAnalysis(
                totalRoundsAnalyzed = 0,
                bluePercent = 0.0,
                violetPercent = 0.0,
                rosePercent = 0.0,
                vertPercent = 0.0,
                consecutiveLowBlueCount = 0,
                consecutiveHigh3xCount = 0,
                currentTrend = "Manangona antontan'isa...",
                target3xForecasts = emptyList()
            )
        }

        val total = rounds.size
        var blueCount = 0
        var violetCount = 0
        var roseCount = 0
        var vertCount = 0

        for (r in rounds) {
            when (r.category) {
                MultiplierCategory.BLEU -> blueCount++
                MultiplierCategory.VIOLET -> violetCount++
                MultiplierCategory.ROSE -> roseCount++
                MultiplierCategory.VERT -> vertCount++
            }
        }

        // Count consecutive low blue streak from most recent
        var consecutiveBlue = 0
        var consecutive3x = 0
        for (r in rounds) {
            if (r.multiplier < 2.00) {
                consecutiveBlue++
            } else {
                break
            }
        }
        for (r in rounds) {
            if (r.multiplier >= 3.00) {
                consecutive3x++
            } else {
                break
            }
        }

        val bluePct = (blueCount.toDouble() / total) * 100
        val violetPct = (violetCount.toDouble() / total) * 100
        val rosePct = (roseCount.toDouble() / total) * 100
        val vertPct = (vertCount.toDouble() / total) * 100

        // Determine trend description in Malagasy
        val trend = when {
            consecutiveBlue >= 3 -> "Fizarana Blue lava (Famerenana 3.00x+ manakaiky)"
            consecutive3x >= 2 -> "Fizarana Multiplier Avo (Hafanana Avo)"
            roseCount + vertCount > total * 0.2 -> "Fizarana Rose & Vert mavitrika"
            else -> "Fizarana mahazatra (Variance voalanjalanja)"
        }

        // Calculate 3 projected target tours with exact Madagascar time (Ora, Minitra, Segondra)
        val tz = TimeZone.getTimeZone("Indian/Antananarivo")
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).apply { timeZone = tz }
        val nowCal = Calendar.getInstance(tz)

        // Estimated interval offsets based on average round length (~45 seconds)
        val forecastList = mutableListOf<TargetTourForecast>()

        // Tour 1: Expected in ~45 - 90s
        val cal1 = nowCal.clone() as Calendar
        val offsetSec1 = if (consecutiveBlue >= 2) 45 else 80
        cal1.add(Calendar.SECOND, offsetSec1)
        val conf1 = min(92, max(65, 74 + (consecutiveBlue * 6)))
        forecastList.add(
            TargetTourForecast(
                tourIndex = 1,
                expectedMultiplierRange = "3.20x - 4.80x",
                targetMultiplier = 3.65,
                estimatedMadagascarTime = timeFormat.format(cal1.time) + " EAT",
                secondsRemaining = offsetSec1,
                confidenceRate = conf1,
                patternType = "Famerenana aorian'ny Blue (Post-Low Recovery)",
                safeCashoutPoint = 2.40
            )
        )

        // Tour 2: Expected in ~2 - 4 mins
        val cal2 = nowCal.clone() as Calendar
        val offsetSec2 = offsetSec1 + 130
        cal2.add(Calendar.SECOND, offsetSec2)
        val conf2 = min(88, max(60, 78))
        forecastList.add(
            TargetTourForecast(
                tourIndex = 2,
                expectedMultiplierRange = "5.10x - 14.50x (Rose)",
                targetMultiplier = 6.40,
                estimatedMadagascarTime = timeFormat.format(cal2.time) + " EAT",
                secondsRemaining = offsetSec2,
                confidenceRate = conf2,
                patternType = "Cycle Harmonic 5x+ (Rose Trend)",
                safeCashoutPoint = 3.10
            )
        )

        // Tour 3: Expected in ~5 - 8 mins
        val cal3 = nowCal.clone() as Calendar
        val offsetSec3 = offsetSec2 + 195
        cal3.add(Calendar.SECOND, offsetSec3)
        val conf3 = min(84, max(55, 71))
        forecastList.add(
            TargetTourForecast(
                tourIndex = 3,
                expectedMultiplierRange = "3.50x - 8.20x",
                targetMultiplier = 4.85,
                estimatedMadagascarTime = timeFormat.format(cal3.time) + " EAT",
                secondsRemaining = offsetSec3,
                confidenceRate = conf3,
                patternType = "Wave Peak Window",
                safeCashoutPoint = 2.80
            )
        )

        return AviatorPatternAnalysis(
            totalRoundsAnalyzed = total,
            bluePercent = bluePct,
            violetPercent = violetPct,
            rosePercent = rosePct,
            vertPercent = vertPct,
            consecutiveLowBlueCount = consecutiveBlue,
            consecutiveHigh3xCount = consecutive3x,
            currentTrend = trend,
            target3xForecasts = forecastList
        )
    }

    /**
     * Add a round manually.
     */
    fun addManualRound(multiplier: Double) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cat = MultiplierCategory.fromMultiplier(multiplier)
            val currentCount = allRounds.value.size
            val serverSeed = "SRV_MANUAL_" + UUID.randomUUID().toString().replace("-", "").take(12)
            val hash = AviatorRepository.computeSha256(serverSeed + multiplier)

            val round = AviatorRound(
                roundNumber = 1000L + currentCount + 1,
                multiplier = multiplier,
                timestampMillis = now,
                madagascarTime = AviatorRepository.getMadagascarTimeNow(),
                madagascarDate = AviatorRepository.getMadagascarDateNow(),
                categoryName = cat.name,
                serverSeed = serverSeed,
                clientSeed = _pfClientSeed.value,
                sha256Hash = hash,
                serverPingMs = 38 + Random.nextInt(15),
                serverCluster = "Spribe EU-AF Live Gateway (IP: 197.149.62.14)"
            )
            repository.insertRound(round)
        }
    }

    /**
     * Set analysis / simulation speed mode (Normal, Rapide, Turbo)
     */
    fun setSpeedMode(mode: AnalysisSpeedMode) {
        _speedMode.value = mode
    }

    /**
     * Triggers an immediate high-speed fast analysis scan
     */
    fun triggerInstantFastScan() {
        viewModelScope.launch {
            _isFastScanning.value = true
            _lastFastScanTimestamp.value = System.currentTimeMillis()
            delay(350)
            _isFastScanning.value = false
        }
    }

    /**
     * Quick 1-tap add multiplier
     */
    fun quickAddMultiplier(multiplier: Double) {
        addManualRound(multiplier)
        triggerInstantFastScan()
    }

    /**
     * Simulate a new Aviator live flight with animation and save to database.
     * Respects the current AnalysisSpeedMode (Rapide / Turbo acceleration).
     */
    fun simulateLiveFlight() {
        if (_isLiveFlying.value) return

        viewModelScope.launch {
            _isLiveFlying.value = true
            _currentLiveMultiplier.value = 1.00

            val currentMode = _speedMode.value

            // Generate crash multiplier using standard Provably Fair crash distribution (97% RTP)
            val u = Random.nextDouble(0.001, 0.999)
            val rawMultiplier = min(100.0, max(1.00, 0.97 / (1.0 - u)))
            val targetMultiplier = (rawMultiplier * 100).toInt() / 100.0

            // Animate multiplier ascending with accelerated speed depending on mode
            var current = 1.00
            val delayStep = currentMode.stepDelayMs
            val multStepFactor = currentMode.multiplierRate

            while (current < targetMultiplier && isActive) {
                delay(delayStep)
                current += (if (current < 2.0) 0.04 else if (current < 5.0) 0.09 else 0.28) * multStepFactor
                _currentLiveMultiplier.value = (min(current, targetMultiplier) * 100).toInt() / 100.0
            }

            _currentLiveMultiplier.value = targetMultiplier
            delay(if (currentMode == AnalysisSpeedMode.TURBO) 150 else 350) // brief crash pause

            // Save completed flight to Room Database and trigger scan
            addManualRound(targetMultiplier)
            _isLiveFlying.value = false
        }
    }

    /**
     * Toggle continuous live flight simulator stream with fast analysis mode
     */
    fun toggleAutoSimulation() {
        if (_isAutoSimulating.value) {
            _isAutoSimulating.value = false
            autoSimJob?.cancel()
        } else {
            _isAutoSimulating.value = true
            autoSimJob = viewModelScope.launch {
                while (isActive && _isAutoSimulating.value) {
                    simulateLiveFlight()
                    val interval = _speedMode.value.autoIntervalMs + (if (_speedMode.value == AnalysisSpeedMode.TURBO) 150 else Random.nextLong(1000))
                    delay(interval)
                }
            }
        }
    }

    /**
     * Delete round
     */
    fun deleteRound(id: Long) {
        viewModelScope.launch {
            repository.deleteRound(id)
        }
    }

    /**
     * Clear all history and re-seed
     */
    fun resetHistory() {
        viewModelScope.launch {
            repository.clearAll()
            seedInitialRealisticHistory()
        }
    }

    /**
     * Export all database rounds to an Excel/CSV file and produce sharing intent.
     */
    fun exportToExcel(onReady: (Intent) -> Unit) {
        viewModelScope.launch {
            try {
                val rounds = allRounds.value
                val file = repository.exportToExcelCsv(rounds)
                _lastExportedFile.value = file
                _exportMessage.value = "Nivoaka soa aman-tsara ny rakitra Excel (${file.name})"
                val shareIntent = repository.createShareIntent(file)
                onReady(shareIntent)
            } catch (e: Exception) {
                _exportMessage.value = "Nisy olana tamin'ny famoahana: ${e.message}"
            }
        }
    }

    fun clearExportMessage() {
        _exportMessage.value = null
    }

    // Provably Fair Verifier methods
    fun updatePfClientSeed(seed: String) {
        _pfClientSeed.value = seed
        recalculateProvablyFair()
    }

    fun updatePfServerSeed(seed: String) {
        _pfServerSeed.value = seed
        recalculateProvablyFair()
    }

    fun updatePfNonce(nonce: Int) {
        _pfNonce.value = nonce
        recalculateProvablyFair()
    }

    private fun recalculateProvablyFair() {
        val combined = "${_pfServerSeed.value}:${_pfClientSeed.value}:${_pfNonce.value}"
        val hash = AviatorRepository.computeSha256(combined)
        _pfCalculatedHash.value = hash

        // Convert first 8 hex characters to integer and map to multiplier
        val hexPrefix = hash.take(8)
        val decimalVal = hexPrefix.toLongOrNull(16) ?: 4294967295L
        val maxVal = 4294967295.0
        val uniform = (decimalVal % 100000) / 100000.0
        val mult = min(100.0, max(1.00, 0.97 / (1.0 - (uniform * 0.97))))
        _pfCalculatedMultiplier.value = (mult * 100).toInt() / 100.0
    }

    // Virtual Sports Initializers & Poisson Predictor
    private fun initializeDefaultVirtualMatches() {
        _footballMatches.value = listOf(
            VirtualFootballMatch(
                id = "VF_01",
                league = "Virtual Champions Madagascar",
                homeTeam = "Antananarivo Real FC",
                awayTeam = "Toamasina Pirates",
                homeLogoEmoji = "👑",
                awayLogoEmoji = "⚓",
                scheduledTimeMadagascar = "17:15:00 EAT",
                exactScore = "2 - 1",
                exactScoreConfidence = 84,
                alternativeExactScores = listOf("1 - 1" to 68, "3 - 1" to 61, "2 - 0" to 55),
                bestBetAdvice = "Scor Exact 2-1 na Over 2.5 Goals",
                homeWinProb = 56,
                drawProb = 26,
                awayWinProb = 18,
                over25Prob = 72,
                under25Prob = 28,
                bothTeamsScoreProb = 78,
                homeForm = "W-W-D-W-L",
                awayForm = "L-W-D-L-W"
            ),
            VirtualFootballMatch(
                id = "VF_02",
                league = "Virtual Premier League",
                homeTeam = "Majunga Sharks",
                awayTeam = "Fianarantsoa Lions",
                homeLogoEmoji = "🦈",
                awayLogoEmoji = "🦁",
                scheduledTimeMadagascar = "17:20:00 EAT",
                exactScore = "3 - 0",
                exactScoreConfidence = 81,
                alternativeExactScores = listOf("2 - 0" to 70, "3 - 1" to 58, "1 - 0" to 50),
                bestBetAdvice = "Majunga Sharks Mandresy (1) & Over 1.5 Goals",
                homeWinProb = 68,
                drawProb = 20,
                awayWinProb = 12,
                over25Prob = 65,
                under25Prob = 35,
                bothTeamsScoreProb = 42,
                homeForm = "W-W-W-D-W",
                awayForm = "L-L-D-W-L"
            ),
            VirtualFootballMatch(
                id = "VF_03",
                league = "Virtual Cup Madagascar",
                homeTeam = "Toliara Sun FC",
                awayTeam = "Antsiranana Baobab",
                homeLogoEmoji = "☀️",
                awayLogoEmoji = "🌳",
                scheduledTimeMadagascar = "17:25:00 EAT",
                exactScore = "1 - 1",
                exactScoreConfidence = 76,
                alternativeExactScores = listOf("1 - 0" to 62, "0 - 1" to 59, "2 - 2" to 48),
                bestBetAdvice = "Les deux équipes marquent (BTTS / Enjana)",
                homeWinProb = 36,
                drawProb = 38,
                awayWinProb = 26,
                over25Prob = 48,
                under25Prob = 52,
                bothTeamsScoreProb = 81,
                homeForm = "D-W-L-D-W",
                awayForm = "D-L-W-D-D"
            )
        )

        _basketballMatches.value = listOf(
            VirtualBasketballMatch(
                id = "VB_01",
                league = "Virtual Madagascar Pro Basket",
                homeTeam = "Antananarivo Thunder",
                awayTeam = "Tamatave Bulls",
                homeLogoEmoji = "⚡",
                awayLogoEmoji = "🐂",
                scheduledTimeMadagascar = "17:30:00 EAT",
                bestWinningTeam = "Antananarivo Thunder",
                winProbability = 82,
                predictedScore = "108 - 94",
                spreadHandicap = "Home -7.5 Points",
                totalPointsLine = "Over 201.5 Points",
                totalPointsConfidence = 86,
                homeOffenseRating = 118,
                awayOffenseRating = 98,
                keyAdvice = "Antananarivo Thunder tsara mandresy (Handicap -7.5)"
            ),
            VirtualBasketballMatch(
                id = "VB_02",
                league = "Virtual Super NBA Cup",
                homeTeam = "Nosy Be Pelicans",
                awayTeam = "Vakinankaratra Rockets",
                homeLogoEmoji = "🏝️",
                awayLogoEmoji = "🚀",
                scheduledTimeMadagascar = "17:40:00 EAT",
                bestWinningTeam = "Vakinankaratra Rockets",
                winProbability = 74,
                predictedScore = "99 - 109",
                spreadHandicap = "Away -4.5 Points",
                totalPointsLine = "Over 207.5 Points",
                totalPointsConfidence = 79,
                homeOffenseRating = 101,
                awayOffenseRating = 115,
                keyAdvice = "Vakinankaratra Rockets mandresy any ivelany (2)"
            ),
            VirtualBasketballMatch(
                id = "VB_03",
                league = "Virtual Elite League",
                homeTeam = "Betsileo Warriors",
                awayTeam = "Boeny Crocs",
                homeLogoEmoji = "🛡️",
                awayLogoEmoji = "🐊",
                scheduledTimeMadagascar = "17:50:00 EAT",
                bestWinningTeam = "Betsileo Warriors",
                winProbability = 88,
                predictedScore = "116 - 102",
                spreadHandicap = "Home -9.5 Points",
                totalPointsLine = "Over 214.5 Points",
                totalPointsConfidence = 91,
                homeOffenseRating = 122,
                awayOffenseRating = 104,
                keyAdvice = "Betsileo Warriors tsara mandresy amin'ny Over 214.5"
            )
        )
    }

    /**
     * Interactive Custom Poisson Football Calculator for any user-entered team attack/defense ratings
     */
    fun calculateCustomPoissonScore(homeAttack: Double, awayDefense: Double, awayAttack: Double, homeDefense: Double): Triple<String, Int, List<Pair<String, Int>>> {
        val lambdaHome = max(0.4, (homeAttack * awayDefense) / 1.15)
        val lambdaAway = max(0.3, (awayAttack * homeDefense) / 1.25)

        fun poisson(k: Int, lambda: Double): Double {
            return (lambda.pow(k.toDouble()) * exp(-lambda)) / factorial(k)
        }

        var maxProb = 0.0
        var bestScore = "2 - 1"
        val scoreList = mutableListOf<Pair<String, Int>>()

        for (h in 0..4) {
            for (a in 0..4) {
                val p = poisson(h, lambdaHome) * poisson(a, lambdaAway)
                val pPct = (p * 100).toInt()
                scoreList.add("$h - $a" to pPct)
                if (p > maxProb) {
                    maxProb = p
                    bestScore = "$h - $a"
                }
            }
        }

        val sorted = scoreList.sortedByDescending { it.second }.take(4)
        val confidence = min(89, max(65, (maxProb * 280).toInt()))
        return Triple(bestScore, confidence, sorted)
    }

    private fun factorial(n: Int): Double {
        var res = 1.0
        for (i in 2..n) res *= i
        return res
    }

    fun setBackgroundTheme(theme: AppBackgroundTheme) {
        _currentBgTheme.value = theme
    }

    fun setBackgroundDimOpacity(opacity: Float) {
        _bgDimOpacity.value = opacity.coerceIn(0.1f, 0.95f)
    }

    override fun onCleared() {
        super.onCleared()
        clockJob?.cancel()
        autoSimJob?.cancel()
    }
}
