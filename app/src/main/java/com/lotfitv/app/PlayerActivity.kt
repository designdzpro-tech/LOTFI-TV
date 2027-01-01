package com.lotfi.tv

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

class PlayerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val channelName =
            intent.getStringExtra("CHANNEL_NAME") ?: "القناة"

        val channelUrl =
            intent.getStringExtra("CHANNEL_URL") ?: ""

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFE31B2B)
                )
            ) {
                OfficialChannelScreen(
                    channelName = channelName,
                    channelUrl = channelUrl
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OfficialChannelScreen(
    channelName: String,
    channelUrl: String
) {
    val context = LocalContext.current

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }

    val webView = remember(context) {
        WebView(context)
    }

    DisposableEffect(webView) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                loading = true
                error = false
            }

            override fun onPageFinished(
                view: WebView?,
                url: String?
            ) {
                loading = false
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResult: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    loading = false
                    error = true
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(
                view: WebView?,
                newProgress: Int
            ) {
                progress = newProgress
                if (newProgress >= 100) {
                    loading = false
                }
            }
        }

        if (channelUrl.isNotBlank()) {
            webView.loadUrl(channelUrl)
        } else {
            loading = false
            error = true
        }

        onDispose {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.destroy()
        }
    }

    BackHandler {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            // Activity handles the system back button when no page history exists.
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF19191E))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { finishIfPossible(context) }) {
                Text("إغلاق", color = Color.White)
            }

            Text(
                text = channelName,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }

        if (loading) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFE31B2B)
            )
        }

        if (error) {
            Text(
                "تعذر تحميل المصدر الرسمي. تحقق من الاتصال أو حاول لاحقاً.",
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            )
        }

        AndroidView(
            factory = { webView },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

private fun finishIfPossible(context: android.content.Context) {
    if (context is ComponentActivity) {
        context.finish()
    }
}
