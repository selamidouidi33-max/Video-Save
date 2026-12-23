package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.KholoudSaveApp
import com.example.ui.theme.KholoudSaveTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        // معالجة رابط المشاركة أو الرابط العميق عند تشغيل التطبيق أول مرة
        viewModel.handleIncomingIntent(intent)

        setContent {
            KholoudSaveTheme {
                KholoudSaveApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // معالجة الروابط الواردة أثناء عمل التطبيق بالخلفية
        viewModel.handleIncomingIntent(intent)
    }
}
