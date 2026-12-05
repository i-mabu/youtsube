package jp.mabu.youtsube

// ========================================
// 🔍 検索・絞り込みの純ロジック（Android 非依存、単体テスト対象）
// ========================================
object ChannelLogic {

    /** query は名前・ハンドル・メモ・ジャンル名・グループ名を対象に部分一致（大文字小文字を区別しない） */
    fun filter(
        channels: List<Channel>,
        query: String,
        genre: Genre?,
        favoritesOnly: Boolean,
        favoriteIds: Set<String>,
    ): List<Channel> {
        val q = query.trim().lowercase()
        return channels.filter { ch ->
            (genre == null || ch.genre == genre) &&
                (!favoritesOnly || ch.id in favoriteIds) &&
                (q.isEmpty() ||
                    ch.name.lowercase().contains(q) ||
                    ch.handle.lowercase().contains(q) ||
                    ch.note.lowercase().contains(q) ||
                    ch.genre.label.lowercase().contains(q) ||
                    ch.group.label.lowercase().contains(q))
        }
    }

    fun countByGenre(channels: List<Channel>, genre: Genre): Int =
        channels.count { it.genre == genre }
}
