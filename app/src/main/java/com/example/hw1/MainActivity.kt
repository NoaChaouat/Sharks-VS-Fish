package com.example.hw1

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var main_BTN_left: ImageButton
    private lateinit var main_BTN_right: ImageButton
    private lateinit var main_IMG_lives: Array<ImageView>
    private lateinit var main_IMG_fish: Array<ImageView>
    private lateinit var main_IMG_sharks: Array<Array<ImageView>>
    private lateinit var main_BTN_start: Button
    private lateinit var main_LBL_gameOver: TextView

    // כל הלוגיקה נמצאת ב-GameManager. כאן רק מציגים.
    private val gameManager = GameManager()

    // האם המשחק רץ כרגע (לחצו START ועוד לא נגמר)
    private var isPlaying = false

    // הטיימר (כמו בשיעור 04): כל DELAY מילישניות מריץ סיבוב אחד
    private val DELAY = 800L
    private val handler = Handler(Looper.getMainLooper())
    private val gameLoop = object : Runnable {
        override fun run() {
            val crash = gameManager.tick()
            if (crash) onCrash()
            refreshUI()
            if (gameManager.isGameOver) {
                gameOver()          // נגמרו החיים: עוצרים ולא ממשיכים את הטיימר
            } else {
                handler.postDelayed(this, DELAY)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViews()
        initViews()
    }

    // המסך נראה → ממשיכים את הטיימר, אבל רק אם באמצע משחק
    override fun onStart() {
        super.onStart()
        if (isPlaying) startLoop()
    }

    // יצאו מהמסך → עוצרים את הטיימר, כדי שהמשחק לא ימשיך ברקע
    override fun onStop() {
        super.onStop()
        handler.removeCallbacks(gameLoop)
    }

    private fun startLoop() {
        handler.removeCallbacks(gameLoop)
        handler.postDelayed(gameLoop, DELAY)
    }

    // לחיצה על START: משחק חדש מההתחלה
    private fun startGame() {
        gameManager.reset()
        isPlaying = true
        main_BTN_start.visibility = View.INVISIBLE
        main_LBL_gameOver.visibility = View.INVISIBLE
        refreshUI()
        startLoop()
    }

    // נגמרו החיים: מציגים GAME OVER ואת כפתור START שוב
    private fun gameOver() {
        isPlaying = false
        handler.removeCallbacks(gameLoop)
        main_LBL_gameOver.visibility = View.VISIBLE
        main_BTN_start.text = getString(R.string.try_again)   // אחרי הפסד הכפתור אומר TRY AGAIN
        main_BTN_start.visibility = View.VISIBLE
    }

    private fun initViews() {
        main_BTN_start.setOnClickListener { startGame() }
        main_BTN_left.setOnClickListener {
            if (!isPlaying) return@setOnClickListener   // לא זזים לפני START
            gameManager.moveLeft()
            refreshUI()
        }
        main_BTN_right.setOnClickListener {
            if (!isPlaying) return@setOnClickListener
            gameManager.moveRight()
            refreshUI()
        }
        refreshUI()
    }

    // מצייר את המסך לפי המצב ב-GameManager
    private fun refreshUI() {
        // הדג: מוצג רק בטור שלו
        main_IMG_fish.forEachIndexed { lane, fish ->
            fish.visibility = if (lane == gameManager.fishLane) View.VISIBLE else View.INVISIBLE
        }

        // הכרישים: מוצג רק איפה שבמטריצה כתוב true
        for (row in 0 until gameManager.rows) {
            for (lane in 0 until gameManager.lanes) {
                main_IMG_sharks[row][lane].visibility =
                    if (gameManager.sharks[row][lane]) View.VISIBLE else View.INVISIBLE
            }
        }

        // הבועות: כמה שנשארו חיים
        main_IMG_lives.forEachIndexed { index, bubble ->
            bubble.visibility = if (index < gameManager.lives) View.VISIBLE else View.INVISIBLE
        }
    }

    // התנגשות: הודעה + רטט
    private fun onCrash() {
        Toast.makeText(this, getString(R.string.crash_message), Toast.LENGTH_SHORT).show()
        vibrate()
    }

    private fun vibrate() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(300)
        }
    }

    private fun findViews() {
        main_BTN_left = findViewById(R.id.main_BTN_left)
        main_BTN_right = findViewById(R.id.main_BTN_right)
        main_BTN_start = findViewById(R.id.main_BTN_start)
        main_LBL_gameOver = findViewById(R.id.main_LBL_gameOver)

        main_IMG_lives = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )

        main_IMG_fish = arrayOf(
            findViewById(R.id.main_IMG_fish0),
            findViewById(R.id.main_IMG_fish1),
            findViewById(R.id.main_IMG_fish2)
        )

        main_IMG_sharks = arrayOf(
            arrayOf(findViewById(R.id.main_IMG_shark00), findViewById(R.id.main_IMG_shark01), findViewById(R.id.main_IMG_shark02)),
            arrayOf(findViewById(R.id.main_IMG_shark10), findViewById(R.id.main_IMG_shark11), findViewById(R.id.main_IMG_shark12)),
            arrayOf(findViewById(R.id.main_IMG_shark20), findViewById(R.id.main_IMG_shark21), findViewById(R.id.main_IMG_shark22)),
            arrayOf(findViewById(R.id.main_IMG_shark30), findViewById(R.id.main_IMG_shark31), findViewById(R.id.main_IMG_shark32))
        )
    }
}
