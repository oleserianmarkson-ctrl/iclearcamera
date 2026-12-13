package com.iclear.camera

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Switch
import android.graphics.Color
import android.view.Gravity

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("iclear_prefs", Context.MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
            setBackgroundColor(Color.parseColor("#0B0F19"))
        }

        val title = TextView(this).apply {
            text = "iClear Settings"
            textSize = 24f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        layout.addView(title)

        fun addSwitch(label: String, key: String, default: Boolean) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 32, 0, 0)
            }
            val tv = TextView(this).apply {
                text = label
                textSize = 16f
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val sw = Switch(this).apply {
                isChecked = prefs.getBoolean(key, default)
                setOnCheckedChangeListener { _, isChecked ->
                    prefs.edit().putBoolean(key, isChecked).apply()
                }
            }
            row.addView(tv); row.addView(sw)
            layout.addView(row)
        }

        addSwitch("Auto Enhance", "auto_enhance", true)
        addSwitch("Save Original", "save_original", true)
        addSwitch("Use Burst Mode", "use_burst", true)
        addSwitch("Night Mode Auto", "night_auto", true)

        val tierText = TextView(this).apply {
            text = "Device Tier: ${TierDetector.detect(this@SettingsActivity)}"
            textSize = 14f
            setTextColor(Color.parseColor("#8B9BB8"))
            setPadding(0, 64, 0, 0)
        }
        layout.addView(tierText)

        setContentView(layout)
    }
}
