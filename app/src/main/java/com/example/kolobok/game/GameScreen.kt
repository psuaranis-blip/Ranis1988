package com.example.kolobok.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kolobok.R
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private fun spriteFor(kind: String): Int = when (kind) {
    "pig" -> R.drawable.ic_pig
    "hay" -> R.drawable.ic_hay
    "pit" -> R.drawable.ic_pit
    "hare" -> R.drawable.ic_hare
    "wolf" -> R.drawable.ic_wolf
    "bear_quad" -> R.drawable.ic_bear
    "fox" -> R.drawable.ic_fox
    "frog" -> R.drawable.ic_frog
    "hummock" -> R.drawable.ic_hummock
    "yaga" -> R.drawable.ic_yaga
    "bat" -> R.drawable.ic_bat
    "boulder" -> R.drawable.ic_boulder
    "stalactite" -> R.drawable.ic_stalactite
    "raven" -> R.drawable.ic_raven
    "flame" -> R.drawable.ic_flame
    "dragon" -> R.drawable.ic_dragon
    else -> R.drawable.ic_hay
}

private fun skyColors(biome: Biome): List<Color> = when (biome) {
    Biome.VILLAGE -> listOf(Color(0xFF87CEEB), Color(0xFFFFE5B4))
    Biome.FOREST -> listOf(Color(0xFF2D6A4F), Color(0xFF95D5B2))
    Biome.SWAMP -> listOf(Color(0xFF344E41), Color(0xFFA3B18A))
    Biome.CAVE -> listOf(Color(0xFF14213D), Color(0xFF2B2D42))
    Biome.MOUNTAIN -> listOf(Color(0xFF6A040F), Color(0xFFDC2F02))
    Biome.SUNSET_FINALE -> listOf(Color(0xFFF77F00), Color(0xFFFCBF49))
    Biome.IZBA_PROLOGUE -> listOf(Color(0xFF3D2614), Color(0xFF6F4E37))
}

@Composable
fun GameScreen() {
    val engine = remember { GameEngine() }
    var state by remember { mutableStateOf(GameState()) }
    var showPrologue by remember { mutableStateOf(true) }
    var wheelAngle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(showPrologue, state.activePuzzle, state.isGameOver, state.isFinished) {
        if (!showPrologue) {
            var last = System.nanoTime()
            while (true) {
                delay(16L)
                val now = System.nanoTime()
                val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
                state = engine.step(state, dt)
                wheelAngle = (wheelAngle + dt * 360f) % 360f
            }
        }
    }

    val level = GameContent.levels[state.levelIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(skyColors(if (showPrologue) Biome.IZBA_PROLOGUE else level.biome)))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(84.dp)
                .background(Color(0xFF4A3423))
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Уровень ${level.number}/25 • ${level.biome.title}", color = Color(0xFFFFE5B4), fontWeight = FontWeight.Bold)
            Text("Очки: ${state.score} • ♥ ${state.lives}", color = Color(0xFFFFE5B4), fontWeight = FontWeight.Bold)
        }

        if (!showPrologue) {
            Image(
                painter = painterResource(id = R.drawable.ic_kolobok),
                contentDescription = "Колобок",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 110.dp, bottom = 74.dp)
                    .size(if (state.isRolling) 56.dp else 72.dp)
                    .offset { IntOffset(0, (state.kolobokY * 0.35f).roundToInt()) }
                    .graphicsLayer { rotationZ = wheelAngle }
            )

            state.obstacles.forEach { obs ->
                val bottomPadding = if (obs.kind == "bat" || obs.kind == "raven") 138.dp else 72.dp
                Image(
                    painter = painterResource(id = spriteFor(obs.kind)),
                    contentDescription = obs.kind,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = bottomPadding)
                        .size(72.dp)
                        .offset { IntOffset((obs.x * 0.65f).roundToInt(), 0) }
                )
            }
        }

        if (showPrologue) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kolobok),
                    contentDescription = "Колобок",
                    modifier = Modifier.size(96.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text("Бабушка и дедушка испекли Колобка...", color = Color(0xFFFFE5B4), fontSize = 22.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { showPrologue = false }) { Text("Начать побег") }
            }
        }

        if (!showPrologue && !state.isFinished && !state.isGameOver) {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { state = state.copy(isRolling = !state.isRolling) }) {
                    Text(if (state.isRolling) "ВСТАТЬ" else "КАТИТЬСЯ")
                }
                Button(onClick = { state = engine.jump(state) }) {
                    Text("ПРЫЖОК")
                }
            }
        }

        state.activePuzzle?.let { puzzle ->
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Испытание: ${puzzle.enemyName}") },
                text = {
                    Column {
                        Text(puzzle.question)
                        Spacer(Modifier.height(8.dp))
                        puzzle.options.forEachIndexed { idx, opt ->
                            Button(
                                onClick = {
                                    state = if (idx == puzzle.correctIndex) {
                                        state.copy(activePuzzle = null, score = state.score + 300)
                                    } else {
                                        state.copy(activePuzzle = null, lives = (state.lives - 1).coerceAtLeast(0))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) { Text(opt) }
                        }
                    }
                },
                confirmButton = {}
            )
        }

        if (state.isGameOver) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Колобок не ушёл...", color = Color(0xFFFFB4A2), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { engine.reset(); state = GameState() }) { Text("Начать заново") }
            }
        }

        if (state.isFinished) {
            Column(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Конец игры", color = Color(0xFFFFD57E), fontSize = 36.sp, fontWeight = FontWeight.Bold)
                Text("Продолжение следует", color = Color(0xFFFFE5B4), fontSize = 14.sp)
            }
        }
    }
}
