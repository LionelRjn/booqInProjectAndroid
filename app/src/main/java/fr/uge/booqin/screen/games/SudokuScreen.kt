package fr.uge.booqin.screen.games

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import fr.uge.booqin.R
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.random.Random

@Composable
fun SudokuScreen(navController: NavController) {
    SudokuGame()
}

data class Cell(val value: Int, val isEditable: Boolean)

// to prevent the crash "Parcel: unable to marshal value" when putting the application in the background
// caused by the rememberSaveable
val BoardSaver = listSaver<List<List<Cell>>, Any>(
    save = { board -> board.flatten().flatMap { listOf(it.value, it.isEditable) } },
    restore = { flatList ->
        flatList.chunked(2)
            .map { Cell(it[0] as Int, it[1] as Boolean) }
            .chunked(9) // Reconstruct 9x9 board
    }
)

@Composable
fun SudokuGame() {
    var board by rememberSaveable(stateSaver = BoardSaver) { mutableStateOf(generateSudokuBoard()) }
    var selectedCell by rememberSaveable { mutableStateOf<Pair<Int, Int>?>(null) }
    var gameEnd by rememberSaveable { mutableStateOf(false) }
    var totalSeconds by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(key1 = gameEnd) {
        if (!gameEnd) {
            while (true) {
                delay(1000)
                totalSeconds++
            }
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        GameUI(
            isLandscape = isLandscape,
            board = board,
            selectedCell = selectedCell,
            gameEnd = gameEnd,
            totalSeconds = totalSeconds,
            onCellClick = { row, col -> if (!gameEnd && board[row][col].isEditable) selectedCell = row to col },
            onNumberInput = { number ->
                selectedCell?.let { (row, col) ->
                    board = updateCell(board, row, col, number)
                    if (isBoardCompleteAndValid(board)) {
                        gameEnd = true
                        selectedCell = null
                    }
                }
            },
            onErase = {
                selectedCell?.let { (row, col) ->
                    board = updateCell(board, row, col, 0)
                }
            },
            onNewGame = {
                board = generateSudokuBoard()
                selectedCell = null
                gameEnd = false
                totalSeconds = 0
            },
        )
    }
}

fun updateCell(board: List<List<Cell>>, row: Int, col: Int, value: Int): List<List<Cell>> {
    return board.mapIndexed { r, rowList ->
        rowList.mapIndexed { c, cell ->
            if (r == row && c == col) cell.copy(value = value) else cell
        }
    }
}

@Composable
fun GameUI(
    isLandscape: Boolean,
    board: List<List<Cell>>,
    selectedCell: Pair<Int, Int>?,
    gameEnd: Boolean,
    totalSeconds: Int,
    onCellClick: (Int, Int) -> Unit,
    onNumberInput: (Int) -> Unit,
    onErase: () -> Unit,
    onNewGame: () -> Unit
) {
    if (isLandscape) {
        LandscapeLayout(board, selectedCell, gameEnd, totalSeconds, onCellClick, onNumberInput, onErase, onNewGame)
    } else {
        PortraitLayout(board, selectedCell, gameEnd, totalSeconds, onCellClick, onNumberInput, onErase, onNewGame)
    }
}

@Composable
fun LandscapeLayout(
    board: List<List<Cell>>,
    selectedCell: Pair<Int, Int>?,
    gameEnd: Boolean,
    seconds: Int,
    onCellClick: (Int, Int) -> Unit,
    onNumberInput: (Int) -> Unit,
    onErase: () -> Unit,
    onNewGame: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 48.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f).aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            SudokuBoard(board, selectedCell, onCellClick)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameControls(gameEnd, seconds, onNumberInput, onErase, onNewGame)
        }
    }
}

@Composable
fun PortraitLayout(
    board: List<List<Cell>>,
    selectedCell: Pair<Int, Int>?,
    gameEnd: Boolean,
    totalSeconds: Int,
    onCellClick: (Int, Int) -> Unit,
    onNumberInput: (Int) -> Unit,
    onErase: () -> Unit,
    onNewGame: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text(stringResource(R.string.sudoku), style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(8.dp))
        SudokuBoard(board, selectedCell, onCellClick)
        Spacer(modifier = Modifier.height(16.dp))
        GameControls(gameEnd, totalSeconds, onNumberInput, onErase, onNewGame)
    }
}

@Composable
fun GameControls(
    gameEnd: Boolean,
    totalSeconds: Int,
    onNumberInput: (Int) -> Unit,
    onErase: () -> Unit,
    onNewGame: () -> Unit
) {
    if (!gameEnd) {
        NumberPad(onNumberClick = onNumberInput)
        Button(onClick = onErase, modifier = Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.erase))
        }
    } else {
        Text(stringResource(R.string.sudoku_end_message), style = MaterialTheme.typography.headlineMedium)
    }

    Button(onClick = onNewGame, modifier = Modifier.padding(top = 16.dp)) {
        Text(stringResource(R.string.sudoku_new_game))
    }

    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    Text(
        String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds % 60),
        modifier = Modifier.padding(top = 16.dp)
    )
}


@Composable
fun SudokuBoard(
    board: List<List<Cell>>,
    selectedCell: Pair<Int, Int>?,
    onCellClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardValues = board.map { row -> row.map { it.value } }

    Column(modifier = modifier.wrapContentSize()) {
        board.forEachIndexed { rowIndex, row ->
            Row {
                row.forEachIndexed { colIndex, cell ->
                    val isSelected = selectedCell == rowIndex to colIndex
                    val isIncorrect = cell.isEditable && cell.value != 0 && !isValid(boardValues, rowIndex, colIndex, cell.value)

                    val backgroundColor = when {
                        isIncorrect -> Color.Red.copy(alpha = 0.3f)
                        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val borderColor = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onBackground
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = borderColor
                            )
                            .background(backgroundColor)
                            .clickable { onCellClick(rowIndex, colIndex) }
                    ) {
                        Text(
                            text = if (cell.value == 0) "" else cell.value.toString(),
                            fontSize = 18.sp,
                            fontWeight = if (cell.isEditable) FontWeight.Normal else FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NumberPad(onNumberClick: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        for (i in 0 until 3) {
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                for (j in 1..3) {
                    val number = i * 3 + j
                    Button(
                        onClick = { onNumberClick(number) },
                        modifier = Modifier
                            .padding(4.dp)
                            .size(56.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text(text = number.toString(), style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
}

fun generateSudokuBoard(): List<List<Cell>> {
    val fullBoard = generateFullBoard()
    val removeCount = 40
    val puzzle = removeCells(fullBoard, removeCount)
    return puzzle.mapIndexed { row, cols ->
        cols.mapIndexed { col, value ->
            Cell(value, value == 0)
        }
    }
}

fun generateFullBoard(): List<List<Int>> {
    val board = MutableList(9) { MutableList(9) { 0 } }
    fillBoard(board)
    return board
}

fun fillBoard(board: MutableList<MutableList<Int>>): Boolean {
    for (row in 0..8) {
        for (col in 0..8) {
            if (board[row][col] == 0) {
                val numbers = (1..9).shuffled()
                for (num in numbers) {
                    if (isValid(board, row, col, num)) {
                        board[row][col] = num
                        if (fillBoard(board)) return true else board[row][col] = 0
                    }
                }
                return false
            }
        }
    }
    return true
}

fun isValid(board: List<List<Int>>, row: Int, col: Int, num: Int): Boolean {
    // Check row and column
    for (i in 0..8) {
        if (i != col && board[row][i] == num) return false
        if (i != row && board[i][col] == num) return false
    }
    // Check 3x3 box
    val boxRowStart = row - row % 3
    val boxColStart = col - col % 3
    for (i in 0 until 3) {
        for (j in 0 until 3) {
            val r = boxRowStart + i
            val c = boxColStart + j
            if ((r != row || c != col) && board[r][c] == num) return false
        }
    }
    return true
}

fun isBoardCompleteAndValid(board: List<List<Cell>>): Boolean {
    val values = board.map { row -> row.map { it.value } }

    for (row in 0 until 9) {
        for (col in 0 until 9) {
            val value = values[row][col]
            if (value == 0 || !isValid(values, row, col, value)) {
                return false
            }
        }
    }
    return true
}

fun removeCells(board: List<List<Int>>, count: Int): List<List<Int>> {
    val newBoard = board.map { it.toMutableList() }
    var removed = 0
    while (removed < count) {
        val row = Random.nextInt(9)
        val col = Random.nextInt(9)
        if (newBoard[row][col] != 0) {
            newBoard[row][col] = 0
            removed++
        }
    }
    return newBoard
}