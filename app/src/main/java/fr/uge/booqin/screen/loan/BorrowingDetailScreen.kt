package fr.uge.booqin.screen.loan


import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import fr.uge.booqin.model.loan.BookBorrowingResponse
import fr.uge.booqin.model.loan.BorrowingResponse
import fr.uge.booqin.model.user.UserRegisterDetailsDTO
import fr.uge.booqin.utils.book.BookImageComponent
import fr.uge.booqin.viewmodel.loan.BorrowingDetailViewModel
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toJavaLocalDate
import java.time.LocalDate

@Composable
fun BorrowingDetailScreen(navHostController: NavHostController, borrowingId: Long, viewModel: BorrowingDetailViewModel = viewModel()) {
    val context = LocalContext.current
    val borrowingResponse by viewModel.borrowingResponse.collectAsState()

    LaunchedEffect(Unit){
        viewModel.fetchBorrowingDetails(context, borrowingId)
    }

    when (borrowingResponse) {
        is ApiResponse.Loading -> {
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
            )
        }

        is ApiResponse.Success -> {
            val response = (borrowingResponse as ApiResponse.Success<BorrowingResponse>).data
            BorrowingDetails(response)
        }

        is ApiResponse.Error<*> -> {
            Text("${stringResource(R.string.error)} : ${(borrowingResponse as ApiResponse.Error<*>).message}")
        }
    }
}

@Composable
fun BorrowingDetails(borrowing: BorrowingResponse) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,

    ) {
        item {
            Text(
                text = stringResource(R.string.borrowing_detail_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        item {
            BookInfos(borrowing.book)
        }
        item {
            BorrowerAndLenderInfos(borrowing)
        }
        item {
            Details(borrowing)
        }
    }
}

@Composable
fun BookInfos(book: BookBorrowingResponse) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BookImageComponent(book.cover, 96)

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = book.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Text(
                text = stringResource(R.string.borrowing_detail_author) + book.authorName,
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = "ISBN: ${book.isbn10.toString()}",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun BorrowerAndLenderInfos(borrowing: BorrowingResponse) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.LightGray.copy(alpha = 0.2f)
        ) {
            BorrowerInfos(borrowing.borrower)
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.LightGray.copy(alpha = 0.2f)
        ) {
            LenderInfos(borrowing.lender)
        }

    }
}

@Composable
fun LenderInfos(lender: UserRegisterDetailsDTO) {

    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.borrowing_detail_lender),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Text(
            text = lender.username!!,
            fontSize = 14.sp,
            color = Color.DarkGray
        )
        Text(
            text = lender.email!!,
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun BorrowerInfos(borrower: UserRegisterDetailsDTO) {

    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.borrowing_detail_borrower),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Text(
            text = borrower.username!!,
            fontSize = 14.sp,
            color = Color.DarkGray
        )
        Text(
            text = borrower.email!!,
            fontSize = 12.sp,
            color = Color.Gray
        )
    }

}

@Composable
fun Details(borrowing: BorrowingResponse) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        shape = RoundedCornerShape(8.dp),
        color = Color.LightGray.copy(alpha = 0.2f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.borrowing_detail_loandetails),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.borrowing_detail_borrowedon)+ " ${borrowing.startDate.date.toJavaLocalDate()}",
                fontSize = 14.sp,
                color = Color.DarkGray
            )
            Text(
                text = stringResource(R.string.borrowing_detail_duedate) + " ${borrowing.endDate.date.toJavaLocalDate()}",
                fontSize = 14.sp,
                color = Color.Red
            )
            Spacer(modifier = Modifier.height(8.dp))
            LoanStatus(borrowing)
        }
    }
}

@Composable
fun LoanStatus(borrowing: BorrowingResponse) {
    val isFinished = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        borrowing.endDate.date.toJavaLocalDate().isBefore(LocalDate.now())
    } else {
        Clock.System.now().epochSeconds >= borrowing.endDate.toInstant(TimeZone.UTC).epochSeconds
    }
    if (isFinished) {
        Text(
            text = "Status: " + stringResource(R.string.borrowing_detail_finished) ,
            color = Color.Red ,
            fontSize = 14.sp
        )
    } else {
        Text(
            text = "Status: " + stringResource(R.string.borrowing_detail_active),
            color = Color.Green,
            fontSize = 14.sp
        )
    }
}