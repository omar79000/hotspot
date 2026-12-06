package com.altajnet.universal

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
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
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var hint: TextView
    private val worker = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var loadedPage = false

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
            text = "HOTSPOT UNIVERSAL"
            textSize = 17f
            setTextColor(Color.rgb(244, 210, 138))
            gravity = Gravity.CENTER_VERTICAL
        }
        val addressButton = TextView(this).apply {
            text = "فتح عنوان"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(16, 8, 4, 8)
            setOnClickListener { askPageAddress() }
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(addressButton)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
        hint = TextView(this).apply {
            text = "يتحقق من صفحة تسجيل الدخول في الشبكة..."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(12, 8, 12, 8)
            gravity = Gravity.CENTER
        }
        web = WebView(this).apply {
            settings.apply {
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
            visibility = View.GONE
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val target = request?.url ?: return true
                    // Support portals that hand off to a separate login/payment host,
                    // while refusing executable or local-file schemes.
                    return target.scheme !in listOf("http", "https")
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    this@MainActivity.progress.visibility = View.VISIBLE
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    this@MainActivity.progress.visibility = View.GONE
                    hint.text = "صفحة الشبكة مفتوحة — قد تختلف طريقة الدخول حسب مزود الخدمة."
                    loadedPage = true
                }
            }
        }

        root.addView(header)
        root.addView(progress, LinearLayout.LayoutParams(-1, 5))
        root.addView(hint)
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        val gateway = findWifiGateway()
        if (gateway == null) {
            showMessage("اتصل بشبكة Wi-Fi أولاً، ثم أعد المحاولة أو أدخل عنوان صفحة الدخول يدوياً.")
        } else {
            discoverPortal(gateway)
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

    private fun askPageAddress() {
        val input = EditText(this).apply {
            hint = "http://عنوان-صفحة-الدخول"
            setSingleLine(true)
            setText(findWifiGateway()?.let { "http://$it/" } ?: "")
        }
        AlertDialog.Builder(this)
            .setTitle("عنوان صفحة الهوتسبوت")
            .setMessage("أدخل رابط صفحة تسجيل الدخول التي أعطتك إياها الشبكة. لا يشترط وجود أي معرف أو علامة خاصة.")
            .setView(input)
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("فتح") { _, _ ->
                val raw = input.text.toString().trim()
                val normalized = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "http://$raw"
                try {
                    val url = URL(normalized)
                    if (url.protocol !in listOf("http", "https") || url.host.isBlank()) {
                        showMessage("الرابط غير صالح. استخدم عنوان HTTP أو HTTPS.")
                    } else {
                        openPage(url)
                    }
                } catch (_: Exception) {
                    showMessage("تعذر فهم العنوان. تحقق من الرابط ثم حاول مجدداً.")
                }
            }.show()
    }

    private fun discoverPortal(gateway: String) {
        setBusy(true, "يبحث عن تحويل صفحة الدخول...")
        worker.execute {
            val detected = detectCaptivePortal(gateway)
            mainHandler.post {
                if (isFinishing || isDestroyed) return@post
                setBusy(false, "")
                if (detected != null) {
                    openPage(detected)
                } else {
                    showMessage("لم يتم اكتشاف تحويل تلقائي. بعض الشبكات لا تعلن صفحة الدخول تلقائياً؛ اضغط «فتح عنوان» وأدخل رابط الصفحة أو عنوان البوابة.")
                }
            }
        }
    }

    private fun detectCaptivePortal(gateway: String): URL? {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network: Network = cm.activeNetwork ?: return null
        val probes = listOf(
            "http://connectivitycheck.gstatic.com/generate_204",
            "http://clients3.google.com/generate_204",
            "http://www.msftconnecttest.com/connecttest.txt",
            "http://$gateway/"
        )

        for (probe in probes) {
            var current = try { URL(probe) } catch (_: Exception) { continue }
            for (redirectCount in 0..5) {
                val connection = try {
                    network.openConnection(current) as HttpURLConnection
                } catch (_: Exception) {
                    break
                }
                var next: URL? = null
                var htmlAtGateway = false
                try {
                    connection.connectTimeout = 5000
                    connection.readTimeout = 5000
                    connection.instanceFollowRedirects = false
                    connection.setRequestProperty("User-Agent", "HotspotUniversal/1.0")
                    val code = connection.responseCode
                    if (code in 300..399) {
                        val location = connection.getHeaderField("Location")
                        if (!location.isNullOrBlank()) {
                            val candidate = URL(current, location)
                            if (candidate.protocol == "http" || candidate.protocol == "https") next = candidate
                        }
                    } else if (code in 200..299 && current.host == gateway) {
                        val type = connection.contentType ?: ""
                        htmlAtGateway = type.contains("text/html", ignoreCase = true)
                    }
                } catch (_: Exception) {
                    // A failed probe is inconclusive; try the next standard probe.
                } finally {
                    connection.disconnect()
                }

                if (next != null) {
                    if (next.host != current.host || next.path != current.path || next.query != current.query) return next
                    current = next
                } else {
                    if (htmlAtGateway) return current
                    break
                }
            }
        }
        return null
    }

    private fun openPage(url: URL) {
        if (url.protocol !in listOf("http", "https")) {
            showMessage("يسمح فقط بروابط HTTP وHTTPS.")
            return
        }
        loadedPage = false
        hint.text = "يتم فتح صفحة الشبكة..."
        progress.visibility = View.VISIBLE
        web.visibility = View.VISIBLE
        web.loadUrl(url.toString())
    }

    private fun setBusy(busy: Boolean, message: String) {
        progress.visibility = if (busy) View.VISIBLE else View.GONE
        if (message.isNotBlank()) hint.text = message
    }

    private fun showMessage(message: String) {
        hint.text = message
        if (::web.isInitialized && !loadedPage) web.visibility = View.GONE
        if (::progress.isInitialized) progress.visibility = View.GONE
    }

    override fun onBackPressed() {
        if (::web.isInitialized && loadedPage && web.canGoBack()) web.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        worker.shutdownNow()
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }
}
