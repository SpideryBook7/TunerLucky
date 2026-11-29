package com.spiderybook.tunerlucky

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Entry point invoked when LuckyTuner is set as the system Digital Assistant
 * (e.g., long-pressing the Meizu Lucky 08 5G Power / AI button).
 */
class AssistantLaunchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("launched_from_power_button", true)
        }
        startActivity(launchIntent)
        finish()
    }
}

