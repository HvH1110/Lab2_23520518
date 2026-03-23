package com.example.flappyx // Double-check this matches your package name!

import android.app.Activity
import android.os.Bundle

// Change from AppCompatActivity() to Activity()
class MainActivity : Activity() {

    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hide the top bar using the standard Android actionBar instead of supportActionBar
        actionBar?.hide()

        // Initialize our custom game engine view
        gameView = GameView(this)

        // This will now work perfectly because MainActivity is a proper Activity (and Context)
        setContentView(gameView)
    }
}