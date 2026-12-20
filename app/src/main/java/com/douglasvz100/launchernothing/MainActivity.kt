package com.douglasvz100.launchernothing

import android.appwidget.AppWidgetHost
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val hostId = 1024
    private lateinit var appWidgetHost: AppWidgetHost
    private lateinit var homeContainer: FrameLayout
    private lateinit var appDrawer: ListView
    private lateinit var gestureDetector: GestureDetector

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appWidgetHost = AppWidgetHost(this, hostId)

        val root = FrameLayout(this).apply {
            setBackgroundColor(0xFF0E0E10.toInt())
        }

        homeContainer = FrameLayout(this)
        appDrawer = ListView(this).apply {
            setBackgroundColor(0xFF141416.toInt())
            visibility = View.GONE
        }

        root.addView(homeContainer)
        root.addView(appDrawer)
        setContentView(root)

        loadAppsIntoDrawer()

        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                val startY = e1?.y ?: return false
                val deltaY = e2.y - startY
                if (deltaY > 120 && appDrawer.visibility == View.GONE) {
                    appDrawer.visibility = View.VISIBLE
                    return true
                }
                if (deltaY < -120 && appDrawer.visibility == View.VISIBLE) {
                    appDrawer.visibility = View.GONE
                    return true
                }
                return false
            }
        })

        homeContainer.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    private fun loadAppsIntoDrawer() {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveList = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val apps = resolveList
            .map { it.loadLabel(packageManager).toString() to it.activityInfo.packageName }
            .distinctBy { it.second }
            .sortedBy { it.first.lowercase() }

        appDrawer.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            apps.map { it.first }
        )

        appDrawer.setOnItemClickListener { _, _, position, _ ->
            val pkg = apps[position].second
            packageManager.getLaunchIntentForPackage(pkg)?.let { launchIntent ->
                startActivity(launchIntent)
                appDrawer.visibility = View.GONE
            }
        }
    }

    override fun onStart() {
        super.onStart()
        appWidgetHost.startListening()
    }

    override fun onStop() {
        super.onStop()
        appWidgetHost.stopListening()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (appDrawer.visibility == View.VISIBLE) {
            appDrawer.visibility = View.GONE
        } else {
            super.onBackPressed()
        }
    }
}
