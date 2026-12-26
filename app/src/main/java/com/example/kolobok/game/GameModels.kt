package com.example.kolobok.game

enum class Biome(val title: String) {
    IZBA_PROLOGUE("Изба: Пролог"),
    VILLAGE("Деревня"),
    FOREST("Лес"),
    SWAMP("Болото"),
    CAVE("Пещера"),
    MOUNTAIN("Огненная гора"),
    SUNSET_FINALE("Дорога в закат")
}

data class LevelConfig(
    val number: Int,
    val biome: Biome,
    val targetDistance: Float,
    val speed: Float,
    val hasEnemyPuzzle: Boolean
)

data class Puzzle(
    val enemyName: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

object GameContent {
    val levels: List<LevelConfig> = (1..25).map { num ->
        val biome = when (num) {
            in 1..4 -> Biome.VILLAGE
            in 5..9 -> Biome.FOREST
            in 10..14 -> Biome.SWAMP
            in 15..19 -> Biome.CAVE
            in 20..24 -> Biome.MOUNTAIN
            else -> Biome.SUNSET_FINALE
        }
        LevelConfig(
            number = num,
            biome = biome,
            targetDistance = if (num == 25) 1200f else 2200f + num * 180f,
            speed = if (num == 25) 240f else 360f + num * 14f,
            hasEnemyPuzzle = num in listOf(4, 7, 9, 12, 14, 17, 19, 22, 24)
        )
    }

    private val puzzlePool = listOf(
        Puzzle("Лиса", "Без окон, без дверей, полна горница людей?", listOf("Огурец", "Изба", "Печь"), 0),
        Puzzle("Волк", "Сколько будет 7 × 6 − 12?", listOf("30", "32", "28"), 0),
        Puzzle("Баба Яга", "На чём летает Яга по сказкам?", listOf("В ступе", "На санях", "На плоту"), 0),
        Puzzle("Медведь", "Что лишнее в ряду?", listOf("Волк", "Заяц", "Самовар"), 2),
        Puzzle("Страж пещеры", "Какое число продолжит ряд: 2, 4, 8, 16, ?", listOf("24", "32", "30"), 1)
    )

    fun randomPuzzle(enemyName: String): Puzzle {
        val base = puzzlePool.random()
        return base.copy(enemyName = enemyName)
    }
}
