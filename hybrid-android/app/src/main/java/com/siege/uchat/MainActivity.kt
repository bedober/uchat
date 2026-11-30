package com.siege.uchat

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private const val UCHAT_URL = "https://uchat.zite.so"

class MainActivity : ComponentActivity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CookieManager.getInstance().setAcceptCookie(true)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    UChatWebApp()
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun UChatWebApp() {
    val webViewState = remember { mutableStateOf<WebView?>(null) }
    val isLoading = remember { mutableStateOf(true) }
    val loadFailed = remember { mutableStateOf(false) }

    BackHandler(enabled = webViewState.value?.canGoBack() == true) {
        webViewState.value?.goBack()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (loadFailed.value) {
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("You appear to be offline. UChat will reopen when a connection is available.")
                    Button(
                        onClick = {
                            loadFailed.value = false
                            isLoading.value = true
                            webViewState.value?.let { view ->
                                view.loadUrl(UCHAT_URL)
                            }
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) { Text("Try again") }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        webViewState.value = this
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        settings.setSupportMultipleWindows(false)
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        settings.safeBrowsingEnabled = true
                        isVerticalScrollBarEnabled = false
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading.value = true
                                loadFailed.value = false
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading.value = false
                                loadFailed.value = false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    isLoading.value = false
                                    loadFailed.value = true
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri: Uri = request?.url ?: return false
                                return when (uri.scheme?.lowercase()) {
                                    "https", "http" -> false
                                    "mailto", "tel" -> {
                                        runCatching {
                                            view?.context?.startActivity(
                                                android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                                            )
                                        }
                                        true
                                    }
                                    else -> true
                                }
                            }
                        }
                        loadUrl(UCHAT_URL)
                    }
                },
                update = { view ->
                    webViewState.value = view
                }
            )

            if (isLoading.value && !loadFailed.value) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
