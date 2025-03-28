package fr.uge.booqin.bookapi.googlebooks

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import fr.uge.booqin.R
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.api.RetrofitClient
import fr.uge.booqin.model.book.BookInfos
import fr.uge.booqin.repository.book.BookRepository
import fr.uge.booqin.screen.service.IntervalMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BookScanService : Service() {

    private val job = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + job)
    private val repository = BookRepository()

    private var isRunning = true
    private var currentRegistered = 0L
    private var errorCount = 0
    private lateinit var authorList: List<String>

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification(getString(R.string.service_notification_first_message)))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val (authorCount, interval, registered) = applicationContext.getServicePrefs()

        currentRegistered += registered
        serviceScope.launch {
            val api = GoogleBooksAPI()
            if (!::authorList.isInitialized) {
                Log.i("BookScanService", "loading authors")
                authorList = loadAuthorsFromRaw()
            }
            while (isRunning) {
                // in case the cookie expired
                if (!RetrofitClient.isAuthenticated()) {
                    Log.i("BookScanService", "User not authenticated, service stopped")
                    deactivateService()
                    stopSelf()
                    return@launch
                }

                val prefs = getSharedPreferences("service", Context.MODE_PRIVATE)
                prefs.edit().putLong(LAST_EXECUTION_TIME, System.currentTimeMillis()).apply()
                delay(interval) // wait first in case the user spam the activate button
                val selectedAuthors = authorList.shuffled().take(authorCount)
                for (author in selectedAuthors) {
                    Log.i("searchByAuthor", "Author: $author")
                    var page = 1
                    var success = 0
                    while (success == 0) {
                        val result = api.searchByAuthor(author, page)
                        if (result.bookInfos.isEmpty()) {
                            Log.w("searchByAuthor", "No books for $author")
                            break
                        }
                        success = fetchServerResponse(author, result.bookInfos)
                        when (success) {
                            -1 -> {
                                errorCount++
                                if (errorCount >= MAX_SERVER_ERROR) {
                                    Log.w("BookScanService", "Too many server errors ($errorCount), service stopped")
                                    deactivateService()
                                    stopSelf()
                                    return@launch
                                }
                                break
                            }
                            else -> {
                                currentRegistered += success
                                page++
                            }
                        }
                    }
                }
                updateNotification(getString(R.string.service_notification_update_content, currentRegistered))
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        saveRegisteredCount(currentRegistered)
        isRunning = false
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.service_channel_name)
            val descriptionText = getString(R.string.service_channel_description)
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(content: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.service_notification_title))
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(content: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.service_notification_title))
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIF_ID, notification)
    }

    private fun loadAuthorsFromRaw(): List<String> {
        val inputStream = resources.openRawResource(R.raw.authors)
        return inputStream.bufferedReader().readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    private suspend fun fetchServerResponse(author: String, books: List<BookInfos>) : Int {
        return when (val response = repository.registerBooksByAuthor(this, author, books)) {
            is ApiResponse.Success -> response.data.persisted
            is ApiResponse.Error<*> -> {
                Log.w("fetchServerResponse", "code: ${response.code}, ${response.message}")
                -1
            }
            else -> throw AssertionError()
        }
    }

    companion object {
        const val CHANNEL_ID = "book_scan_channel"
        const val NOTIF_ID = 42
        const val LAST_EXECUTION_TIME = "last_execution_time"
        const val MAX_SERVER_ERROR = 3
    }
}

// TODO: DataStore https://developer.android.com/topic/libraries/architecture/datastore?hl=fr

fun Context.toggleBookScanService(isRunning: Boolean, authorCount: Int, intervalMillis: Long) {
    val intent = Intent(this, BookScanService::class.java)

    Log.i("toggleBookScanService", "toggle service : $isRunning")
    if (isRunning) {
        val servicePrefs = ServicePrefs(authorCount, intervalMillis)
        saveServicePrefs(servicePrefs)
        ContextCompat.startForegroundService(this, intent)
    } else {
        stopService(intent)
    }
    setBookScanServiceActive(isRunning)
}

fun Context.deactivateService() {
    Log.i("deactivateService", "deactivate service")
    val intent = Intent(this, BookScanService::class.java)
    stopService(intent)
    setBookScanServiceActive(false)
}

fun Context.isBookScanServiceActive(): Boolean {
    return getSharedPreferences("service", Context.MODE_PRIVATE)
        .getBoolean("activeService", false)
}

fun Context.setBookScanServiceActive(active: Boolean) {
    getSharedPreferences("service", Context.MODE_PRIVATE).edit().apply {
        putBoolean("activeService", active)
        apply()
    }
}

data class ServicePrefs(val authorCount: Int, val intervalMillis: Long, val registered: Long = 0)

fun Context.saveServicePrefs(servicePrefs: ServicePrefs) {
    getSharedPreferences("service", Context.MODE_PRIVATE).edit().apply {
        putInt("authorCount", servicePrefs.authorCount)
        putLong("intervalMillis", servicePrefs.intervalMillis)
        apply()
    }
}

fun Context.saveRegisteredCount(registered: Long) {
    getSharedPreferences("service", Context.MODE_PRIVATE).edit().apply {
        putLong("registered", registered)
        apply()
    }
}

fun Context.getServicePrefs(): ServicePrefs {
    val prefs = getSharedPreferences("service", Context.MODE_PRIVATE)
    val count = prefs.getInt("authorCount", 3)
    val interval = prefs.getLong("intervalMillis", IntervalMode.HOURS.minValue * IntervalMode.HOURS.toMillis)
    val registered = prefs.getLong("registered", 0L)
    return ServicePrefs(count, interval, registered)
}
