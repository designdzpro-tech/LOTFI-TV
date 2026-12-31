package com.lotfitv.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val categories = listOf(
        "القنوات الإسلامية",
        "beIN SPORTS",
        "الأخبار",
        "القنوات العلمية والتعليمية",
        "القنوات الوثائقية",
        "الرياضة العالمية",
        "قنوات الأفلام",
        "الإعدادات"
    )

    private val sampleChannels = listOf(
        ChannelItem("قناة القرآن الكريم", "القنوات الإسلامية", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        ChannelItem("قناة السنة النبوية", "القنوات الإسلامية", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        ChannelItem("beIN SPORTS 1 HD", "beIN SPORTS", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        ChannelItem("beIN SPORTS 2 HD", "beIN SPORTS", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        ChannelItem("الجزيرة الإخبارية", "الأخبار", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        ChannelItem("ناشيونال جيوغرافيك", "القنوات الوثائقية", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        ChannelItem("قناة العلوم والتكنولوجيا", "القنوات العلمية والتعليمية", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        ChannelItem("SSC SPORTS 1", "الرياضة العالمية", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        ChannelItem("لوتفي سينما HD", "قنوات الأفلام", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8")
    ).filter { ContentFilter.isAllowed(it) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tabsContainer = findViewById<LinearLayout>(R.id.tabsContainer)
        val recycler = findViewById<RecyclerView>(R.id.channelsRecycler)
        val sectionTitle = findViewById<TextView>(R.id.sectionTitle)

        recycler.layoutManager = GridLayoutManager(this, 2)

        fun showCategory(cat: String) {
            sectionTitle.text = cat
            val filtered = if (cat == "الإعدادات") {
                listOf(
                    ChannelItem("إدارة المصادر (M3U / Xtream)", "الإعدادات", ""),
                    ChannelItem("التحكم الأبوي (PIN)", "الإعدادات", ""),
                    ChannelItem("فلترة المحتوى الممنوع: مفعّلة", "الإعدادات", "")
                )
            } else {
                sampleChannels.filter { it.category == cat }
            }
            recycler.adapter = ChannelAdapter(filtered) { item ->
                if (item.streamUrl.isNotEmpty()) {
                    val intent = Intent(this, PlayerActivity::class.java).apply {
                        putExtra("CHANNEL_NAME", item.name)
                        putExtra("STREAM_URL", item.streamUrl)
                    }
                    startActivity(intent)
                }
            }
        }

        categories.forEach { cat ->
            val btn = Button(this).apply {
                text = cat
                isFocusable = true
                setTextColor(getColor(R.color.text_primary))
                setBackgroundResource(R.drawable.tab_selector)
                setPadding(36, 12, 36, 12)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(8, 0, 8, 0) }
                layoutParams = lp
                setOnClickListener { showCategory(cat) }
            }
            tabsContainer.addView(btn)
        }

        showCategory(categories.first())
    }
}

class ChannelAdapter(
    private val items: List<ChannelItem>,
    private val onClick: (ChannelItem) -> Unit
) : RecyclerView.Adapter<ChannelAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.channelName)
        val badge: TextView = view.findViewById(R.id.liveBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_channel, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.title.text = item.name
        holder.badge.visibility = if (item.streamUrl.isNotEmpty()) View.VISIBLE else View.GONE
        holder.itemView.isFocusable = true
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
}
