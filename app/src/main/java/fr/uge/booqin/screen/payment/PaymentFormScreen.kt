package fr.uge.booqin.screen.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.viewmodel.payment.PaymentFormViewModel

@Composable
fun PaymentFormScreen(navController: NavHostController, viewModel: PaymentFormViewModel= viewModel()) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.initializeStripe(context)
    }

    PaymentForm(viewModel)

}

@Composable
fun PaymentForm(viewModel: PaymentFormViewModel) {
    var cardNumber by remember { mutableStateOf("") }
    var expiryMonth by remember { mutableStateOf("") }
    var expiryYear by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var paymentStatus by remember { mutableStateOf<Int?>(null) }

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
            viewModel.processPayment(cardNumber, month, year, cvc) { status ->
                paymentStatus = status
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (paymentStatus != null) {
            Text(text = stringResource(paymentStatus!!))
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