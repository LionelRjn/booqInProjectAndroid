package fr.uge.booqin.book

import android.Manifest
import android.app.Activity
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.common.util.concurrent.ListenableFuture
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.model.book.BookPageID
import fr.uge.booqin.navigation.Screen
import fr.uge.booqin.viewmodel.book.IsbnScannerViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun ISBNScannerScreen(navController: NavHostController, viewModel: IsbnScannerViewModel = viewModel()) {
    val context = LocalContext.current
    val bookIdResponse by viewModel.bookIdResponse.collectAsState()
    var scannedISBN by remember { mutableStateOf<String?>(null) }
    var lastFailedISBN by remember { mutableStateOf<String?>(null) }
    var cameraClosed by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var loadingToastJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(scannedISBN) {
        scannedISBN?.let { isbn ->
            if (isbn != lastFailedISBN) {
                viewModel.fetchBookByISBN(context, isbn)
            }
        }
    }

    when (bookIdResponse) {
        is ApiResponse.Loading -> {
            LaunchedEffect(bookIdResponse) {
                loadingToastJob?.cancel()
                loadingToastJob = coroutineScope.launch {
                    delay(300)
                    Toast.makeText(context, context.getString(R.string.scanner_searching), Toast.LENGTH_SHORT).show()
                }
            }
        }

        is ApiResponse.Success -> {
            loadingToastJob?.cancel()
            val book = (bookIdResponse as ApiResponse.Success<BookPageID>).data
            cameraClosed = true
            LaunchedEffect(Unit) {
                navController.navigate("book_detail/${book.id}") {
                    popUpTo(Screen.Scanner.route) { inclusive = true }
                }
                viewModel.resetBookIdResponse()
            }
        }

        is ApiResponse.Error -> {
            LaunchedEffect(bookIdResponse) {
                loadingToastJob?.cancel()
                val error = (bookIdResponse as ApiResponse.Error)
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                lastFailedISBN = scannedISBN
                scannedISBN = null
            }
        }

        null -> {}
    }

    if (!cameraClosed) {
        CameraScreen(navController) { detectedISBN ->
            if (scannedISBN == null && detectedISBN != lastFailedISBN) {
                scannedISBN = detectedISBN
            }
        }
    }
}

// https://github.com/android/camera-samples/blob/main/CameraX-MLKit/app/src/main/java/com/example/camerax_mlkit/MainActivity.kt

const val REQUIRED_CONSECUTIVE_DETECTIONS = 3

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
            Toast.makeText(context, context.getString(R.string.camera_permission_denied), Toast.LENGTH_SHORT).show()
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
            val window = (context as Activity).window
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
            windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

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
                windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
}

