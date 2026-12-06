package com.altajnet.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.RouteInfo
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity
import android.view.WindowManager
import java.net.Inet4Address

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var hint: TextView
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
            text = "التاج نت"
            textSize = 18f
            setTextColor(Color.rgb(244, 210, 138))
            gravity = Gravity.CENTER_VERTICAL
        }
        val settings = TextView(this).apply {
            text = "⋮"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(20, 0, 4, 0)
            setOnClickListener { askPortalAddress() }
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(settings)
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
        hint = TextView(this).apply {
            text = "جارٍ الاتصال ببوابة شبكة التاج..."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(12, 6, 12, 6)
            gravity = Gravity.CENTER
        }
        web = WebView(this).apply {
            this.settings.javaScriptEnabled = true
            this.settings.domStorageEnabled = true
            this.settings.databaseEnabled = true
            this.settings.loadsImagesAutomatically = true
            this.settings.useWideViewPort = true
            this.settings.loadWithOverviewMode = true
            this.settings.javaScriptCanOpenWindowsAutomatically = true
            this.settings.allowFileAccess = true
            this.settings.allowContentAccess = true
            this.settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    this@MainActivity.progress.visibility = View.VISIBLE
                    hint.text = "جاري تحميل صفحة الشبكة"
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    this@MainActivity.progress.visibility = View.GONE
                    hint.text = "شبكة التاج نت"
                    loadedPortal = true
                }
            }
            webChromeClient = WebChromeClient()
        }

        root.addView(header)
        root.addView(progress, LinearLayout.LayoutParams(-1, 5))
        root.addView(hint)
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        val portal = intent?.dataString
        if (!portal.isNullOrBlank() && portal.startsWith("http")) {
            web.loadUrl(portal)
        } else {
            val gateway = findGateway()
            if (gateway != null) {
                web.loadUrl("http://$gateway/login")
            } else {
                hint.text = "لم يتم العثور على بوابة الشبكة. أدخل عنوان بوابة التاج من القائمة."
                web.loadUrl("file:///android_asset/index.html")
            }
        }
    }

    private fun findGateway(): String? {
        return try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network: Network = cm.activeNetwork ?: return null
            val lp: LinkProperties = cm.getLinkProperties(network) ?: return null
            val route: RouteInfo = lp.routes.firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address } ?: return null
            val gateway = route.gateway ?: return null
            gateway.hostAddress
        } catch (_: Exception) { null }
    }

    private fun askPortalAddress() {
        val input = EditText(this).apply {
            hint = "مثال: http://192.168.88.1/login"
            setSingleLine(true)
            setText(findGateway()?.let { "http://$it/login" } ?: "")
        }
        AlertDialog.Builder(this)
            .setTitle("عنوان بوابة شبكة التاج")
            .setView(input)
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("فتح") { _, _ ->
                var value = input.text.toString().trim()
                if (value.isNotEmpty()) {
                    if (!value.startsWith("http://") && !value.startsWith("https://")) value = "http://$value"
                    if (!value.endsWith("/login") && !value.endsWith("/")) value += "/login"
                    web.loadUrl(value)
                }
            }.show()
    }

    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }
}
