package com.simple.extradimtile
import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.SeekBar
import android.widget.Toast
class DimSliderActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, R.string.grant_needed, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        setFinishOnTouchOutside(true)
        setTitle(R.string.dialog_title)
        setContentView(R.layout.activity_dim)
        val level = findViewById<SeekBar>(R.id.level)
        level.progress = ExtraDim.sliderPosition(ExtraDim.localLevel(this))
        level.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                val value = ExtraDim.levelForSlider(progress)
                if (!ExtraDim.setLevelAndActivate(this@DimSliderActivity, value)) {
                    Toast.makeText(
                        this@DimSliderActivity,
                        R.string.write_failed,
                        Toast.LENGTH_LONG,
                    ).show()
                    finish()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
    }
}
