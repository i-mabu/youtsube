package jp.mabu.youtsube

import android.content.Context

// ========================================
// ⭐ お気に入りの端末内保存（SharedPreferences）
// ========================================
object FavoritesStore {
    private const val PREFS = "favorites"
    private const val KEY_IDS = "favorite_ids"

    fun load(context: Context): MutableSet<String> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return (prefs.getStringSet(KEY_IDS, emptySet()) ?: emptySet()).toMutableSet()
    }

    fun save(context: Context, ids: Set<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_IDS, ids.toSet()).apply()
    }

    fun toggle(context: Context, id: String): Boolean {
        val ids = load(context)
        val nowFavorite = if (id in ids) { ids.remove(id); false } else { ids.add(id); true }
        save(context, ids)
        return nowFavorite
    }
}
