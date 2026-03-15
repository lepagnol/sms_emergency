package com.example.smsemergency

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { updateStatus() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnGrant).setOnClickListener {
            val perms = mutableListOf(
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.READ_SMS,
                Manifest.permission.MODIFY_AUDIO_SETTINGS
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                perms.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            requestPermissions.launch(perms.toTypedArray())
        }

        findViewById<Button>(R.id.btnDnd).setOnClickListener {
            val nm = getSystemService(NotificationManager::class.java)
            if (!nm.isNotificationPolicyAccessGranted) {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            }
        }

        updateStatus()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val nm = getSystemService(NotificationManager::class.java)
        val dndOk = nm.isNotificationPolicyAccessGranted
        val statusText = if (dndOk) {
            "✅ App is fully set up!\n\nSend an SMS containing:\nEMERGENCY_RING\n\nThe phone will ring at maximum volume."
        } else {
            "⚠️ Please grant Do Not Disturb access\nso the app can override silent mode.\n\nTap the button below, then tap\n'SMS Emergency Ring' and enable it."
        }
        findViewById<TextView>(R.id.tvStatus).text = statusText
    }
}
