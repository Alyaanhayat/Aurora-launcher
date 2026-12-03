package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class ConfigImportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val incomingUri = intent?.data
        if (incomingUri != null) {
            val forward = Intent(this, MainActivity::class.java).apply {
                action = MainActivity.ACTION_IMPORT_CONFIG
                data = incomingUri
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            runCatching { startActivity(forward) }
        }
        finish()
    }
}
