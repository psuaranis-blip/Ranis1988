package com.example.kolobok.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kolobok.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ScreenMode { MENU, PROLOGUE, PLAYING }

private val WoodLight = Color(0xFFB87E45)
private val WoodMid = Color(0xFF8B5428)
private val WoodDark = Color(0xFF5A3316)
private val CreamText = Color(0xFFFFEBC8)
private val GoldBorder = Color(0xFFE0A956)

private fun spriteFor(kind: String): Int = when (kind) {
    "pig" -> R.drawable.spr_pig
    "hay" -> R.drawable.spr_hay
    "pit" -> R.drawable.spr_pit
    "hare" -> R.drawable.spr_hare
    "wolf" -> R.drawable.spr_wolf
    "bear_quad" -> R.drawable.spr_bear
    "fox" -> R.drawable.spr_fox
    "frog" -> R.drawable.spr_frog
    "hummock" -> R.drawable.spr_hummock
    "yaga" -> R.drawable.spr_yaga
    "bat" -> R.drawable.spr_yaga
    "boulder" -> R.drawable.spr_hay
    "stalactite" -> R.drawable.spr_hummock
    "raven" -> R.drawable.spr_yaga
    "flame" -> R.drawable.spr_fox
    "dragon" -> R.drawable.spr_bear
    else -> R.drawable.spr_hay
}

private fun backgroundFor(mode: ScreenMode, biome: Biome): Int = when {
    mode == ScreenMode.MENU -> R.drawable.bg_menu
    mode == ScreenMode.PROLOGUE -> R.drawable.bg_prologue
    biome == Biome.FOREST -> R.drawable.bg_forest
    biome == Biome.SWAMP -> R.drawable.bg_swamp
    biome == Biome.SUNSET_FINALE -> R.drawable.bg_sunset
    biome == Biome.CAVE -> R.drawable.bg_swamp
    biome == Biome.MOUNTAIN -> R.drawable.bg_sunset
    else -> R.drawable.bg_village
}

@Composable
private fun WoodButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(WoodLight, WoodMid, WoodDark)))
            .border(2.dp, GoldBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            color = CreamText,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun WoodPanel(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(WoodMid.copy(alpha = 0.90f), WoodDark.copy(alpha = 0.92f))))
            .border(2.dp, GoldBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        content = content
    )
}

@Composable
fun GameScreen() {
    val engine = remember { GameEngine() }
    val sound = remember { SoundEngine() }
    var state by remember { mutableStateOf(GameState()) }
    var mode by remember { mutableStateOf(ScreenMode.MENU) }
    var isPaused by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }
    var showRules by remember { mutableStateOf(false) }
    var wheelAngle by remember { mutableFloatStateOf(0f) }
    var animTime by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        sound.startFolkMusic()
        onDispose { sound.stopFolkMusic() }
    }

    LaunchedEffect(mode, isPaused, state.activePuzzle, state.isGameOver, state.isFinished) {
        if (mode == ScreenMode.PLAYING && !isPaused) {
            var last = System.nanoTime()
            while (true) {
                delay(16L)
                val now = System.nanoTime()
                val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
                state = engine.step(state, dt, onHit = { sound.playHit() })
                wheelAngle = (wheelAngle + dt * 320f) % 360f
                animTime += dt
            }
        } else {
            while (true) {
                delay(32L)
                animTime += 0.032f
            }
        }
    }

    val level = GameContent.levels[state.levelIndex]

    Box(modifier = Modifier.fillMaxSize()) {
        // Акварельные фоны всех сцен (книжная акварель)
        Image(
            painter = painterResource(id = backgroundFor(mode, level.biome)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Резная деревянная рамка по периметру
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(6.dp, WoodDark)
                .padding(4.dp)
                .border(2.dp, GoldBorder)
        )

        when (mode) {
            ScreenMode.MENU -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    WoodPanel(modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp)) {
                        Text(
                            "ПОБЕГ КОЛОБКА",
                            color = CreamText,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp
                        )
                    }

                    // Анимированный Колобок в главном меню (покачивается)
                    val menuBob = (sin(animTime * 3.0) * 10.0).toFloat()
                    Image(
                        painter = painterResource(id = R.drawable.spr_kolobok),
                        contentDescription = "Колобок",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 72.dp)
                            .size(96.dp)
                            .graphicsLayer {
                                translationY = menuBob
                                rotationZ = sin(animTime * 2.0).toFloat() * 8f
                            }
                    )

                    Row(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WoodButton("ПРАВИЛА") { showRules = true }
                        WoodButton("▶ ИГРАТЬ") {
                            sound.playWin()
                            mode = ScreenMode.PROLOGUE
                        }
                        WoodButton("РЕКОРДЫ: ${state.highScore}") {}
                        WoodButton(if (soundOn) "🔊" else "🔇") {
                            soundOn = !soundOn
                            sound.enabled = soundOn
                            if (soundOn) sound.startFolkMusic() else sound.stopFolkMusic()
                        }
                    }
                }
            }

            ScreenMode.PROLOGUE -> {
                Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    WoodPanel(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            "ПРОЛОГ: Бабка и дедка испекли Колобка...",
                            color = CreamText,
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp
                        )
                    }
                    WoodButton("ПРОПУСТИТЬ →", modifier = Modifier.align(Alignment.TopEnd)) {
                        sound.playJump()
                        mode = ScreenMode.PLAYING
                    }
                    WoodButton("НАЧАТЬ ПОБЕГ", modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)) {
                        sound.playWin()
                        mode = ScreenMode.PLAYING
                    }
                }
            }

            ScreenMode.PLAYING -> {
                // Анимированный акварельный Колобок (вращение + подпрыгивание + сжатие при качении)
                val bounce = if (state.kolobokY == 0f) (sin(animTime * 14.0) * 6.0).toFloat() else 0f
                val rollScaleY = if (state.isRolling) 0.72f else 1.0f
                val rollScaleX = if (state.isRolling) 1.15f else 1.0f
                Image(
                    painter = painterResource(id = R.drawable.spr_kolobok),
                    contentDescription = "Колобок",
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 110.dp, bottom = 74.dp)
                        .size(84.dp)
                        .offset { IntOffset(0, (state.kolobokY * 0.35f + bounce).roundToInt()) }
                        .graphicsLayer {
                            rotationZ = wheelAngle
                            scaleX = rollScaleX
                            scaleY = rollScaleY
                        }
                )

                // Анимированные акварельные враги и препятствия
                state.obstacles.forEach { obs ->
                    val isFlying = obs.kind == "bat" || obs.kind == "raven" || obs.kind == "yaga"
                    val isHopping = obs.kind == "hare" || obs.kind == "frog"
                    val isWalking = obs.kind == "wolf" || obs.kind == "bear_quad" || obs.kind == "fox" || obs.kind == "pig"

                    val phase = animTime * (if (isHopping) 8.0 else 5.0) + obs.id * 1.3
                    val animY = when {
                        isFlying -> (sin(phase) * 18.0).toFloat()
                        isHopping -> -kotlin.math.abs(sin(phase) * 28.0).toFloat()
                        isWalking -> (sin(phase * 1.2) * 5.0).toFloat()
                        else -> 0f
                    }
                    val tilt = when {
                        isFlying || isWalking -> (sin(phase) * 6.0).toFloat()
                        else -> 0f
                    }
                    val bottomPadding = if (isFlying) 138.dp else 72.dp

                    Image(
                        painter = painterResource(id = spriteFor(obs.kind)),
                        contentDescription = obs.kind,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = bottomPadding)
                            .size(if (obs.kind == "pit") 92.dp else 84.dp)
                            .offset { IntOffset((obs.x * 0.65f).roundToInt(), animY.roundToInt()) }
                            .graphicsLayer { rotationZ = tilt }
                    )
                }

                // Верхний HUD в деревянном стиле
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WoodPanel {
                        Text(
                            "♥ ${state.lives}   ОЧКИ: ${state.score}   РЕКОРД: ${state.highScore}",
                            color = CreamText,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    WoodPanel {
                        Text(
                            "УРОВЕНЬ ${level.number}: ${level.biome.title.uppercase()}",
                            color = CreamText,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WoodButton(if (isPaused) "▶" else "⏸") { isPaused = !isPaused }
                        WoodButton(if (soundOn) "🔊" else "🔇") {
                            soundOn = !soundOn
                            sound.enabled = soundOn
                            if (soundOn) sound.startFolkMusic() else sound.stopFolkMusic()
                        }
                    }
                }

                if (!state.isFinished && !state.isGameOver) {
                    Row(
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 24.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WoodButton(if (state.isRolling) "ВСТАТЬ" else "КАТИТЬСЯ") {
                            sound.playRoll()
                            state = state.copy(isRolling = !state.isRolling)
                        }
                        WoodButton("ПРЫЖОК ↗") {
                            sound.playJump()
                            state = engine.jump(state)
                        }
                    }
                }
            }
        }

        if (showRules) {
            AlertDialog(
                onDismissRequest = { showRules = false },
                containerColor = WoodDark,
                title = { Text("Правила игры", color = CreamText, fontFamily = FontFamily.Serif) },
                text = {
                    Text(
                        "Помоги Колобку убежать через 25 уровней: Деревня, Лес, Болото, Пещера и Огненная гора! Перепрыгивай препятствия, катись под летучими врагами и разгадывай загадки.",
                        color = CreamText
                    )
                },
                confirmButton = { WoodButton("ПОНЯТНО") { showRules = false } }
            )
        }

        state.activePuzzle?.let { puzzle ->
            AlertDialog(
                onDismissRequest = {},
                containerColor = WoodDark,
                title = { Text("Испытание: ${puzzle.enemyName}", color = CreamText, fontFamily = FontFamily.Serif) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(puzzle.question, color = CreamText)
                        puzzle.options.forEachIndexed { idx, opt ->
                            WoodButton(text = opt, modifier = Modifier.fillMaxWidth()) {
                                if (idx == puzzle.correctIndex) {
                                    sound.playWin()
                                    state = state.copy(activePuzzle = null, score = state.score + 300)
                                } else {
                                    sound.playHit()
                                    state = state.copy(activePuzzle = null, lives = (state.lives - 1).coerceAtLeast(0))
                                }
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }

        if (state.isGameOver) {
            WoodPanel(modifier = Modifier.align(Alignment.Center)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Колобок не ушёл...", color = CreamText, fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    WoodButton("ЗАНОВО") { engine.reset(); state = GameState(highScore = state.highScore) }
                }
            }
        }

        if (state.isFinished) {
            WoodPanel(modifier = Modifier.align(Alignment.TopCenter).padding(top = 60.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Конец игры", color = GoldBorder, fontFamily = FontFamily.Serif, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text("Продолжение следует", color = CreamText, fontSize = 14.sp)
                }
            }
        }
    }
}
