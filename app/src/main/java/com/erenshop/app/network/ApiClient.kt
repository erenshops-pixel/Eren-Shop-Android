
package com.erenshop.app.network

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    private const val BASE_URL = "https://eren-shop.wispbyte.app/"
    private const val PREFS_NAME = "eren_shop_session"
    private const val COOKIE_KEY = "session_cookies"

    private val gson = Gson()

    @Volatile
    private var initialized = false

    lateinit var retrofit: Retrofit
        private set

    lateinit var client: OkHttpClient
        private set

    fun initialize(context: Context) {
        if (initialized) return

        synchronized(this) {
            if (initialized) return

            val cookieJar = PersistentCookieJar(context.applicationContext)

            client = OkHttpClient.Builder()
                .cookieJar(cookieJar)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .writeTimeout(45, TimeUnit.SECONDS)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()

            initialized = true
        }
    }

    fun <T> createService(serviceClass: Class<T>): T {
        check(initialized) {
            "ApiClient.initialize(context) must be called first."
        }
        return retrofit.create(serviceClass)
    }

    fun clearSession() {
        if (!initialized) return
        (client.cookieJar as? PersistentCookieJar)?.clear()
    }

    private class PersistentCookieJar(context: Context) : CookieJar {

        private val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        private val lock = Any()

        private val cookieType =
            object : TypeToken<List<StoredCookie>>() {}.type

        override fun saveFromResponse(
            url: HttpUrl,
            cookies: List<Cookie>
        ) {
            synchronized(lock) {
                val stored = readCookies().toMutableList()

                for (cookie in cookies) {
                    stored.removeAll {
                        it.name == cookie.name &&
                        it.domain == cookie.domain &&
                        it.path == cookie.path
                    }

                    if (cookie.expiresAt > System.currentTimeMillis()) {
                        stored.add(
                            StoredCookie(
                                cookie.name,
                                cookie.value,
                                cookie.domain,
                                cookie.path,
                                cookie.expiresAt,
                                cookie.secure,
                                cookie.httpOnly,
                                cookie.hostOnly
                            )
                        )
                    }
                }

                writeCookies(stored)
            }
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            synchronized(lock) {
                val remaining = mutableListOf<StoredCookie>()
                val result = mutableListOf<Cookie>()

                for (item in readCookies()) {
                    if (item.expiresAt <= System.currentTimeMillis()) {
                        continue
                    }

                    val cookie = try {
                        val builder = Cookie.Builder()
                            .name(item.name)
                            .value(item.value)
                            .path(item.path)
                            .expiresAt(item.expiresAt)

                        if (item.hostOnly) {
                            builder.hostOnlyDomain(item.domain)
                        } else {
                            builder.domain(item.domain)
                        }

                        if (item.secure) builder.secure()
                        if (item.httpOnly) builder.httpOnly()

                        builder.build()
                    } catch (_: Exception) {
                        null
                    }

                    if (cookie != null) {
                        remaining.add(item)
                        if (cookie.matches(url)) result.add(cookie)
                    }
                }

                writeCookies(remaining)
                return result
            }
        }

        fun clear() {
            synchronized(lock) {
                preferences.edit().remove(COOKIE_KEY).apply()
            }
        }

        private fun readCookies(): List<StoredCookie> {
            val json = preferences.getString(COOKIE_KEY, null)
                ?: return emptyList()

            return try {
                gson.fromJson<List<StoredCookie>>(json, cookieType)
                    ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }
        }

        private fun writeCookies(cookies: List<StoredCookie>) {
            preferences.edit()
                .putString(COOKIE_KEY, gson.toJson(cookies))
                .apply()
        }
    }

    private data class StoredCookie(
        val name: String,
        val value: String,
        val domain: String,
        val path: String,
        val expiresAt: Long,
        val secure: Boolean,
        val httpOnly: Boolean,
        val hostOnly: Boolean
    )
}

