package fr.uge.booqin.utils.book

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.uge.booqin.R
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@Composable
fun BookImageComponent(cover: String?, size: Int, modifier: Modifier = Modifier) {
    Log.d("cover image", cover.toString())
    val bitmap = remember(cover) { cover?.let { decodeBase64Image(it) } }
    bitmap?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = stringResource(R.string.book_detail_cover),
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(8.dp))
        )
    } ?: run {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.book_detail_cover_no_image),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


const val JPEG_BASE64_HEADER = "data:image/jpe?g;base64,"

@OptIn(ExperimentalEncodingApi::class)
fun decodeBase64Image(base64String: String): Bitmap? {
    return try {
        Log.d("base64 string ", base64String)
        val decodedBytes = Base64.Default.decode(base64String.replaceFirst(Regex(
            JPEG_BASE64_HEADER), ""))
        Log.d("decoded", decodedBytes.toString())
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: IllegalArgumentException) {
        Log.e("decode err", e.message.toString())
        null
    }
}