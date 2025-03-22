package fr.uge.booqin.viewmodel.loan

import android.content.Context
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.api.Api
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.loan.ShippingLabelDetails
import fr.uge.booqin.model.search.Search
import fr.uge.booqin.model.search.SearchCriteria
import fr.uge.booqin.model.search.SearchResult
import fr.uge.booqin.repository.loan.ShippingLabelRepository
import fr.uge.booqin.repository.search.SearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class ShippingLabelViewModel: ViewModel() {
    private val repository: ShippingLabelRepository = ShippingLabelRepository()
    private val _shippingLabelDetails = MutableStateFlow<ApiResponse<ShippingLabelDetails>>(ApiResponse.Loading)
    val shippingLabelDetails: StateFlow<ApiResponse<ShippingLabelDetails>> = _shippingLabelDetails

    fun fetchShippingLabelDetails(context: Context, id: Long) {
        viewModelScope.launch {
            _shippingLabelDetails.value = repository.getShippingLabel(context, id)
        }
    }

    fun generateAndDownloadPdf(context: Context) {
        viewModelScope.launch {
            val details = (_shippingLabelDetails.value as ApiResponse.Success<ShippingLabelDetails>).data
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            WebView(context).apply {
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        val printAdapter = view?.createPrintDocumentAdapter("ShippingLabel")

                        val jobName = "ShippingLabel_${System.currentTimeMillis()}.pdf"
                        val outputFile = File(context.getExternalFilesDir(null), jobName)

                        if (printAdapter != null) {
                            printManager.print(jobName, printAdapter, null)
                        }
                    }
                }

                val htmlContent = """
                <html>
                    <body>
                        <h1>📤 Sender</h1>
                        <p>${details.lenderUsername}</p>
                        <p>${details.lenderAddress.streetNumber}, ${details.lenderAddress.streetName}</p>
                        <p>${details.lenderAddress.city}, ${details.lenderAddress.zipCode}</p>
                        <p>${details.lenderAddress.country}</p>
                        <h1>📦 Recipient</h1>
                        <p>${details.recipientUsername}</p>
                        <p>${details.recipientAddress.streetNumber}, ${details.recipientAddress.streetName}</p>
                        <p>${details.recipientAddress.city}, ${details.recipientAddress.zipCode}</p>
                        <p>${details.recipientAddress.country}</p>
                    </body>
                </html>
                """.trimIndent()
                loadData(htmlContent, "text/HTML", "UTF-8")
            }
        }

    }

}