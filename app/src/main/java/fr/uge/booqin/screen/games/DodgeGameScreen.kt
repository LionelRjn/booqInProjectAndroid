package fr.uge.booqin.screen.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Preview
@Composable
fun PreviewDodgeGame() {
    DodgeGame()
}

@Composable
fun DodgeGame() {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.toFloat() * configuration.densityDpi / 160f
    val screenHeight = configuration.screenHeightDp.toFloat() * configuration.densityDpi / 160f
    var obstacleSpeed by remember { mutableStateOf(8f) }

    var playerX by remember { mutableStateOf(screenWidth / 2) }
    var playerY by remember { mutableStateOf(screenHeight / 2) }
    val playerSize = 50f
    val obstacleSize = 100f
    var obstacles by remember { mutableStateOf(mutableListOf<Pair<Offset, Offset>>()) }
    var isGameOver by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var gameKey by remember { mutableStateOf(0) } // to restart the game loop

    fun resetGame() {
        playerX = screenWidth / 2
        playerY = screenHeight / 2
        obstacles.clear()
        score = 0
        obstacleSpeed = 8f
        isGameOver = false
        gameKey++
    }

    fun checkCollision(playerX: Float, playerY: Float, objX: Float, objY: Float): Boolean {
        return playerX < objX + obstacleSize &&
                playerX + playerSize > objX &&
                playerY < objY + obstacleSize &&
                playerY + playerSize > objY
    }

    LaunchedEffect(gameKey) {
        while (!isGameOver) {
            delay(16L)
            score++

            if (score % 400 == 0) { //obstacles become faster and faster.
                obstacleSpeed += 1f
            }

            obstacles = obstacles.map { (position, velocity) ->
                position.copy(x = position.x + velocity.x, y = position.y + velocity.y) to velocity
            }.filter { (position, _) ->
                position.x in -100f..screenWidth + 100f && position.y in -100f..screenHeight + 100f
            }.toMutableList()

            if (Random.nextFloat() < 0.05f) {
                val side = Random.nextInt(4)
                val (newObstacle, velocity) = when (side) {
                    0 -> Offset(Random.nextFloat() * screenWidth, -obstacleSize) to Offset(0f, obstacleSpeed) // top to bottom
                    1 -> Offset(Random.nextFloat() * screenWidth, screenHeight + obstacleSize) to Offset(0f, -obstacleSpeed) // bottom to top
                    2 -> Offset(-obstacleSize, Random.nextFloat() * screenHeight) to Offset(obstacleSpeed, 0f) // left to right
                    else -> Offset(screenWidth + obstacleSize, Random.nextFloat() * screenHeight) to Offset(-obstacleSpeed, 0f) // right to left
                }
                obstacles.add(newObstacle to velocity)
            }

            for ((position, _) in obstacles) {
                if (checkCollision(playerX, playerY, position.x, position.y)) {
                    isGameOver = true
                }
            }
        }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.White)
        .pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                playerX = (playerX + dragAmount.x).coerceIn(0f, screenWidth - playerSize)
                playerY = (playerY + dragAmount.y).coerceIn(0f, screenHeight - playerSize)
            }
        }) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(Color.Blue, Offset(playerX, playerY), size = size.copy(width = playerSize, height = playerSize))
            for ((position, _) in obstacles) {
                drawRect(Color.Red, position, size = size.copy(width = obstacleSize, height = obstacleSize))
            }
        }

        Text(text = "Score: $score", color = Color.Black, fontSize = 24.sp, modifier = Modifier.padding(16.dp))

        if (isGameOver) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f))) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Game Over", color = Color.White, fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { resetGame() }) {
                        Text("Replay")
                    }
                }
            }
        }
    }
}



