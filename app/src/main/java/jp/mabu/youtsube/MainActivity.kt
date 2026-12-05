package jp.mabu.youtsube

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

// ========================================
// 🏠 メイン画面（チャンネル一覧・検索・ジャンル絞り込み・お気に入り）
// ========================================
class MainActivity : Activity() {

    private lateinit var listContainer: LinearLayout
    private lateinit var countLabel: TextView
    private lateinit var searchBox: EditText
    private lateinit var favOnlyBox: CheckBox
    private var selectedGenre: Genre? = null
    private val genreButtons = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(Color.rgb(18, 18, 24))
        }

        root.addView(TextView(this).apply {
            text = "ようつべ"
            textSize = 26f
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "YouTuber情報（オフライン）"
            textSize = 13f
            setTextColor(Color.rgb(180, 180, 190))
        })

        searchBox = EditText(this).apply {
            hint = "名前・メモで検索"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.rgb(150, 150, 160))
            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) = refresh()
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            })
        }
        root.addView(searchBox)

        // ジャンル絞り込み（すべて + 4ジャンル）
        val genreRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addGenreButton(genreRow, "すべて", null)
        for (g in Genre.values()) addGenreButton(genreRow, g.label, g)
        root.addView(ScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(genreRow)
        }.apply { layoutParams = LinearLayout.LayoutParams(-1, -2) })

        favOnlyBox = CheckBox(this).apply {
            text = "お気に入りのみ"
            setTextColor(Color.WHITE)
            setOnCheckedChangeListener { _, _ -> refresh() }
        }
        root.addView(favOnlyBox)

        countLabel = TextView(this).apply { setTextColor(Color.rgb(180, 180, 190)); textSize = 12f }
        root.addView(countLabel)

        listContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(listContainer) }
            .apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) })

        setContentView(root)
        refresh()
    }

    override fun onResume() { super.onResume(); if (::listContainer.isInitialized) refresh() }

    private fun addGenreButton(parent: LinearLayout, label: String, genre: Genre?) {
        val b = Button(this).apply {
            text = label
            setOnClickListener { selectedGenre = genre; refresh() }
        }
        genreButtons.add(b)
        parent.addView(b)
    }

    private fun refresh() {
        val favorites = FavoritesStore.load(this)
        val result = ChannelLogic.filter(
            Channels.all, searchBox.text?.toString() ?: "", selectedGenre,
            favOnlyBox.isChecked, favorites,
        )
        countLabel.text = "${result.size} チャンネル"
        listContainer.removeAllViews()
        if (result.isEmpty()) {
            listContainer.addView(TextView(this).apply {
                text = "該当するチャンネルがありません"
                setTextColor(Color.rgb(180, 180, 190)); setPadding(0, dp(16), 0, 0)
            })
            return
        }
        for (ch in result) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                setBackgroundColor(Color.rgb(34, 34, 44))
                isClickable = true
                setOnClickListener {
                    startActivity(Intent(this@MainActivity, DetailActivity::class.java)
                        .putExtra(DetailActivity.EXTRA_ID, ch.id))
                }
            }
            val star = if (ch.id in favorites) "⭐ " else ""
            row.addView(TextView(this).apply {
                text = star + ch.name + if (ch.handle.isNotBlank()) "（${ch.handle}）" else ""
                textSize = 17f; setTextColor(Color.WHITE)
            })
            row.addView(TextView(this).apply {
                text = "${ch.genre.label} / ${ch.group.label}"
                textSize = 12f; setTextColor(Color.rgb(255, 150, 150))
            })
            row.addView(TextView(this).apply {
                text = ch.displayNote(); textSize = 13f; setTextColor(Color.rgb(200, 200, 210))
            })
            val lp = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(6), 0, dp(6)) }
            listContainer.addView(row, lp)
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
