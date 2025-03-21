package fr.uge.booqin.screen.cart

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.viewmodel.cart.PaymentFormViewModel

@Composable
fun PaymentFormScreen(navController: NavHostController, onPaymentCompleted: () -> Unit, viewModel: PaymentFormViewModel= viewModel()) {
    val context = LocalContext.current
    val clientSecret by viewModel.clientSecret.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.initPayment(context)
    }
    when(clientSecret) {
        is ApiResponse.Loading -> {
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
            )
        }
        is ApiResponse.Error<*> -> {
            Text("${stringResource(R.string.error)} : ${(clientSecret as ApiResponse.Error<*>).message}")
        }
        is ApiResponse.Success -> {
            PaymentForm(viewModel, context, onPaymentCompleted)
        }
    }

}

@Composable
fun PaymentForm(viewModel: PaymentFormViewModel, context: Context, onPaymentCompleted: () -> Unit) {
    var cardNumber by remember { mutableStateOf("") }
    var expiryMonth by remember { mutableStateOf("") }
    var expiryYear by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var paymentStatus by remember { mutableStateOf<Int?>(null) }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        TextInputComponent(cardNumber, stringResource(R.string.payment_form_cardnumber)) {cardNumber = it}

        Spacer(modifier = Modifier.height(8.dp))

        TextInputComponent(expiryMonth, stringResource(R.string.payment_form_expirymonth)) {expiryMonth = it}

        Spacer(modifier = Modifier.height(8.dp))

        TextInputComponent(expiryYear, stringResource(R.string.payment_form_expiryyear)) {expiryYear = it }

        Spacer(modifier = Modifier.height(8.dp))

        TextInputComponent(cvc, "CVC") {cvc = it }

        Spacer(modifier = Modifier.height(16.dp))

        PaymentButton {
            val month = expiryMonth.toIntOrNull() ?: 0
            val year = expiryYear.toIntOrNull() ?: 0
            viewModel.processPayment(context, cardNumber, month, year, cvc) { status, msg ->
                paymentStatus = status
                errorMsg = msg
                if (paymentStatus == R.string.payment_success){
                    onPaymentCompleted()
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (paymentStatus != null) {
            Text(text = stringResource(paymentStatus!!) + " $errorMsg")
        }
    }
}

@Composable
fun TextInputComponent(value: String, text: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it) },
        label = { Text(text) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun PaymentButton(onPaymentConfirmation: () -> Unit) {
    Button(
        onClick = {
            onPaymentConfirmation()
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.payment_form_paymentbutton))
    }
}