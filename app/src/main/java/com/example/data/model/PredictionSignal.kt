package com.example.data.model

data class TargetTourForecast(
    val tourIndex: Int,                // 1, 2, 3
    val expectedMultiplierRange: String, // e.g. "3.20x - 5.50x"
    val targetMultiplier: Double,       // e.g. 3.45
    val estimatedMadagascarTime: String, // e.g. "16:48:35 EAT"
    val secondsRemaining: Int,          // e.g. 45s
    val confidenceRate: Int,            // e.g. 84%
    val patternType: String,            // e.g. "Cycle Interval Harmonic", "Volatility Spike", "Post-Low Recovery"
    val safeCashoutPoint: Double        // e.g. 2.50x
)

data class LiveServerStatus(
    val serverIp: String = "197.149.62.14",
    val serverGateway: String = "Spribe-Live-AF-East (Antananarivo CDN)",
    val latencyMs: Int = 38,
    val serverStatus: String = "CONNECTED_OPTIMAL",
    val provablyFairVerified: Boolean = true,
    val currentClientSeed: String = "MG_RAVI_PROVABLY_FAIR_2026",
    val activeHashSeed: String = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"
)

data class AviatorPatternAnalysis(
    val totalRoundsAnalyzed: Int,
    val bluePercent: Double,
    val violetPercent: Double,
    val rosePercent: Double,
    val vertPercent: Double,
    val consecutiveLowBlueCount: Int,
    val consecutiveHigh3xCount: Int,
    val currentTrend: String,           // e.g. "High Volatility Phase", "Low Blue Accumulation", "High Multiplier Surge"
    val target3xForecasts: List<TargetTourForecast>
)
