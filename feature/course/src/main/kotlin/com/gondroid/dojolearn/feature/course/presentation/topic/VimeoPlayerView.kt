package com.gondroid.dojolearn.feature.course.presentation.topic

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun VimeoPlayerView(
    vimeoId: String,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = WebViewClient()
                loadUrl("https://player.vimeo.com/video/$vimeoId")
            }
        },
        modifier = modifier,
    )
}

@Composable
fun HtmlContentView(
    html: String,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.domStorageEnabled = false
                webViewClient = WebViewClient()
                val styled = """
                    <html><body style="background:#0F1729;color:#F0F0F5;font-family:sans-serif;padding:16px;">
                    $html
                    </body></html>
                """.trimIndent()
                loadDataWithBaseURL(null, styled, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            val styled = """
                <html><body style="background:#0F1729;color:#F0F0F5;font-family:sans-serif;padding:16px;">
                $html
                </body></html>
            """.trimIndent()
            webView.loadDataWithBaseURL(null, styled, "text/html", "UTF-8", null)
        },
        modifier = modifier,
    )
}
