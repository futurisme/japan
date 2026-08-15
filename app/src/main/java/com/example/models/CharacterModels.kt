package com.example.models

enum class MinistryRole(val title: String, val powerBonus: Int, val moneyBonus: Int, val influenceBonus: Int) {
    NONE("Unassigned", 0, 0, 0),
    PRIME_MINISTER("Prime Minister", 15, 10, 20),
    DEFENSE_MINISTER("Defense Minister", 30, -10, 5),
    ECONOMY_MINISTER("Economy Minister", -5, 30, 5),
    FOREIGN_MINISTER("Foreign Minister", 10, 10, 25),
    INTERIOR_MINISTER("Interior Minister", 5, 15, 10)
}

data class Character(
    val id: String,
    val name: String,
    val romanization: String,
    val region: String,
    val age: Int,
    val skillMilitary: Int,
    val skillEconomy: Int,
    val skillDiplomacy: Int,
    var currentRole: MinistryRole = MinistryRole.NONE
)

object CharacterGenerator {
    private val japaneseFamilyNames = listOf(
        "佐藤" to "Sato", "鈴木" to "Suzuki", "高橋" to "Takahashi", "田中" to "Tanaka", 
        "渡辺" to "Watanabe", "伊藤" to "Ito", "山本" to "Yamamoto", "中村" to "Nakamura",
        "小林" to "Kobayashi", "加藤" to "Kato", "吉田" to "Yoshida", "山田" to "Yamada",
        "佐々木" to "Sasaki", "山口" to "Yamaguchi", "松本" to "Matsumoto", "井上" to "Inoue",
        "木村" to "Kimura", "林" to "Hayashi", "斎藤" to "Saito", "清水" to "Shimizu",
        "山崎" to "Yamazaki", "森" to "Mori", "池田" to "Ikeda", "橋本" to "Hashimoto",
        "阿部" to "Abe", "石川" to "Ishikawa", "山下" to "Yamashita", "中島" to "Nakajima"
    )

    private val japaneseGivenNames = listOf(
        "健" to "Ken", "大輔" to "Daisuke", "誠" to "Makoto", "聡" to "Satoshi",
        "隆" to "Takashi", "直樹" to "Naoki", "亮" to "Ryo", "剛" to "Tsuyoshi",
        "翔" to "Sho", "大樹" to "Daiki", "拓哉" to "Takuya", "達也" to "Tatsuya",
        "健太" to "Kenta", "雄大" to "Yudai", "翔太" to "Shota", "健太郎" to "Kentaro",
        "結衣" to "Yui", "彩" to "Aya", "さくら" to "Sakura", "香織" to "Kaori",
        "美咲" to "Misaki", "愛" to "Ai", "舞" to "Mai", "リカ" to "Rika"
    )

    val allCharacters = generateCharacters(240) // Limit to 240 as per user requirement

    private fun generateCharacters(count: Int): List<Character> {
        val regions = listOf("Hokkaido", "Tohoku", "Kanto", "Chubu", "Kansai", "Chugoku", "Shikoku", "Kyushu")
        return (1..count).map {
            val family = japaneseFamilyNames.random()
            val given = japaneseGivenNames.random()
            Character(
                id = "CHAR_$it",
                name = "${family.first} ${given.first}",
                romanization = "${family.second} ${given.second}",
                region = regions[it % regions.size],
                age = (25..75).random(),
                skillMilitary = (1..100).random(),
                skillEconomy = (1..100).random(),
                skillDiplomacy = (1..100).random()
            )
        }
    }
}
