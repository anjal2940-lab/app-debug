package com.tapas.redminote12.network

import com.tapas.redminote12.BuildConfig
import com.tapas.redminote12.model.DownloadLink
import com.tapas.redminote12.model.Post
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.regex.Pattern

/**
 * Pulls channel_post updates for the configured bot and turns them into
 * UI-ready [Post]s, newest first. A long-poll offset is kept so repeated
 * calls only return new posts.
 */
class TelegramRepository {

    private var lastOffset: Long? = null

    private val api: TelegramApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.telegram.org/bot${BuildConfig.TELEGRAM_BOT_TOKEN}/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TelegramApi::class.java)
    }

    /**
     * Fetches whatever new channel posts are available. Safe to call
     * repeatedly (e.g. pull-to-refresh); only returns posts not already
     * seen in a previous call within this process lifetime.
     */
    suspend fun fetchLatestPosts(): List<Post> {
        val response = api.getUpdates(offset = lastOffset, timeoutSeconds = 0)
        if (!response.ok || response.result.isEmpty()) return emptyList()

        lastOffset = response.result.maxOf { it.update_id } + 1

        return response.result
            .mapNotNull { it.channel_post }
            .map { toPost(it) }
            .sortedByDescending { it.timestampEpochSeconds }
    }

    private fun toPost(raw: ChannelPost): Post {
        val body = raw.text ?: raw.caption ?: ""
        val entityLinks = (raw.entities ?: raw.caption_entities ?: emptyList())
            .mapNotNull { entity -> entity.url?.let { DownloadLink(label = "Link", url = it) } }

        val plainLinks = extractPlainUrls(body)
            .filter { url -> entityLinks.none { it.url == url } }
            .map { DownloadLink(label = "Download", url = it) }

        return Post(
            id = raw.message_id,
            text = body,
            timestampEpochSeconds = raw.date,
            links = entityLinks + plainLinks
        )
    }

    private val urlPattern: Pattern = Pattern.compile(
        "(https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+)"
    )

    private fun extractPlainUrls(text: String): List<String> {
        val matcher = urlPattern.matcher(text)
        val urls = mutableListOf<String>()
        while (matcher.find()) {
            urls.add(matcher.group())
        }
        return urls
    }
}
