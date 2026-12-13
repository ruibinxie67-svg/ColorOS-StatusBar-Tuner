package io.colortuner.statusbar

import android.app.Activity
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {

    companion object {
        private const val KEY_SPACING = "colortuner_spacing_dp"
        private const val KEY_SCALE = "colortuner_icon_scale"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 64, 64, 64)
        }

        layout.addView(TextView(this).apply {
            text = "ColorOS StatusBar Tuner"
            textSize = 20f
        })

        layout.addView(TextView(this).apply {
            text = "间距偏移 (dp)，正数增大，负数减小："
        })
        val spacingInput = EditText(this)
        spacingInput.setText(
            Settings.Global.getString(contentResolver, KEY_SPACING) ?: "0"
        )
        layout.addView(spacingInput)

        layout.addView(TextView(this).apply {
            text = "图标大小缩放 (0.5 ~ 2.0)："
        })
        val scaleInput = EditText(this)
        scaleInput.setText(
            Settings.Global.getString(contentResolver, KEY_SCALE) ?: "1.0"
        )
        layout.addView(scaleInput)

        layout.addView(Button(this).apply {
            text = "保存并重启 SystemUI"
            setOnClickListener {
                val spacing = spacingInput.text.toString().toFloatOrNull() ?: 0f
                val scale = (scaleInput.text.toString().toFloatOrNull() ?: 1.0f).coerceIn(0.5f, 2.0f)
                try {
                    Runtime.getRuntime().exec(arrayOf(
                        "su", "-c",
                        "settings put global $KEY_SPACING $spacing; " +
                        "settings put global $KEY_SCALE $scale; " +
                        "killall com.android.systemui"
                    ))
                } catch (_: Throwable) {
                }
                finish()
            }
        })

        setContentView(layout)
    }
}
