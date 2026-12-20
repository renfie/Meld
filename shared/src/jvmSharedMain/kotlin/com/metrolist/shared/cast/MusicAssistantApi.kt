/*
 * Meld Connect extension, modified 2026-12-20.
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.metrolist.shared.cast

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.put
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Music Assistant 2.11 REST API. Only the configured HTTPS server receives the token.
 * The HTTP audio stream is handled separately by Meld's receiver-address-bound CastProxyServer.
 */
class MusicAssistantApi(serverUrl: String, private val token: String, private val streamHost: String = "") {
    private val base = serverUrl.trim().toHttpUrl().also {
        require(it.isHttps && it.username.isEmpty() && it.password.isEmpty() &&
            it.query == null && it.fragment == null && it.encodedPath == "/") {
            "Enter the HTTPS origin of Music Assistant (without a path)"
        }
        require(token.isNotBlank()) { "Music Assistant access token required" }
    }
    private val apiUrl = base.newBuilder().addPathSegment("api").build()

    suspend fun devices(): List<CastDevice> {
        val result =
            command("players/all", buildJsonObject {
                put("return_unavailable", false)
                put("return_disabled", false)
            }) as? JsonArray ?: error("Invalid Music Assistant player list")
        return result.mapNotNull { item ->
            val player = item as? JsonObject ?: return@mapNotNull null
            val id = player.text("player_id")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            if (player.flag("available") == false || player.flag("enabled") == false ||
                player.flag("plays_audio") == false) return@mapNotNull null
            CastDevice(
                id = "music-assistant:" + id,
                name = player.text("display_name") ?: player.text("name") ?: id,
                protocol = CastProtocol.MUSIC_ASSISTANT,
                host = streamHost.trim().ifBlank { base.host },
                port = base.port,
                endpoint = id,
            )
        }.distinctBy { it.id }.sortedBy { it.name.lowercase() }
    }

    internal suspend fun command(command: String, args: JsonObject): JsonElement = withContext(Dispatchers.IO) {
        val body = buildJsonObject {
            put("message_id", UUID.randomUUID().toString())
            put("command", command)
            put("args", args)
        }
        val request = Request.Builder()
            .url(apiUrl)
            .header("Authorization", "Bearer " + token)
            .header("Accept", "application/json")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()
        client.newCall(request).execute().use { response ->
            // No response body or token in exceptions/logs.
            check(response.isSuccessful) { "Music Assistant request failed (HTTP " + response.code + ")" }
            val result = response.body?.string().orEmpty()
            if (result.isBlank()) JsonNull else Json.parseToJsonElement(result)
        }
    }

    internal suspend fun queue(id: String): JsonObject? =
        command("player_queues/get", buildJsonObject { put("queue_id", id) }) as? JsonObject

    internal suspend fun player(id: String): JsonObject? =
        command("players/get", buildJsonObject { put("player_id", id) }) as? JsonObject

    internal suspend fun control(id: String, action: String, valueKey: String? = null, value: Int = 0) {
        command("players/cmd/" + action, buildJsonObject {
            put("player_id", id)
            if (valueKey != null) put(valueKey, value)
        })
    }

    internal suspend fun playTrack(id: String, url: String) {
        command("player_queues/play_media", buildJsonObject {
            put("queue_id", id)
            // Explicitly classify the finite proxy stream as a track, not a radio or sound effect.
            put("media", "builtin://track/" + url)
            put("option", "replace")
        })
    }

    private companion object {
        val client = OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .connectTimeout(8, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
    }
}

internal fun JsonObject.text(key: String): String? = (get(key) as? JsonPrimitive)?.contentOrNull
internal fun JsonObject.flag(key: String): Boolean? = (get(key) as? JsonPrimitive)?.booleanOrNull
internal fun JsonObject.number(key: String): Double? = (get(key) as? JsonPrimitive)?.doubleOrNull

internal fun assistantOwnsTrack(queue: JsonObject?, url: String): Boolean {
    val item = queue?.get("current_item") as? JsonObject ?: return false
    val media = item["media_item"] as? JsonObject
    val uri = "builtin://track/" + url
    return item.text("uri") == uri || item.text("uri") == url ||
        media?.text("uri") == uri || media?.text("item_id") == url
}
