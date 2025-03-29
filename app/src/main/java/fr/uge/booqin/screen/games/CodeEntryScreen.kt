package fr.uge.booqin.screen.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.navigation.Screen

@Composable
fun CodeEntryScreen(navController: NavHostController) {
    var code by remember { mutableStateOf("") }
    var isCodeCorrect by remember { mutableStateOf(false) }
    val tictactoeCode = "12345" // Todo make all game codes come from .ENV ?
    val sudokuCode = "54321"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isCodeCorrect) {
            TicTacToeScreen(navController)
        } else {
            CodeEntryHeader()

            CodeEntry(code)

            CodeButtons({l -> if (code.length < 5) code += l}, {code = ""})

            Spacer(modifier = Modifier.height(16.dp))

            ValidationButton {
                val route = when (code) {
                    tictactoeCode -> Screen.TicTacToe.route
                    sudokuCode -> Screen.Sudoku.route
                    else -> null
                }
                code = ""
                route?.let {
                    navController.navigate(it) {
                        popUpTo(Screen.ValidationCode.route) { inclusive = true }
                    }
                }
            }
        }
    }
}

@Composable
fun CodeEntryHeader() {
    Text(
        text = stringResource(R.string.code_entry_entrytext),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun CodeEntry(code :String) {
    Text(
        text = "*".repeat(code.length),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}
@Composable
fun CodeButtons(onButtonClick: (String) -> Unit, onEraseCodeClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (i in 0 until 3 ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (j in i * 3 + 1 until (i + 1) * 3 + 1) {
                    NumberButton(number = j.toString()) {
                        onButtonClick(j.toString())
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NumberButton(number = "0") {
                onButtonClick("0")
            }
            EraseButton(onEraseCodeClick)
        }
    }
}

@Composable
fun NumberButton(number: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(50.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Blue
        )
    ) {
        Text(
            textAlign = TextAlign.Center,
            text = number,
            fontSize = 24.sp,
            color = Color.White
        )
    }
}

@Composable
fun EraseButton(onEraseCodeClick: () -> Unit) {
    Button(
        onClick = { onEraseCodeClick()},
        modifier = Modifier.height(50.dp).width(108.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Gray
        )
    ) {
        Text(
            text = stringResource(R.string.code_entry_erase),
            fontSize = 16.sp,
            color = Color.White
        )
    }
}

@Composable
fun ValidationButton(onCodeConfirmation: () -> Unit) {
    Button(
        onClick = {
            onCodeConfirmation()
        },
        modifier = Modifier.padding(top = 16.dp)
    ) {
        Text(text = stringResource(R.string.code_entry_validation))
    }
}