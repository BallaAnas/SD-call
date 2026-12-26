package com.sd.calls

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var text: TextView

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        text = TextView(this).apply { textSize = 16f; setPadding(32, 32, 32, 32) }
        setContentView(ScrollView(this).apply { fitsSystemWindows = true; addView(text) })
        requestPermissions(arrayOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    override fun onResume() { super.onResume(); show() }

    override fun onRequestPermissionsResult(code: Int, p: Array<out String>, r: IntArray) = show()

    private fun show() {
        if (checkSelfPermission(Manifest.permission.READ_CALL_LOG) !=
            PackageManager.PERMISSION_GRANTED) {
            text.text = "يرجى السماح بقراءة سجل المكالمات"
            return
        }
        text.text = readLog(this).take(100).joinToString("\n\n") {
            "${it.name ?: "غير معروف"}\n${it.number}\n${it.time()} - ${it.kind()}"
        }
    }
}
