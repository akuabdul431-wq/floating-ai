package com.rizz.floatingai

import android.annotation.SuppressLint
import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var view: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(1, buildNotif())

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xF00A0A0C.toInt())
            setPadding(8, 8, 8, 8)
        }

        val header = TextView(this).apply {
            text = "✦ Floating AI"
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(20, 14, 20, 14)
            setBackgroundColor(0xFF151518.toInt())
            setOnClickListener { toggleSize() }
        }

        val web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            loadUrl("file:///android_asset/index.html")
        }

        root.addView(header)
        root.addView(web, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT, 1f
        ))

        val w = (resources.displayMetrics.widthPixels * 0.88).toInt()
        val h = (resources.displayMetrics.heightPixels * 0.55).toInt()

        val lp = WindowManager.LayoutParams(
            w, h,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 30; y = 150
        }

        view = root
        wm.addView(root, lp)
    }

    private fun toggleSize() {
        val v = view ?: return
        val lp = v.layoutParams as WindowManager.LayoutParams
        val h = resources.displayMetrics.heightPixels
        lp.height = if (lp.height > h * 0.3) (h * 0.08).toInt() else (h * 0.55).toInt()
        wm.updateViewLayout(v, lp)
    }

    private fun buildNotif(): Notification {
        val ch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val c = NotificationChannel("fai", "Floating AI", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(c)
            "fai"
        } else "fai"
        return Notification.Builder(this, ch)
            .setContentTitle("Floating AI")
            .setContentText("Overlay aktif")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        view?.let { wm.removeView(it) }
    }
}
