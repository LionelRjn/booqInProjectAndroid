package fr.uge.booqin.api.user

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.util.concurrent.ConcurrentHashMap

class PersistentCookieJar : CookieJar {
    private val cookiesMap = ConcurrentHashMap<String, MutableList<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        // Sauvegarder les cookies pour l'URL spécifique
        cookiesMap[url.host] = cookies.toMutableList()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        // Charger les cookies pour l'URL spécifique
        return cookiesMap[url.host] ?: emptyList()
    }
}