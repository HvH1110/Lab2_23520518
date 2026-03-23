package com.example.flappyx

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class GameView(context: Context) : View(context) {

    private var bgImage: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.background)
    private var birdImage: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.icon)

    private var bottomTube: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.tube)
    private lateinit var topTube: Bitmap

    // Physics
    private var birdX = 200f
    private var birdY = 500f
    private var velocity = 0f
    private val gravity = 3f
    private val jumpStrength = -40f

    // Tube & Gap System
    private var tubeX = 1000f
    private val tubeSpeed = 15f
    private var gapTopY = 0f
    private var gapSize = 0f

    // Game States
    private var isGameOver = false
    private var score = 0
    private var isScored = false
    private var isSurfaceReady = false // <-- NEW: Prevents crashing on startup

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 120f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        setShadowLayer(5f, 5f, 5f, Color.BLACK)
    }

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            // NEW: Only run physics if the screen has finished loading the top tube
            if (!isGameOver && isSurfaceReady) {
                updatePhysics()
            }
            invalidate()
            handler.postDelayed(this, 30)
        }
    }

    init {
        handler.post(updateRunnable)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgImage = Bitmap.createScaledBitmap(bgImage, w, h, false)

        birdImage = Bitmap.createScaledBitmap(birdImage, 120, 120, false)
        gapSize = birdImage.height * 4f

        bottomTube = Bitmap.createScaledBitmap(bottomTube, 250, h, false)

        val matrix = Matrix().apply { postScale(1f, -1f) }
        topTube = Bitmap.createBitmap(bottomTube, 0, 0, bottomTube.width, bottomTube.height, matrix, true)

        resetTubes()

        // NEW: Tell the game loop it is now safe to start checking collisions!
        isSurfaceReady = true
    }

    private fun resetTubes() {
        tubeX = width.toFloat()
        isScored = false

        val minTopY = height * 0.1f
        val maxTopY = height - gapSize - (height * 0.1f)

        gapTopY = minTopY + Random.nextFloat() * (maxTopY - minTopY)
    }

    private fun updatePhysics() {
        velocity += gravity
        birdY += velocity
        tubeX -= tubeSpeed

        if (tubeX < -bottomTube.width) {
            resetTubes()
        }

        if (tubeX + bottomTube.width < birdX && !isScored) {
            score++
            isScored = true
        }

        checkCollisions()
    }

    private fun checkCollisions() {
        if (birdY > height - birdImage.height || birdY < 0) {
            isGameOver = true
        }

        val birdRect = Rect(birdX.toInt(), birdY.toInt(), (birdX + birdImage.width).toInt(), (birdY + birdImage.height).toInt())

        val topTubeRect = Rect(
            tubeX.toInt(),
            (gapTopY - topTube.height).toInt(),
            (tubeX + topTube.width).toInt(),
            gapTopY.toInt()
        )

        val bottomTubeRect = Rect(
            tubeX.toInt(),
            (gapTopY + gapSize).toInt(),
            (tubeX + bottomTube.width).toInt(),
            (gapTopY + gapSize + bottomTube.height).toInt()
        )

        if (birdRect.intersect(topTubeRect) || birdRect.intersect(bottomTubeRect)) {
            isGameOver = true
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawBitmap(bgImage, 0f, 0f, null)

        if (isSurfaceReady) { // Only draw tubes if they exist
            canvas.drawBitmap(topTube, tubeX, gapTopY - topTube.height, null)
            canvas.drawBitmap(bottomTube, tubeX, gapTopY + gapSize, null)
        }

        canvas.drawBitmap(birdImage, birdX, birdY, null)
        canvas.drawText(score.toString(), width / 2f, 200f, textPaint)

        if (isGameOver) {
            canvas.drawText("GAME OVER", width / 2f, height / 2f, textPaint)
            textPaint.textSize = 80f
            canvas.drawText("Tap to Restart", width / 2f, height / 2f + 120f, textPaint)
            textPaint.textSize = 120f
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (isGameOver) {
                birdY = height / 2f
                velocity = 0f
                score = 0
                resetTubes()
                isGameOver = false
            } else {
                velocity = jumpStrength
            }
        }
        return true
    }
}