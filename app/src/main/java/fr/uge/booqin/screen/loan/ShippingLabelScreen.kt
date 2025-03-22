package fr.uge.booqin.screen.loan

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.loan.ShippingLabelDetails
import fr.uge.booqin.viewmodel.loan.ShippingLabelViewModel


@Composable
fun ShippingLabelScreen(navController: NavHostController, id: Long, viewModel: ShippingLabelViewModel = viewModel()) {
    val context = LocalContext.current
    val shippingLabelDetails by viewModel.shippingLabelDetails.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchShippingLabelDetails(context, id)
    }

    when(shippingLabelDetails) {
        is ApiResponse.Loading -> {
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
            )
        }

        is ApiResponse.Success -> {
            val details = (shippingLabelDetails as ApiResponse.Success<ShippingLabelDetails>).data
            ShippingLabelDetails(details) {viewModel.generateAndDownloadPdf(context)}
        }

        is ApiResponse.Error<*> -> {
            Text("${stringResource(R.string.error)} : ${(shippingLabelDetails as ApiResponse.Error<*>).message}")
        }
    }

}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ShippingLabelDetails(shippingLabelDetails: ShippingLabelDetails, onPrintClicked: () -> Unit) {
    Scaffold {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.LightGray)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                    .padding(16.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    LenderDetails(shippingLabelDetails)

                    Spacer(modifier = Modifier.height(16.dp))

                    RecipientDetails(shippingLabelDetails)


                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onPrintClicked,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = stringResource(R.string.shipping_label_details_print), fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun LenderDetails(shippingLabelDetails: ShippingLabelDetails) {
    Text(
        text = stringResource(R.string.shipping_label_details_lender),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = shippingLabelDetails.lenderUsername, color = Color.DarkGray)
    Text(text = "${shippingLabelDetails.lenderAddress.streetNumber}, ${shippingLabelDetails.lenderAddress.streetName}", color = Color.DarkGray)
    Text(text = "${shippingLabelDetails.lenderAddress.city}, ${shippingLabelDetails.lenderAddress.zipCode}", color = Color.DarkGray)
    Text(text = shippingLabelDetails.lenderAddress.country.toString(), color = Color.DarkGray)
}

@Composable
fun RecipientDetails(shippingLabelDetails: ShippingLabelDetails) {
    Text(
        text = stringResource(R.string.shipping_label_details_recipient),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = shippingLabelDetails.recipientUsername, color = Color.DarkGray, fontWeight = FontWeight.SemiBold)
    Text(text = "${shippingLabelDetails.recipientAddress.streetNumber}, ${shippingLabelDetails.recipientAddress.streetName}", color = Color.DarkGray)
    Text(text = "${shippingLabelDetails.recipientAddress.city}, ${shippingLabelDetails.recipientAddress.zipCode}", color = Color.DarkGray)
    Text(text = shippingLabelDetails.recipientAddress.country.toString(), color = Color.DarkGray)
}