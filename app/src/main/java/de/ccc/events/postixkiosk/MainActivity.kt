package de.ccc.events.postixkiosk

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import de.ccc.events.postixkiosk.print.tcp.TcpServerService
import de.ccc.events.postixkiosk.ui.theme.PostixKioskTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        enableEdgeToEdge()
        setContent {
            PostixKioskTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RefreshableWebView(
                        initialUrl = "http://192.168.1.100:8000/",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        startForegroundService(Intent(applicationContext, TcpServerService::class.java))
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SimpleWebView(initialUrl: String, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                loadUrl(initialUrl)
            }
        }
    )
}

@Composable
fun RefreshableWebView(initialUrl: String, modifier: Modifier = Modifier) {
    //Fixme
    //PullToRefreshBox() { }
    SimpleWebView(initialUrl, modifier)
}
