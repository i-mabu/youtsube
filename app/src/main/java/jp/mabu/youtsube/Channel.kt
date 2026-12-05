package jp.mabu.youtsube

// ========================================
// 📺 チャンネルのデータ定義と内蔵データ
// ========================================

/** 絞り込み用ジャンル */
enum class Genre(val label: String) {
    YUKKURI("ゆっくり実況"),
    VTUBER("VTuber"),
    KIRINUKI("切り抜き"),
    JIKKYO("実況"),
}

/** 収録グループ（出どころ） */
enum class Group(val label: String) {
    MAIN("メイン"),
    YUKKURI_HAKKUTSU("ゆっくり実況 発掘"),
    VTUBER_HAKKUTSU("VTuber 発掘"),
}

data class Channel(
    val id: String,
    val name: String,
    val handle: String,
    val genre: Genre,
    val group: Group,
    /** 特徴メモ。不確かな情報は入れず、無い場合は空文字にする */
    val note: String,
    val playlistId: String,
    /** そのプレイリスト全体の収録本数（個人別でない場合は null） */
    val playlistVideoCount: Int?,
) {
    fun playlistUrl(): String = "https://www.youtube.com/playlist?list=$playlistId"
    fun displayNote(): String = if (note.isBlank()) "メモなし" else note
}

object Channels {
    // 共通プレイリスト
    private const val PL_YUKKURI_HAKKUTSU = "PLGgTnw4klxA0"
    private const val PL_VTUBER_HAKKUTSU = "PLCejRPUcdxaI"

    val all: List<Channel> = listOf(
        // ---- メイン6 ----
        Channel("hora-horror", "ほらホラー", "", Genre.YUKKURI, Group.MAIN,
            "ホラーゲームのゆっくり実況。視聴の中心", "PLM-OsOd0GYmU", 41),
        Channel("howaito", "ホワイト", "", Genre.JIKKYO, Group.MAIN,
            "青鬼の倍速動画が中心", "PLcJ_0LBQY16g", 44),
        Channel("kiyo-kirinuki", "キヨ 切り抜き", "@kiyo_kirimoji", Genre.KIRINUKI, Group.MAIN,
            "キヨの切り抜き中心（本人のメインではなく切り抜きで視聴）", "PLWMHDozMeD4A", 40),
        Channel("asumo", "アスモ", "", Genre.JIKKYO, Group.MAIN,
            "", "PLKrakbTChCKA", 43),
        Channel("amamin", "あまみん", "", Genre.JIKKYO, Group.MAIN,
            "旧名: 雨水。「少女達のお泊り実況」シリーズ", "PLUyW-mn1-j7w", 42),
        Channel("ziggle", "ziggle", "Ziggru", Genre.JIKKYO, Group.MAIN,
            "DBD / Friday the 13th / Apex など。チャンネル名は Ziggru", "PLagqVHUZHjOg", 41),
        // ---- ゆっくり実況 発掘 ----
        Channel("asdfgame", "asdfgame", "", Genre.YUKKURI, Group.YUKKURI_HAKKUTSU,
            "ホラーゲームのゆっくり実況。FNAF / 青鬼など", PL_YUKKURI_HAKKUTSU, null),
        Channel("kuukai", "ゆっくりクウカイと言う名の生命体", "", Genre.YUKKURI, Group.YUKKURI_HAKKUTSU,
            "青鬼・臨海学校編のゆっくり実況", PL_YUKKURI_HAKKUTSU, null),
        Channel("futsuu-no-kuma", "ふつうのくま", "", Genre.YUKKURI, Group.YUKKURI_HAKKUTSU,
            "青鬼の全エンド回収で知られるゆっくり実況", PL_YUKKURI_HAKKUTSU, null),
        Channel("kamoroko", "カモロコ", "", Genre.YUKKURI, Group.YUKKURI_HAKKUTSU,
            "新作ホラーを週2回程度投稿する小さなチャンネル", PL_YUKKURI_HAKKUTSU, null),
        Channel("amapon", "あまポン", "", Genre.YUKKURI, Group.YUKKURI_HAKKUTSU,
            "ホラー専門。まとめ動画が一気見向き（あまみんとは別）", PL_YUKKURI_HAKKUTSU, null),
        // ---- VTuber 発掘 ----
        Channel("chibidoki", "chibidoki", "", Genre.VTUBER, Group.VTUBER_HAKKUTSU,
            "VTuber（チビドキ）。ホラー配信は FNAF / The Classrooms など", PL_VTUBER_HAKKUTSU, null),
        Channel("ichinose-uruha", "一ノ瀬うるは", "", Genre.VTUBER, Group.VTUBER_HAKKUTSU,
            "ぶいすぽっ! 所属。ホラーでは 8番出口 など", PL_VTUBER_HAKKUTSU, null),
        Channel("tamanoi-nana", "珠乃井ナナ", "", Genre.VTUBER, Group.VTUBER_HAKKUTSU,
            "にじさんじ所属。地獄銭湯系ホラーを継続して配信", PL_VTUBER_HAKKUTSU, null),
        Channel("zuzu", "ズズちゃんねる", "", Genre.VTUBER, Group.VTUBER_HAKKUTSU,
            "地獄銭湯の長編プレイが中心", PL_VTUBER_HAKKUTSU, null),
        Channel("roren-iroasu", "ローレン・イロアス", "", Genre.VTUBER, Group.VTUBER_HAKKUTSU,
            "にじさんじ所属。地獄系ホラーへのリアクションが強い", PL_VTUBER_HAKKUTSU, null),
    )

    fun findById(id: String): Channel? = all.firstOrNull { it.id == id }
}
