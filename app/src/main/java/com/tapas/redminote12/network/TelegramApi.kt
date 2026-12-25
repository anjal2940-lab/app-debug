package com.tapas.redminote12.network

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Thin Retrofit interface over the official Telegram Bot API.
 *
 * Reading a channel's posts this way requires the bot to be an
 * administrator of that channel (see https://t.me/RedmiNote12Updates) —
 * Telegram only pushes channel_post updates to bots that are members
 * with admin rights. No scraping, no unofficial endpoints.
 */
interface TelegramApi {

    @GET("getUpdates")
    suspend fun getUpdates(
        @Query("offset") offset: Long? = null,
        @Query("timeout") timeoutSeconds: Int = 30,
        @Query("allowed_updates") allowedUpdates: String = "[\"channel_post\"]"
    ): TelegramResponse
}

data class TelegramResponse(
    val ok: Boolean,
    val result: List<Update> = emptyList()
)

data class Update(
    val update_id: Long,
    val channel_post: ChannelPost? = null
)

data class ChannelPost(
    val message_id: Long,
    val date: Long,
    val text: String? = null,
    val caption: String? = null,
    val entities: List<MessageEntity>? = null,
    val caption_entities: List<MessageEntity>? = null
)

data class MessageEntity(
    val type: String,
    val offset: Int,
    val length: Int,
    val url: String? = null
)
