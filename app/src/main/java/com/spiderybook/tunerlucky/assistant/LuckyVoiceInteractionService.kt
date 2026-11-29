package com.spiderybook.tunerlucky.assistant

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.voice.VoiceInteractionService
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import android.speech.RecognitionService
import com.spiderybook.tunerlucky.MainActivity

/**
 * Registers LuckyTuner as a valid Android Digital Assistant so it appears natively in
 * Settings -> Apps -> Default apps -> Digital assistant app (and Power button long-press)
 * without requiring Shizuku.
 */
class LuckyVoiceInteractionService : VoiceInteractionService()

class LuckyVoiceSessionService : VoiceInteractionSessionService() {
    override fun onNewSession(args: Bundle?): VoiceInteractionSession {
        return LuckyVoiceSession(this)
    }
}

class LuckyVoiceSession(context: Context) : VoiceInteractionSession(context) {
    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("launched_from_power_button", true)
        }
        context.startActivity(launchIntent)
        finish()
    }
}

/**
 * Minimal RecognitionService stub required by Android's VoiceInteractionService metadata
 * for the app to be listed in the system Digital Assistant picker.
 */
class LuckyRecognitionService : RecognitionService() {
    override fun onStartListening(recognizerIntent: Intent?, listener: Callback?) = Unit
    override fun onCancel(listener: Callback?) = Unit
    override fun onStopListening(listener: Callback?) = Unit
}

