package fr.uge.booqin.book

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.common.util.concurrent.ListenableFuture
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.viewmodel.BookViewModel
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun ScanISBNScreen(navController: NavHostController, viewModel: BookViewModel = viewModel()) {
    val bookResponse by viewModel.bookResponse.collectAsState()
    var scannedISBN by remember { mutableStateOf<String?>(null) }
    var cameraClosed by remember { mutableStateOf(false) }
    var apiCall by remember { mutableLongStateOf(0L) }

    LaunchedEffect(scannedISBN) {
        scannedISBN?.let { isbn ->
            Log.i("isbn", "api call: ${++apiCall}")
            viewModel.fetchBookByISBN(isbn)
        }
    }

    when (bookResponse) {
        is ApiResponse.Loading -> {
            Text("Recherche du livre en cours...", textAlign = TextAlign.Center)
        }

        is ApiResponse.Success -> {
            val book = (bookResponse as ApiResponse.Success<BookPageID>).data
            cameraClosed = true
            navController.navigate("book_detail/${book.id}")
        }

        is ApiResponse.Error -> {
            val error = (bookResponse as ApiResponse.Error)
            Text("Erreur : ${error.message} (Code ${error.code ?: "?"})", textAlign = TextAlign.Center)
        }
    }

    if (!cameraClosed) {
        CameraScreen(navController) {
            scannedISBN = it
        }
    }
}

// https://github.com/android/camera-samples/blob/main/CameraX-MLKit/app/src/main/java/com/example/camerax_mlkit/MainActivity.kt

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun CameraScreen(navController: NavHostController, onDetectISBN: (isbn: String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture: ListenableFuture<ProcessCameraProvider> =
        remember { ProcessCameraProvider.getInstance(context) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "Permission caméra refusée", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var lastDetectedISBN by remember { mutableStateOf<String?>(null) }
    var consecutiveDetections by remember { mutableIntStateOf(0) }
    val REQUIRED_CONSECUTIVE_DETECTIONS = 3

    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8)
                .build()
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val previewView = remember { PreviewView(context) }

        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        DisposableEffect(Unit) {
            val cameraProvider = cameraProviderFuture.get()
            val cameraSelector = androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { analysis ->
                    analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val inputImage = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )

                            scanner.process(inputImage)
                                .addOnSuccessListener { barcodes ->
                                    barcodes.firstOrNull()?.rawValue?.let { detectedISBN ->
                                        if (detectedISBN == lastDetectedISBN) {
                                            consecutiveDetections++
                                        } else {
                                            lastDetectedISBN = detectedISBN
                                            consecutiveDetections = 1
                                        }

                                        if (consecutiveDetections >= REQUIRED_CONSECUTIVE_DETECTIONS) {
                                            onDetectISBN(detectedISBN)
                                            cameraProvider.unbindAll() // Ferme la caméra une fois l'ISBN validé
                                        }
                                    }
                                }
                                .addOnFailureListener { e ->
                                    Log.e("CameraX", "Scan error", e)
                                }
                                .addOnCompleteListener {
                                    imageProxy.close() // Ferme l'image après traitement
                                }
                        } else {
                            imageProxy.close() // Ferme immédiatement si l'image est null
                        }
                    }
                }

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )

            onDispose {
                cameraProvider.unbindAll()
                scanner.close()
                cameraExecutor.shutdown()
            }
        }
    }
}

