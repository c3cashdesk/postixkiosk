package de.ccc.events.postixkiosk

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.neostra.interfaces.INeostraInterfaces
import de.ccc.events.postixkiosk.ui.theme.PostixKioskTheme
import java.io.IOException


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
                    QuickButton("Print Test") {
                        printTest(this)
                    }
                }
            }
        }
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

@Composable
fun QuickButton(text: String, onClick: () -> Unit) {
    Button(onClick = { onClick() }) {
        Text(text)
    }
}

fun printTest(context: Context) {
    var iNeostraInterfaces: INeostraInterfaces? = null
    val conn = object : ServiceConnection {
        override fun onServiceConnected(componentName: ComponentName, iBinder: IBinder) {
            iNeostraInterfaces = INeostraInterfaces.Stub.asInterface(iBinder)
        }

        override fun onServiceDisconnected(componentName: ComponentName) {
            iNeostraInterfaces = null
        }
    }
    val intent = Intent()
    intent.action = "com.neostra.interfaces.NeostraInterfacesService"
    intent.component = ComponentName(
        "com.neostra.interfaces",
        "com.neostra.interfaces.NeostraInterfacesService"
    )
    val result: Boolean = context.bindService(intent, conn, Context.BIND_AUTO_CREATE)
    if (!result) {
        System.err.println("cannot bind to INeostraInterfaces service")
    }

    var shouldOpenCashDrawer = false
//    val reader = tmpfile.reader()
//    while (true) {
//        try {
//            val char = reader.read()
//            if (char == -1) {
//                break
//            }
//            if (char.toByte() == ESCPOSRenderer.ESC) {
//                if (reader.read().toChar() == 'p') {
//                    // that's a openCashDrawer command
//                    shouldOpenCashDrawer = true
//                    break
//                }
//            }
//        } catch (e: IOException) {
//            break
//        }
//    }
    if (shouldOpenCashDrawer) {
        iNeostraInterfaces?.openCashbox()
    }

}