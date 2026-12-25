import jp.mabu.youtsube.ChannelLogic
import jp.mabu.youtsube.Channels
import jp.mabu.youtsube.Genre

// 🧪 ようつべの純ロジック単体テスト (Android 非依存クラスのみ)
// 実行: tests/run-tests.sh
object TestMain {
    private var passed = 0
    private fun verify(cond: Boolean, name: String) {
        if (!cond) throw AssertionError("FAILED: $name")
        passed++; println("ok: $name")
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // 💡 内蔵データ: 指示で列挙された 6 + 5 + 5 = 16 チャンネル
        verify(Channels.all.size == 16, "チャンネル数は16 (列挙分)")
        verify(Channels.all.map { it.id }.toSet().size == Channels.all.size, "idは一意")
        verify(Channels.all.all { it.playlistId.isNotBlank() }, "全員プレイリストIDあり")
        verify(Channels.findById("hora-horror")?.playlistId == "PLM-OsOd0GYmU", "ほらホラーのプレイリスト")
        verify(Channels.findById("amamin")?.note?.contains("雨水") == true, "あまみんは旧名・雨水を含む")
        verify(Channels.findById("asumo")?.displayNote() == "メモなし", "メモ無しは「メモなし」表示")

        // 💡 ジャンル件数
        verify(ChannelLogic.countByGenre(Channels.all, Genre.YUKKURI) == 6, "ゆっくり実況は6")
        verify(ChannelLogic.countByGenre(Channels.all, Genre.VTUBER) == 5, "VTuberは5")
        verify(ChannelLogic.countByGenre(Channels.all, Genre.KIRINUKI) == 1, "切り抜きは1")
        verify(ChannelLogic.countByGenre(Channels.all, Genre.JIKKYO) == 4, "実況は4")

        // 💡 絞り込み・検索・お気に入り
        verify(ChannelLogic.filter(Channels.all, "", Genre.VTUBER, false, emptySet()).size == 5, "VTuber絞り込み")
        verify(ChannelLogic.filter(Channels.all, "青鬼", null, false, emptySet()).isNotEmpty(), "メモ検索「青鬼」")
        verify(ChannelLogic.filter(Channels.all, "kiyo", null, false, emptySet()).size == 1, "ハンドル検索")
        verify(ChannelLogic.filter(Channels.all, "", null, true, setOf("ziggle")).map { it.id } == listOf("ziggle"), "お気に入りのみ")
        verify(ChannelLogic.filter(Channels.all, "存在しない名前", null, false, emptySet()).isEmpty(), "該当なしは空")

        // 💡 URL生成
        verify(Channels.findById("ziggle")?.playlistUrl() ==
            "https://www.youtube.com/playlist?list=PLagqVHUZHjOg", "プレイリストURL")

        // 🧪 検証が1件も実行されずに成功扱いになるのを防ぐ
        if (passed == 0) throw AssertionError("FAILED: no checks were executed")
        println("ALL TESTS PASSED: $passed checks")
    }
}
