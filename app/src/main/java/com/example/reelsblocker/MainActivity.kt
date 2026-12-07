package com.example.reelsblocker

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("p", MODE_PRIVATE)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }
        layout.addView(TextView(this).apply {
            textSize = 16f
            text = "1) Wlacz usluge \"Blokada Reels\" w ustawieniach dostepnosci.\n" +
                "2) Zostaw tryb testowy, wejdz w Facebooku w Rolki i sprawdz, czy pojawia sie komunikat \"Wykryto Reels\".\n" +
                "3) Gdy dziala - wylacz tryb testowy, wtedy aplikacja bedzie cofac z Reelsow.\n"
        })
        layout.addView(Button(this).apply {
            text = "Ustawienia dostepnosci"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        layout.addView(Switch(this).apply {
            text = "Tryb testowy (tylko pokazuj, nie cofaj)"
            isChecked = prefs.getBoolean("dry", true)
            setOnCheckedChangeListener { _, on -> prefs.edit().putBoolean("dry", on).apply() }
        })
        layout.addView(Button(this).apply {
            text = "Kopiuj opis ostatniego ekranu FB"
            setOnClickListener {
                val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("dump", ReelsBlockerService.lastDump))
                Toast.makeText(this@MainActivity, "Skopiowano do schowka", Toast.LENGTH_SHORT).show()
            }
        })
        setContentView(layout)
    }
}
