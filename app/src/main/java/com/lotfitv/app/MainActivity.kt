package com.lotfitv.app

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.net.URL
import kotlin.concurrent.thread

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

    private val defaultChannels = listOf(
        // ================= القنوات الإسلامية =================
        ChannelItem("القرآن الكريم (مكة المكرمة)", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("السنة النبوية (المدينة المنورة)", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("القرآن الكريم الجزائرية", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("إقرأ", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الرسالة", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("المجد للقرآن الكريم", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("المجد للحديث النبوي", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("المجد العامة", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الناس", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الرحمة", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("زاد العلمية", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الندى", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("صفا", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("وصال", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("مكة", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("طيبة", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الإيمان", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الأنيس الجزائرية", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("نور الهدى", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("أزهرى", "القنوات الإسلامية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),

        // ================= قنوات beIN SPORTS =================
        ChannelItem("beIN SPORTS News", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 1 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 2 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 3 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 4 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 5 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 6 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 7 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 8 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 9 HD", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS XTRA 1", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS XTRA 2", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS XTRA 3", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS MAX 1", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS MAX 2", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS MAX 3", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS MAX 4", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS MAX 5", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS MAX 6", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 1 English", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 2 English", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 1 French", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 2 French", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 3 French", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS 4K", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("beIN SPORTS NBA", "beIN SPORTS", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),

        // ================= الأخبار =================
        ChannelItem("الجزيرة", "الأخبار", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الجزيرة مباشر", "الأخبار", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الجزائرية الإخبارية", "الأخبار", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الشروق نيوز", "الأخبار", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("النهار TV", "الأخبار", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("العربية", "الأخبار", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("سكاي نيوز عربية", "الأخبار", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("فرانس 24 عربي", "الأخبار", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),

        // ================= القنوات العلمية والتعليمية =================
        ChannelItem("مدرستنا", "القنوات العلمية والتعليمية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("العلمية", "القنوات العلمية والتعليمية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الجزائرية المعرفة", "القنوات العلمية والتعليمية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),

        // ================= القنوات الوثائقية =================
        ChannelItem("الجزيرة الوثائقية", "القنوات الوثائقية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("ناشيونال جيوغرافيك أبوظبي", "القنوات الوثائقية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("DW الوثائقية", "القنوات الوثائقية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الوثائقية", "القنوات الوثائقية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),

        // ================= الرياضة العالمية =================
        ChannelItem("الكأس 1", "الرياضة العالمية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("الكأس 2", "الرياضة العالمية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("SSC 1 HD", "الرياضة العالمية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("SSC 2 HD", "الرياضة العالمية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("أبوظبي الرياضية 1", "الرياضة العالمية", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),

        // ================= قنوات الأفلام =================
        ChannelItem("MBC 2", "قنوات الأفلام", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("MBC Action", "قنوات الأفلام", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4"),
        ChannelItem("MBC Max", "قنوات الأفلام", "https://ia800201.us.archive.org/22/items/BigBuckBunny_175/content/BigBuckBunny_175.mp4")
    )

    private var allChannels: MutableList<ChannelItem> = mutableListOf()
    private lateinit var recycler: RecyclerView
    private lateinit var sectionTitle: TextView
    private var currentCategory: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tabsContainer = findViewById<LinearLayout>(R.id.tabsContainer)
        recycler = findViewById(R.id.channelsRecycler)
        sectionTitle = findViewById(R.id.sectionTitle)

        recycler.layoutManager = GridLayoutManager(this, 2)

        allChannels = defaultChannels.filter { runCatching { ContentFilter.isAllowed(it) }.getOrDefault(true) }.toMutableList()

        val savedM3uUrl = getSharedPreferences("lotfitv_prefs", Context.MODE_PRIVATE)
            .getString("m3u_url", "") ?: ""
        if (savedM3uUrl.isNotEmpty()) {
            fetchM3uPlaylist(savedM3uUrl, silent = true)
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

    private fun showCategory(cat: String) {
        currentCategory = cat
        sectionTitle.text = cat
        val filtered = if (cat == "الإعدادات") {
            listOf(
                ChannelItem("إدارة المصادر (M3U / Xtream)", "الإعدادات", ""),
                ChannelItem("التحكم الأبوي (PIN)", "الإعدادات", ""),
                ChannelItem("فلترة المحتوى الممنوع: مفعّلة", "الإعدادات", "")
            )
        } else {
            allChannels.filter { it.category == cat }
        }

        recycler.adapter = ChannelAdapter(filtered) { item ->
            if (cat == "الإعدادات" && item.name.contains("M3U")) {
                showM3uDialog()
            } else if (item.streamUrl.isNotEmpty()) {
                val intent = Intent(this, PlayerActivity::class.java).apply {
                    putExtra("CHANNEL_NAME", item.name)
                    putExtra("STREAM_URL", item.streamUrl)
                }
                startActivity(intent)
            }
        }
    }

    private fun showM3uDialog() {
        val prefs = getSharedPreferences("lotfitv_prefs", Context.MODE_PRIVATE)
        val input = EditText(this).apply {
            hint = "https://example.com/playlist.m3u"
            setText(prefs.getString("m3u_url", ""))
            setPadding(40, 30, 40, 30)
        }

        AlertDialog.Builder(this)
            .setTitle("إضافة رابط قائمة M3U")
            .setMessage("الصق رابط ملف القنوات (.m3u أو .m3u8) ليتم تحميل جميع القنوات تلقائياً:")
            .setView(input)
            .setPositiveButton("تحميل وحفظ") { _, _ ->
                val url = input.text.toString().trim()
                if (url.isNotEmpty()) {
                    prefs.edit().putString("m3u_url", url).apply()
                    fetchM3uPlaylist(url, silent = false)
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun fetchM3uPlaylist(urlString: String, silent: Boolean) {
        if (!silent) {
            Toast.makeText(this, "جاري تحميل قائمة القنوات...", Toast.LENGTH_SHORT).show()
        }
        thread {
            try {
                val content = URL(urlString).readText()
                val parsed = parseM3u(content)
                runOnUiThread {
                    if (parsed.isNotEmpty()) {
                        allChannels = parsed.filter { runCatching { ContentFilter.isAllowed(it) }.getOrDefault(true) }.toMutableList()
                        showCategory(currentCategory)
                        if (!silent) {
                            Toast.makeText(this, "تم تحميل ${allChannels.size} قناة بنجاح!", Toast.LENGTH_LONG).show()
                        }
                    } else if (!silent) {
                        Toast.makeText(this, "لم يتم العثور على قنوات في الرابط", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!silent) {
                        Toast.makeText(this, "خطأ في الاتصال بالرابط: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun parseM3u(content: String): List<ChannelItem> {
        val list = mutableListOf<ChannelItem>()
        val lines = content.lines()
        var currentName = ""

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.startsWith("#EXTINF:")) {
                currentName = line.substringAfterLast(",", "").trim()
            } else if (line.startsWith("http://") || line.startsWith("https://")) {
                if (currentName.isNotEmpty()) {
                    val rawGroup = line.lowercase()
                    val group = when {
                        rawGroup.contains("bein") -> "beIN SPORTS"
                        rawGroup.contains("islam") || rawGroup.contains("quran") || rawGroup.contains("إسلام") || rawGroup.contains("قرآن") -> "القنوات الإسلامية"
                        rawGroup.contains("news") || rawGroup.contains("أخبار") || rawGroup.contains("اخبار") -> "الأخبار"
                        rawGroup.contains("doc") || rawGroup.contains("وثائق") -> "القنوات الوثائقية"
                        rawGroup.contains("edu") || rawGroup.contains("علم") || rawGroup.contains("تعليم") -> "القنوات العلمية والتعليمية"
                        rawGroup.contains("sport") || rawGroup.contains("رياض") -> "الرياضة العالمية"
                        rawGroup.contains("movie") || rawGroup.contains("film") || rawGroup.contains("أفلام") || rawGroup.contains("افلام") -> "قنوات الأفلام"
                        else -> "الأخبار"
                    }
                    list.add(ChannelItem(currentName, group, line))
                }
                currentName = ""
            }
        }
        return list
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
