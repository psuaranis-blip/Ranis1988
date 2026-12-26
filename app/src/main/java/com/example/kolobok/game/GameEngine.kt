package com.example.kolobok.game

data class Obstacle(
    val id: Int,
    var x: Float,
    val width: Float,
    val height: Float,
    val kind: String,
    val triggersPuzzle: Boolean = false
)

data class GameState(
    val levelIndex: Int = 0,
    val distance: Float = 0f,
    val score: Int = 0,
    val highScore: Int = 3280,
    val lives: Int = 3,
    val kolobokY: Float = 0f,
    val velocityY: Float = 0f,
    val isRolling: Boolean = false,
    val jumpsUsed: Int = 0,
    val obstacles: List<Obstacle> = emptyList(),
    val activePuzzle: Puzzle? = null,
    val isGameOver: Boolean = false,
    val isFinished: Boolean = false
)

class GameEngine {
    private val gravity = 2400f
    private val jumpImpulse = -920f
    private val obstacles = mutableListOf<Obstacle>()
    private var spawnTimer = 0f
    private var nextId = 1

    fun reset() {
        obstacles.clear()
        spawnTimer = 0f
    }

    fun step(state: GameState, dt: Float, onHit: () -> Unit = {}): GameState {
        if (state.activePuzzle != null || state.isGameOver || state.isFinished) return state

        val level = GameContent.levels[state.levelIndex]
        val newDistance = state.distance + level.speed * dt

        var vy = state.velocityY + gravity * dt
        var y = state.kolobokY + vy * dt
        var jumpsUsed = state.jumpsUsed
        if (y >= 0f) {
            y = 0f
            vy = 0f
            jumpsUsed = 0
        }

        spawnTimer -= dt
        if (level.biome != Biome.SUNSET_FINALE && spawnTimer <= 0f) {
            spawnTimer = 1.2f + (0..7).random() * 0.1f
            val kind = when (level.biome) {
                Biome.VILLAGE -> listOf("pig", "hay", "pit").random()
                Biome.FOREST -> listOf("hare", "wolf", "bear_quad", "fox").random()
                Biome.SWAMP -> listOf("frog", "hummock", "yaga").random()
                Biome.CAVE -> listOf("bat", "boulder", "stalactite").random()
                Biome.MOUNTAIN -> listOf("raven", "flame", "dragon").random()
                else -> "hay"
            }
            obstacles += Obstacle(
                id = nextId++,
                x = 1400f,
                width = 84f,
                height = if (kind == "bat") 56f else 84f,
                kind = kind,
                triggersPuzzle = level.hasEnemyPuzzle && kind in listOf("fox", "wolf", "yaga", "dragon")
            )
        }

        var lives = state.lives
        var score = state.score + (dt * 40).toInt()
        var puzzle: Puzzle? = null

        val iterator = obstacles.iterator()
        while (iterator.hasNext()) {
            val obs = iterator.next()
            obs.x -= level.speed * dt
            val hitX = obs.x in 140f..260f
            val hitY = if (obs.kind == "bat") !state.isRolling else y > -obs.height + 24f

            if (hitX && hitY) {
                if (obs.triggersPuzzle) {
                    puzzle = GameContent.randomPuzzle(obs.kind)
                } else {
                    lives -= 1
                    onHit()
                }
                iterator.remove()
            } else if (obs.x < -200f) {
                iterator.remove()
            }
        }

        if (lives <= 0) {
            return state.copy(lives = 0, highScore = maxOf(state.highScore, score), obstacles = emptyList(), isGameOver = true)
        }

        if (newDistance >= level.targetDistance) {
            obstacles.clear()
            if (state.levelIndex + 1 >= GameContent.levels.size) {
                return state.copy(
                    distance = newDistance,
                    score = score + 1000,
                    highScore = maxOf(state.highScore, score + 1000),
                    obstacles = emptyList(),
                    isFinished = true
                )
            }
            return state.copy(
                levelIndex = state.levelIndex + 1,
                distance = 0f,
                score = score + 250,
                highScore = maxOf(state.highScore, score + 250),
                kolobokY = y,
                velocityY = vy,
                jumpsUsed = jumpsUsed,
                obstacles = emptyList()
            )
        }

        return state.copy(
            distance = newDistance,
            score = score,
            highScore = maxOf(state.highScore, score),
            lives = lives,
            kolobokY = y,
            velocityY = vy,
            jumpsUsed = jumpsUsed,
            obstacles = obstacles.map { it.copy() },
            activePuzzle = puzzle
        )
    }

    fun jump(state: GameState): GameState =
        if (state.jumpsUsed < 2) state.copy(velocityY = jumpImpulse, jumpsUsed = state.jumpsUsed + 1) else state
}
