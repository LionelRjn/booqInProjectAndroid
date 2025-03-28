package fr.uge.booqin.api.user

import android.content.Context
import android.util.Log
import fr.uge.booqin.model.user.SerializableCookie
import fr.uge.booqin.model.user.hasExpired
import fr.uge.booqin.model.user.toCookie
import fr.uge.booqin.model.user.toSerializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.util.concurrent.ConcurrentHashMap

class PersistentCookieJar(context: Context) : CookieJar {
    private val prefs = context.getSharedPreferences("cookies", Context.MODE_PRIVATE)
    private val cookiesMap = ConcurrentHashMap<String, MutableList<Cookie>>()
    private val json = Json { ignoreUnknownKeys = true }

    init {
        loadCookies()
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookiesMap[url.host] = cookies.toMutableList()
        persistCookies()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookiesMap[url.host] ?: emptyList()
    }

    private fun persistCookies() {
        val editor = prefs.edit()
        for ((host, cookies) in cookiesMap) {
            val serializableCookies = cookies.map { it.toSerializable() }
            val jsonString = json.encodeToString(ListSerializer(SerializableCookie.serializer()), serializableCookies)
            editor.putString(host, jsonString)
        }
        editor.apply()
    }

    private fun loadCookies() {
        prefs.all.forEach { (host, value) ->
            if (value is String) {
                try {
                    val deserialized = json.decodeFromString(
                        ListSerializer(SerializableCookie.serializer()),
                        value
                    )
                    cookiesMap[host] = deserialized.map { it.toCookie() }.toMutableList()
                } catch (e: Exception) {
                    Log.e("loadCookies", e.toString())
                }
            }
        }
    }

    fun clear() {
        cookiesMap.clear()
        prefs.edit().clear().apply()
    }

    fun isAuthenticated(): Boolean {
        return cookiesMap.any { (_, cookies) ->
            cookies.any { cookie ->
                cookie.name == "JWT" && !cookie.hasExpired()
            }
        }
    }
}
