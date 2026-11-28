package com.example.hw1

import kotlin.random.Random

// כל הלוגיקה של המשחק, בלי שום קשר למסך.
// המסך (MainActivity) רק שואל את המחלקה הזאת "מה המצב?" ומצייר.
class GameManager(
    val rows: Int = 4,       // כמה שורות של כרישים
    val lanes: Int = 3,      // כמה טורים
    val maxLives: Int = 3    // כמה חיים
) {
    // המטריצה: true = יש כריש במשבצת, false = ריק
    val sharks = Array(rows) { BooleanArray(lanes) }

    // באיזה טור הדג: 0 = שמאל, 1 = אמצע, 2 = ימין
    var fishLane = 1
        private set

    var lives = maxLives
        private set

    // נהיה true כשנגמרים החיים
    var isGameOver = false
        private set

    // סופר סיבובים, כדי להגריל כריש חדש רק כל כמה סיבובים
    private var tickCount = 0
    private val spawnEvery = 2

    fun moveLeft() {
        if (fishLane > 0) fishLane--
    }

    fun moveRight() {
        if (fishLane < lanes - 1) fishLane++
    }

    // סיבוב אחד של המשחק. מחזיר true אם הייתה התנגשות.
    fun tick(): Boolean {
        // 1. הכריש בשורה האחרונה "מגיע" לדג: האם הוא באותו טור?
        val crash = sharks[rows - 1][fishLane]

        // 2. כל הכרישים יורדים שורה: מלמטה למעלה, כל שורה מקבלת את מה שהיה מעליה
        for (row in rows - 1 downTo 1) {
            for (lane in 0 until lanes) {
                sharks[row][lane] = sharks[row - 1][lane]
            }
        }

        // 3. השורה העליונה מתרוקנת, ופעם בכמה סיבובים מגרילים בה כריש חדש
        for (lane in 0 until lanes) {
            sharks[0][lane] = false
        }
        tickCount++
        if (tickCount % spawnEvery == 0) {
            sharks[0][Random.nextInt(lanes)] = true
        }

        // 4. התנגשות: מורידים חיים. נגמרו? המשחק נגמר
        if (crash) {
            lives--
            if (lives == 0) {
                isGameOver = true
            }
        }
        return crash
    }

    // מתחילים משחק חדש: 3 חיים, בלי כרישים, הדג באמצע
    fun reset() {
        for (row in sharks) row.fill(false)
        fishLane = 1
        lives = maxLives
        tickCount = 0
        isGameOver = false
    }
}
