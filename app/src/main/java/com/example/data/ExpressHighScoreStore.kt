package com.example.data

import android.content.Context

/**
 * Persistence abstraction for the Whistle-Stop Express arcade High Score ("Orders Completed" record).
 */
interface ExpressHighScoreStore {
    fun getHighScore(): Int
    fun saveHighScore(score: Int)
}

/**
 * Android SharedPreferences implementation (Android equivalent of localStorage) that persists
 * the player's Whistle-Stop Express best order streak across app sessions.
 */
class SharedPrefsExpressHighScoreStore(context: Context) : ExpressHighScoreStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getHighScore(): Int = prefs.getInt(KEY_HIGH_SCORE, 0).coerceAtLeast(0)

    override fun saveHighScore(score: Int) {
        val safeScore = score.coerceAtLeast(0)
        val current = getHighScore()
        if (safeScore > current) {
            prefs.edit().putInt(KEY_HIGH_SCORE, safeScore).apply()
        }
    }

    companion object {
        const val PREFS_NAME = "faraday_whistle_stop_express_prefs"
        const val KEY_HIGH_SCORE = "whistle_stop_high_score"
    }
}

/**
 * In-memory fallback used before a Context-backed store is attached (e.g., pure JVM tests).
 */
class InMemoryExpressHighScoreStore(initialScore: Int = 0) : ExpressHighScoreStore {
    private var bestScore: Int = initialScore.coerceAtLeast(0)

    override fun getHighScore(): Int = bestScore

    override fun saveHighScore(score: Int) {
        if (score > bestScore) {
            bestScore = score
        }
    }
}
