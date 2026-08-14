package com.example.data.model

data class VirtualFootballMatch(
    val id: String,
    val league: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeLogoEmoji: String,
    val awayLogoEmoji: String,
    val scheduledTimeMadagascar: String,
    val exactScore: String,             // E.g. "2 - 1" (Scor Exact Asurena)
    val exactScoreConfidence: Int,      // E.g. 82%
    val alternativeExactScores: List<Pair<String, Int>>, // e.g. [("1 - 1", 64%), ("3 - 1", 58%)]
    val bestBetAdvice: String,          // E.g. "Scor Exact 2-1 na Over 2.5 Goals"
    val homeWinProb: Int,               // E.g. 54%
    val drawProb: Int,                  // E.g. 26%
    val awayWinProb: Int,               // E.g. 20%
    val over25Prob: Int,                // E.g. 68%
    val under25Prob: Int,               // E.g. 32%
    val bothTeamsScoreProb: Int,        // E.g. 74%
    val homeForm: String = "W-W-D-W-L",
    val awayForm: String = "L-W-D-L-W"
)

data class VirtualBasketballMatch(
    val id: String,
    val league: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeLogoEmoji: String,
    val awayLogoEmoji: String,
    val scheduledTimeMadagascar: String,
    val bestWinningTeam: String,        // "Equipe Tsara Mandresy" (e.g. "Antananarivo Lakers")
    val winProbability: Int,            // e.g. 78%
    val predictedScore: String,         // e.g. "112 - 99"
    val spreadHandicap: String,         // e.g. "Home -6.5 Points"
    val totalPointsLine: String,        // e.g. "Over 206.5 Points"
    val totalPointsConfidence: Int,     // e.g. 85%
    val homeOffenseRating: Int = 114,
    val awayOffenseRating: Int = 103,
    val keyAdvice: String = "Equipe mpampiantrano tsara mandresy miaraka amin'ny elanelana +7pts"
)
