package fr.uge.booqin.screen.cart

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookDetails
import fr.uge.booqin.model.cart.CartBookDetails
import fr.uge.booqin.model.cart.CartDetails
import fr.uge.booqin.navigation.Screen
import fr.uge.booqin.utils.book.BookImageComponent
import fr.uge.booqin.viewmodel.cart.CartViewModel
import fr.uge.booqin.viewmodel.cart.PaymentFormViewModel

@Composable
fun CartScreen(navController: NavHostController, viewModel: CartViewModel = viewModel()) {
    val context = LocalContext.current
    val cartDetails by viewModel.cartDetails.collectAsState()

    LaunchedEffect(Unit){
        viewModel.fetchCartDetails(context)
    }

    when(cartDetails) {
        is ApiResponse.Loading -> {
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
            )
        }
        is ApiResponse.Error<*> -> {
            Text("${stringResource(R.string.error)} : ${(cartDetails as ApiResponse.Error<*>).message}")
        }
        is ApiResponse.Success -> {
            CartComponent((cartDetails as ApiResponse.Success<CartDetails>).data,
                {viewModel.removeBookFromCart(context , it)},
                {navController.navigate(Screen.Payment.route)})
        }
    }

}

@Composable
fun CartComponent(cartDetails: CartDetails, onCartRemoveItem: (Long) -> Unit, onProceedToPayment: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.cart_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyColumn {
            items(cartDetails.items.toList()) {book ->
                BookItem(
                    book = book,
                    onRemove = { onCartRemoveItem(book.id) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        Button(
            onClick = onProceedToPayment,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            enabled = cartDetails.items.isNotEmpty()
        ) {
            Text(stringResource(R.string.cart_payment_button))
        }
    }
}

@Composable
fun BookItem(book: CartBookDetails, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BookImageComponent(book.cover, 80)

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = book.title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )

        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.cart_remove_book)
            )
        }
    }
}