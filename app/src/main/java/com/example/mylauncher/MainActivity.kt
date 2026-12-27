package com.example.mylauncher

import android.app.ActivityOptions
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class AppInfo(val label: String, val packageName: String, val icon: Drawable)

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val apps = loadInstalledApps()
        val recycler = findViewById<RecyclerView>(R.id.appsGrid)
        recycler.layoutManager = GridLayoutManager(this, 4)
        recycler.adapter = AppAdapter(apps) { app, view ->
            val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
            if (launchIntent != null) {
                val options = ActivityOptions.makeCustomAnimation(
                    this,
                    R.anim.app_open_enter,
                    R.anim.app_open_exit
                )
                startActivity(launchIntent, options.toBundle())
            }
        }
    }

    private fun loadInstalledApps(): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val pm = packageManager
        return pm.queryIntentActivities(intent, 0)
            .map {
                AppInfo(
                    label = it.loadLabel(pm).toString(),
                    packageName = it.activityInfo.packageName,
                    icon = it.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    override fun onBackPressed() {}
}

class AppAdapter(
    private val items: List<AppInfo>,
    private val onClick: (AppInfo, View) -> Unit
) : RecyclerView.Adapter<AppAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.appIcon)
        val label: TextView = v.findViewById(R.id.appLabel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val app = items[position]
        holder.label.text = app.label
        holder.icon.setImageDrawable(app.icon)
        holder.itemView.setOnClickListener { view ->
            view.animate()
                .scaleX(0.9f).scaleY(0.9f)
                .setDuration(70)
                .withEndAction {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
                    onClick(app, view)
                }.start()
        }
    }

    override fun getItemCount(): Int = items.size
}
