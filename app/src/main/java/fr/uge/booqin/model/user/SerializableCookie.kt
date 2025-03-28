package fr.uge.booqin.model.user

import kotlinx.serialization.Serializable
import okhttp3.Cookie

@Serializable
data class SerializableCookie(
    val name: String,
    val value: String,
    val domain: String,
    val path: String = "/",
    val expiresAt: Long,
    val secure: Boolean,
    val httpOnly: Boolean
)

fun Cookie.toSerializable(): SerializableCookie = SerializableCookie(
    name = name,
    value = value,
    domain = domain,
    path = path,
    expiresAt = expiresAt,
    secure = secure,
    httpOnly = httpOnly
)

fun SerializableCookie.toCookie(): Cookie = Cookie.Builder()
    .name(name)
    .value(value)
    .domain(domain)
    .path(path)
    .expiresAt(expiresAt)
    .apply {
        if (secure) secure()
        if (httpOnly) httpOnly()
    }
    .build()

fun Cookie.hasExpired(): Boolean {
    return expiresAt < System.currentTimeMillis()
}