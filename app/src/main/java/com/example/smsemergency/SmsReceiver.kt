package com.example.smsemergency

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log

class SmsReceiver : BroadcastReceiver() {

    private val TRIGGER_KEYWORD = "EMERGENCY_RING"

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        for (message in messages) {
            val body = message.messageBody ?: continue
            Log.d("SmsReceiver", "SMS received: $body")

            if (body.contains(TRIGGER_KEYWORD, ignoreCase = true)) {
                Log.d("SmsReceiver", "Trigger detected! Starting alarm service.")
                val serviceIntent = Intent(context, AlarmService::class.java)
                context.startForegroundService(serviceIntent)
                break
            }
        }
    }
}
