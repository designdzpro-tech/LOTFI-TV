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
                    primary = Color(0xFFE31B2B),
                    background = Color.Black,
                    surface = Color(0xFF19191E)
                )
            ) {
                OfficialChannelScreen(
                    channelName = channelName,
                    channelUrl = channelUrl,
                    onClose = { finish() }
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OfficialChannelScreen(
    channelName: String,
    channelUrl: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    var loading by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf(false)
    }

    var progress by remember {
        mutableIntStateOf(0)
    }

    var canGoBack by remember {
        mutableStateOf(false)
    }

    val webView = remember {
        WebView(context)
    }

    DisposableEffect(webView) {

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false

            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)

            loadsImagesAutomatically = true
            builtInZoomControls = false
            displayZoomControls = false
        }

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {

                val scheme = request.url.scheme?.lowercase()

                return when (scheme) {
                    "http", "https" -> {
                        // اترك روابط المواقع تفتح داخل WebView نفسه.
                        false
                    }

                    else -> {
                        // منع تحويل الروابط إلى تطبيقات خارجية.
                        true
                    }
                }
            }

            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                loading = true
                error = false
                canGoBack = view?.canGoBack() == true
            }

            override fun onPageFinished(
                view: WebView?,
                url: String?
            ) {
                loading = false
                canGoBack = view?.canGoBack() == true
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

        if (channelUrl.startsWith("https://") ||
            channelUrl.startsWith("http://")) {

            webView.loadUrl(
    channelUrl,
    mapOf("Referer" to "https://com.lotfi.tv")
)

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

    BackHandler(enabled = canGoBack) {
        webView.goBack()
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
                .padding(horizontal = 8.dp, vertical = 10.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = {
                    if (canGoBack) {
                        webView.goBack()
                    } else {
                        onClose()
                    }
                }
            ) {
                Text(
                    "رجوع",
                    color = Color.White
                )
            }

            Text(
                text = channelName,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = onClose
            ) {
                Text(
                    "إغلاق",
                    color = Color(0xFFE31B2B)
                )
            }
        }

        if (loading) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFE31B2B),
                trackColor = Color(0xFF292929)
            )
        }

        if (error) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "تعذر تحميل القناة. تحقق من اتصال الإنترنت أو حاول لاحقاً.",
                    color = Color.White
                )
            }
        } else {
            AndroidView(
                factory = {
                    webView
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}
