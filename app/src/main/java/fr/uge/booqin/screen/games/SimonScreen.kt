import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.min
import kotlin.random.Random

@Composable
fun SimonScreen() {
    var sequence by remember { mutableStateOf(listOf<Int>()) }
    var userSequence by remember { mutableStateOf(listOf<Int>()) }
    var score by remember { mutableStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentHighlight by remember { mutableStateOf(-1) }
    var gameOver by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var pressedColor by remember { mutableStateOf(-1) }
    var turnText by remember { mutableStateOf("") } // Add turnText state


    fun playSequence() {
        scope.launch {
            isPlaying = true
            turnText = "Simon"
            sequence.forEach { color ->
                currentHighlight = color
                delay(800)
                currentHighlight = -1
                delay(300)
            }
            isPlaying = false
            turnText = "A vous"
            userSequence = emptyList()
        }
    }

    fun startGame() {
        sequence = listOf(Random.nextInt(4))
        userSequence = emptyList()
        score = 0
        gameOver = false
        playSequence()
    }

    fun onColorClick(color: Int) {
        if (!isPlaying && !gameOver && sequence.isNotEmpty()) {
            userSequence = userSequence + color
            pressedColor = color
            scope.launch {
                delay(200)
                pressedColor = -1
            }

            if (userSequence.last() != sequence[userSequence.size - 1]) {
                gameOver = true
                return
            }
            if (userSequence.size == sequence.size) {
                scope.launch {
                    delay(500)
                    score = sequence.size
                    sequence = sequence + Random.nextInt(4)
                    playSequence()
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Gray
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(text = "Score: $score")
            Text(text = turnText)

            if (gameOver) {
                Text("Game Over!")
                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                ) {
                    Text("Rejouer")
                }
            } else {
                SimonBoard(currentHighlight, !isPlaying, ::onColorClick, pressedColor)
            }

            if (sequence.isEmpty()) {
                Button(
                    onClick = { startGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                ) {
                    Text("Commencer")
                }
            }
        }
    }
}

@Composable
fun SimonBoard(currentHighlight: Int, isActive: Boolean, onColorClick: (Int) -> Unit, pressedColor: Int) {
    val colors = listOf(
        Color(0xFF22af00),
        Color(0xFFd60000),
        Color(0xFFefda00),
        Color(0xFF00499b)
    )

    Box(
        modifier = Modifier.size(300.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(300.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val radius = min(size.width, size.height) / 2
                        val centerX = size.width / 2
                        val centerY = size.height / 2

                        val x = offset.x - centerX
                        val y = offset.y - centerY
                        val distance = kotlin.math.sqrt((x * x + y * y).toDouble())

                        if (distance <= radius) {
                            val angle = atan2(y, x)
                            val normalizedAngle = (angle * 180 / PI + 360) % 360

                            val colorIndex = when {
                                normalizedAngle < 90 -> 0
                                normalizedAngle < 180 -> 1
                                normalizedAngle < 270 -> 2
                                else -> 3
                            }
                            onColorClick(colorIndex)
                        }
                    }
                }
        ) {
            val radius = min(size.width, size.height) / 2
            val centerX = size.width / 2
            val centerY = size.height / 2

            colors.forEachIndexed { index, color ->
                val highlight = if (currentHighlight == index) Color.White.copy(alpha = 0.8f) else color
                val displayColor = when {
                    pressedColor == index -> darkenColor(color)
                    currentHighlight == index -> Color.White.copy(alpha = 0.8f)
                    else -> color
                }

                drawArc(
                    color = displayColor,
                    startAngle = index * 90f,
                    sweepAngle = 90f,
                    useCenter = true,
                    size = Size(radius * 2, radius * 2),
                    topLeft = Offset(centerX - radius, centerY - radius),
                    style = Fill
                )

                drawArc(
                    color = Color.Black,
                    startAngle = index * 90f,
                    sweepAngle = 90f,
                    useCenter = true,
                    size = Size(radius * 2, radius * 2),
                    topLeft = Offset(centerX - radius, centerY - radius),
                    style = Stroke(width = 8f),
                )
            }


            drawCircle(
                color = Color.Black,
                radius = radius * 0.3f,
                center = center
            )
        }
    }
}

fun darkenColor(color: Color, factor: Float = 0.2f): Color {
    return Color(
        red = (color.red - factor).coerceIn(0f, 1f),
        green = (color.green - factor).coerceIn(0f, 1f),
        blue = (color.blue - factor).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}