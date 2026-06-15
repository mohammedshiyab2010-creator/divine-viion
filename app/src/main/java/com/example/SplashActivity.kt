package com.example

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge drawing for fluid, gorgeous dark layout depth
        enableEdgeToEdge()
        
        setContentView(R.layout.activity_splash)

        // Find the content group and trigger the premium fade + scale visual entrance
        val splashContent = findViewById<LinearLayout>(R.id.splash_content)
        if (splashContent != null) {
            val anim = AnimationUtils.loadAnimation(this, R.anim.splash_anim)
            splashContent.startAnimation(anim)
        }

        // Delay 2.5 seconds using lightweight Coroutines, then transition to MainActivity smoothly
        lifecycleScope.launch {
            delay(2500)
            val intent = Intent(this@SplashActivity, MainActivity::class.java)
            startActivity(intent)
            // Native cross-fade animations for elegant transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}
