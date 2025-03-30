package fr.uge.booqin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.screen.book.App
import fr.uge.booqin.ui.theme.BooqInTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RetrofitClient.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            BooqInTheme {
                App()
            }
        }
    }
}
