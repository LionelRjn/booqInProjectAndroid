package fr.uge.booqin.screen.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import fr.uge.booqin.R

@Composable
fun TicTacToeScreen(
    navController: NavHostController
) {
    TicTacToeGame()
}

@Preview
@Composable
fun TicTacToeGamePreview() {
    TicTacToeGame()
}

@Composable
fun TicTacToeGame() {
    val board = remember { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    var currentPlayer by remember { mutableStateOf("X") }
    var winner by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TicTacToeHeader(winner, currentPlayer)

        TicTacToeBoard(board, winner) { i, j ->
            val index = i*3 + j
            board[index] = currentPlayer
            winner = checkWinner(board)
            currentPlayer = if (currentPlayer == "X") "O" else "X"
        }

        Spacer(modifier = Modifier.height(16.dp))

        RestartButton {
            for (i in 0 until board.size){
                board[i] = ""
            }
            currentPlayer = "X"
            winner = null
        }
    }
}

@Composable
fun RestartButton(onReset: () -> Unit) {
    Button(
        onClick = { onReset() },
        modifier = Modifier.padding(top = 16.dp)
    ) {
        Text(text = stringResource(R.string.tictactoe_restart))
    }
}

@Composable
fun TicTacToeBoard(board: List<String>, winner: String?, onBoardClick: (i: Int, j: Int) -> Unit) {
    for (i in 0 until 3) {
        Row {
            for (j in 0 until 3) {
                Button(
                    onClick = {
                        if (board[i*3 + j].isEmpty() && winner == null) {
                            onBoardClick(i, j)
                        }
                    },
                    modifier = Modifier
                        .size(60.dp)
                        .padding(4.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (board[i*3 +j] == "X") Color.Red else if (board[i*3 +j] == "O") Color.Blue else Color.LightGray
                    )
                ) {
                    Text(
                        textAlign = TextAlign.Center,
                        text = board[i*3 +j],
                        fontSize = 24.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun TicTacToeHeader(winner: String?, currentPlayer: String) {
    Text(
        text = if (winner != null) {
            if (winner == "Draw") stringResource(R.string.tictactoe_draw) else stringResource(R.string.tictactoe_player) +  " $winner " +  stringResource(R.string.tictactoe_haswon)
        } else {
            stringResource(R.string.tictactoe_playerturn) + " $currentPlayer"
        },
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

fun checkWinner(board: List<String>): String? {
    // Check rows
    for (i in 0 until 9 step 3) {
        if (board[i].isNotEmpty() && board[i] == board[i+1] && board[i+1] == board[i+2]) {
            return board[i]
        }
    }
    // Check columns
    for (j in 0 until 3) {
        if (board[j].isNotEmpty() && board[j] == board[j+3] && board[j+3] == board[j+6]) {
            return board[j]
        }
    }
    // Check diagonals
    if (board[0].isNotEmpty() && board[0] == board[4] && board[4] == board[8]) {
        return board[0]
    }
    if (board[6].isNotEmpty() && board[6] == board[4] && board[4] == board[2]) {
        return board[6]
    }
    // Check for draw
    if (board.all {  it.isNotEmpty() }) {
        return "Draw"
    }
    return null
}