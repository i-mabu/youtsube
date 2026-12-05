package jp.mabu.youtsube

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

// ========================================
// 📄 詳細画面
// ========================================
class DetailActivity : Activity() {

    companion object { const val EXTRA_ID = "channel_id" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ch = Channels.findById(intent.getStringExtra(EXTRA_ID) ?: "")
        if (ch == null) { finish(); return }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(Color.rgb(18, 18, 24))
        }
        fun label(text: String, size: Float = 15f, color: Int = Color.WHITE) =
            TextView(this).apply { this.text = text; textSize = size; setTextColor(color); setPadding(0, dp(4), 0, dp(4)) }

        root.addView(label(ch.name, 24f))
        if (ch.handle.isNotBlank()) root.addView(label(ch.handle, 14f, Color.rgb(180, 180, 190)))
        root.addView(label("ジャンル: ${ch.genre.label}"))
        root.addView(label("グループ: ${ch.group.label}"))
        root.addView(label("特徴: ${ch.displayNote()}"))
        if (ch.playlistVideoCount != null) {
            root.addView(label("収録プレイリスト: ${ch.playlistVideoCount}本"))
        } else {
            root.addView(label("収録プレイリスト: 共通プレイリスト（${ch.group.label}）に収録"))
        }

        val favButton = Button(this).apply {
            fun sync() { text = if (ch.id in FavoritesStore.load(this@DetailActivity)) "⭐ お気に入り解除" else "☆ お気に入りに追加" }
            sync()
            setOnClickListener {
                val now = FavoritesStore.toggle(this@DetailActivity, ch.id)
                Toast.makeText(this@DetailActivity, if (now) "お気に入りに追加しました" else "お気に入りを解除しました", Toast.LENGTH_SHORT).show()
                sync()
            }
        }
        root.addView(favButton)

        root.addView(Button(this).apply {
            text = "YouTubeでプレイリストを開く"
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ch.playlistUrl())))
            }
        })
        root.addView(Button(this).apply {
            text = "戻る"
            setOnClickListener { finish() }
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
