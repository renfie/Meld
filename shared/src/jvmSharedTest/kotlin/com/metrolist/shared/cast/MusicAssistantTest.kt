package com.metrolist.shared.cast

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class MusicAssistantTest {
    @Test
    fun recognizesOnlyOwnTrack() {
        val url = "http://192.168.10.2:57643/media/random.m4a"
        val own = Json.parseToJsonElement("""{"current_item":{"media_item":{"item_id":"$url","uri":"builtin://track/$url"}}}""").jsonObject
        val other = Json.parseToJsonElement("""{"current_item":{"media_item":{"item_id":"another-track"}}}""").jsonObject
        assertTrue(assistantOwnsTrack(own, url))
        assertFalse(assistantOwnsTrack(other, url))
        assertFalse(assistantOwnsTrack(null, url))
    }

    @Test
    fun accessTokenRequiresHttpsOrigin() {
        assertFailsWith<IllegalArgumentException> { MusicAssistantApi("http://server.local:8095", "test-token") }
        assertFailsWith<IllegalArgumentException> { MusicAssistantApi("https://server.example/path", "test-token") }
        assertFailsWith<IllegalArgumentException> { MusicAssistantApi("https://server.example", "") }
        MusicAssistantApi("https://server.example", "test-token")
    }
}
