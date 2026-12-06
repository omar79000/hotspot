package com.altajnet.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.RouteInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.graphics.Color
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    companion object {
        private const val PORTAL_ID = "AL-YAHYAWI"
        private const val PORTAL_PROTOCOL = "1"
        private const val MAX_HTML_BYTES = 1024 * 1024
    }

    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var hint: TextView
    private val worker = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var approvedHost: String? = null
    private var approvedPort: Int = -1
    private var loadedPortal = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(11, 18, 34)
        window.navigationBarColor = Color.rgb(11, 18, 34)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(11, 18, 34))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 10, 16, 10)
            setBackgroundColor(Color.rgb(21, 31, 53))
        }
        val title = TextView(this).apply {
            text = "AL-YAHYAWI"
            textSize = 18f
            setTextColor(Color.rgb(244, 210, 138))
            gravity = Gravity.CENTER_VERTICAL
        }
        val menuButton = TextView(this).apply {
            text = "⋮"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(20, 0, 4, 0)
            setOnClickListener { askPortalAddress() }
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(menuButton)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
        hint = TextView(this).apply {
            text = "يفحص التطبيق توافق صفحة الشبكة..."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(12, 8, 12, 8)
            gravity = Gravity.CENTER
        }
        web = WebView(this).apply {
            this.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                loadsImagesAutomatically = true
                useWideViewPort = true
                loadWithOverviewMode = true
                javaScriptCanOpenWindowsAutomatically = false
                allowFileAccess = false
                allowContentAccess = true
                mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
            this.visibility = View.GONE
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val target = request?.url ?: return true
                    val host = approvedHost ?: return true
                    // Portal pages may navigate within their own MikroTik host only.
                    return target.host != host || (target.port != -1 && target.port != approvedPort)
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    this@MainActivity.progress.visibility = View.VISIBLE
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    this@MainActivity.progress.visibility = View.GONE
                    hint.text = "تم التعرف على صفحة AL-YAHYAWI"
                    loadedPortal = true
                }
            }
        }

        root.addView(header)
        root.addView(progress, LinearLayout.LayoutParams(-1, 5))
        root.addView(hint)
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        // Never trust an incoming deep link or a user-entered URL without checking the portal marker.
        val gateway = findWifiGateway()
        if (gateway != null) {
            verifyAndOpen(gateway)
        } else {
            showRejected("اتصل أولاً بشبكة Wi-Fi التي تستخدم صفحة AL-YAHYAWI.")
        }
    }

    private fun findWifiGateway(): String? {
        return try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return null
            val caps: NetworkCapabilities = cm.getNetworkCapabilities(network) ?: return null
            if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return null
            val lp = cm.getLinkProperties(network) ?: return null
            val route: RouteInfo = lp.routes.firstOrNull {
                it.isDefaultRoute && it.gateway is Inet4Address
            } ?: return null
            route.gateway?.hostAddress
        } catch (_: Exception) {
            null
        }
    }

    private fun askPortalAddress() {
        val input = EditText(this).apply {
            hint = "عنوان بوابة MikroTik (اختياري)"
            setSingleLine(true)
            setText(findWifiGateway() ?: "")
        }
        AlertDialog.Builder(this)
            .setTitle("فحص صفحة AL-YAHYAWI")
            .setMessage("سيتم فحص المعرف قبل فتح أي صفحة. العنوان اليدوي لا يتجاوز فحص المعرف.")
            .setView(input)
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("فحص") { _, _ ->
                val value = input.text.toString().trim()
                val host = value.removePrefix("http://").removePrefix("https://")
                    .substringBefore("/").substringBefore(":")
                if (host.isNotBlank()) verifyAndOpen(host)
                else showRejected("أدخل عنوان بوابة صحيحاً.")
            }.show()
    }

    private fun verifyAndOpen(hostOrIp: String) {
        val host = hostOrIp.trim()
        if (host.isBlank() || host.any { it == '/' || it == '?' || it == '#' || it == '@' }) {
            showRejected("عنوان البوابة غير صالح.")
            return
        }
        this@MainActivity.progress.visibility = View.VISIBLE
        web.visibility = View.GONE
        loadedPortal = false
        hint.text = "يتحقق من معرف AL-YAHYAWI قبل فتح الصفحة..."
        worker.execute {
            val result = probePortal(host)
            mainHandler.post {
                this@MainActivity.progress.visibility = View.GONE
                if (isFinishing || isDestroyed) return@post
                if (result != null) {
                    approvedHost = result.host
                    approvedPort = result.port
                    hint.text = "تم التحقق من صفحة AL-YAHYAWI"
                    web.visibility = View.VISIBLE
                    web.loadUrl(result.toString())
                } else {
                    approvedHost = null
                    approvedPort = -1
                    showRejected("هذه الصفحة ليست صفحة AL-YAHYAWI المعتمدة. لم يتم فتحها.")
                }
            }
        }
    }

    private fun probePortal(host: String): URL? {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network: Network = cm.activeNetwork ?: return null
        val candidates = listOf("http://$host/index.html", "http://$host/")

        for (candidate in candidates) {
            var current = URL(candidate)
            for (redirectCount in 0..4) {
                if (current.host != host || current.protocol != "http") break

                val connection = try {
                    network.openConnection(current) as HttpURLConnection
                } catch (_: Exception) {
                    break
                }

                var redirect: URL? = null
                var approved: URL? = null
                try {
                    connection.connectTimeout = 5000
                    connection.readTimeout = 5000
                    connection.instanceFollowRedirects = false
                    connection.setRequestProperty("User-Agent", "AL-YAHYAWI-Android/1")
                    val code = connection.responseCode

                    if (code in 300..399) {
                        val location = connection.getHeaderField("Location")
                        if (!location.isNullOrBlank()) {
                            val next = URL(current, location)
                            if (next.host == host && next.protocol == "http") redirect = next
                        }
                    } else if (code in 200..299) {
                        val type = connection.contentType ?: ""
                        if (type.contains("text/html", ignoreCase = true)) {
                            val bytes = connection.inputStream.use { readBounded(it, MAX_HTML_BYTES) }
                            if (bytes.size <= MAX_HTML_BYTES) {
                                val html = bytes.toString(Charsets.UTF_8)
                                if (hasPortalMarker(html)) approved = current
                            }
                        }
                    }
                } catch (_: Exception) {
                    // A failed request is not evidence that the portal is compatible.
                } finally {
                    connection.disconnect()
                }

                if (approved != null) return approved
                if (redirect != null) current = redirect else break
            }
        }
        return null
    }
    private fun readBounded(input: java.io.InputStream, limit: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > limit) return ByteArray(limit + 1)
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private fun hasPortalMarker(html: String): Boolean {
        val metaTags = Regex("<meta[^>]*>", RegexOption.IGNORE_CASE).findAll(html)
        var foundId = false
        var foundProtocol = false
        for (match in metaTags) {
            val attrs = Regex("""([a-zA-Z-]+)[ ]*=[ ]*["']([^"']*)["']""")
                .findAll(match.value).associate { it.groupValues[1].lowercase() to it.groupValues[2] }
            when (attrs["name"]?.lowercase()) {
                "al-yahyawi-portal" -> foundId = attrs["content"] == PORTAL_ID
                "al-yahyawi-protocol" -> foundProtocol = attrs["content"] == PORTAL_PROTOCOL
            }
        }
        return foundId && foundProtocol
    }

    private fun showRejected(message: String) {
        approvedHost = null
        approvedPort = -1
        loadedPortal = false
        if (::web.isInitialized) {
            web.stopLoading()
            web.loadUrl("about:blank")
            web.visibility = View.GONE
        }
        if (::hint.isInitialized) hint.text = message
        if (::progress.isInitialized) this@MainActivity.progress.visibility = View.GONE
    }

    override fun onBackPressed() {
        if (::web.isInitialized && loadedPortal && web.canGoBack()) web.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        worker.shutdownNow()
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }
}
