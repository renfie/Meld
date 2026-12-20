/*
 * Meld Connect extension, modified 2026-12-20.
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.metrolist.shared.cast

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToInt

/**
 * Native MA playback reuses Meld's existing HTTP cast proxy rather than audio capture.
 * Commands are scoped to the queue item we loaded, so unrelated playback is not controlled.
 */
internal class MusicAssistantCastSession(
    private val scope: CoroutineScope,
    private val api: MusicAssistantApi,
    device: CastDevice,
) : CastSession {
    private val id = requireNotNull(device.endpoint)
    private val _state = MutableStateFlow(CastSessionState())
    override val state: StateFlow<CastSessionState> = _state.asStateFlow()
    private val lock = Mutex()
    private var poll: Job? = null
    private var url: String? = null
    private var started = false
    private var requestedPositionMs = 0L

    override suspend fun load(
        mediaUrl: String,
        media: CastMedia,
        positionMs: Long,
        autoplay: Boolean,
        volume: Float,
        mediaGeneration: Long,
    ) {
        poll?.cancelAndJoin()
        lock.withLock {
            if (started) stopOwned()
            url = mediaUrl
            started = false
            requestedPositionMs = positionMs
            val remoteVolume = api.player(id)?.number("volume_level")?.div(100)?.toFloat()?.coerceIn(0f, 1f) ?: volume
            _state.value = CastSessionState(
                connected = true,
                isPlaying = false,
                isBuffering = autoplay,
                positionMs = positionMs,
                durationMs = media.durationMs,
                volume = remoteVolume,
                mediaGeneration = mediaGeneration,
            )
            if (autoplay) startLocked()
        }
        poll = scope.launch {
            var failures = 0
            while (true) {
                delay(1_500)
                try {
                    lock.withLock { refreshLocked() }
                    failures = 0
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    if (++failures >= 3) {
                        _state.value = _state.value.copy(connected = false)
                        return@launch
                    }
                }
            }
        }
    }

    private suspend fun startLocked() {
        val current = requireNotNull(url)
        api.playTrack(id, current)
        started = true
        // MA play_media returns after loading; wait for its current item before seeking.
        repeat(30) {
            val queue = api.queue(id)
            if (assistantOwnsTrack(queue, current) &&
                queue?.text("state")?.lowercase() in setOf("playing", "paused")) {
                if (requestedPositionMs >= 1_000) {
                    api.control(id, "seek", "position", (requestedPositionMs / 1_000).toInt())
                }
                refreshLocked()
                return
            }
            delay(300)
        }
        stopOwned()
        error("Music Assistant did not start the requested stream")
    }

    private suspend fun refreshLocked() {
        if (!started) return
        val current = url ?: return
        val queue = api.queue(id) ?: error("Music Assistant queue unavailable")
        val previous = _state.value
        val status = queue.text("state")?.lowercase()
        val remotePosition = ((queue.number("elapsed_time") ?: previous.positionMs / 1000.0) * 1000).toLong().coerceAtLeast(0)
        val same = assistantOwnsTrack(queue, current)
        if (!same) {
            val ended = castPlaybackEndedNearDuration(previous.isPlaying, status == "idle", remotePosition,
                previous.durationMs, previous.positionMs, 1_500)
            _state.value = previous.copy(connected = ended, isPlaying = false, isBuffering = false, hasEnded = ended)
            started = false
            return
        }
        val playing = status == "playing"
        val ended = castPlaybackEndedNearDuration(previous.isPlaying, status == "idle", remotePosition,
            previous.durationMs, previous.positionMs, 1_500)
        val volume = api.player(id)?.number("volume_level")?.div(100)?.toFloat()?.coerceIn(0f, 1f) ?: previous.volume
        _state.value = previous.copy(
            isPlaying = playing,
            isBuffering = status == "buffering",
            positionMs = if (ended) previous.durationMs else remotePosition,
            volume = volume,
            hasEnded = previous.hasEnded || ended,
        )
    }

    private suspend fun requireOwned() {
        check(started && url?.let { assistantOwnsTrack(api.queue(id), it) } == true) {
            "Music Assistant is no longer playing the Meld stream"
        }
    }

    override suspend fun play() = lock.withLock {
        if (!started) startLocked()
        else { requireOwned(); api.control(id, "play"); refreshLocked() }
    }

    override suspend fun pause() = lock.withLock {
        if (started) { requireOwned(); api.control(id, "pause"); refreshLocked() }
    }

    override suspend fun seekTo(positionMs: Long) = lock.withLock {
        requestedPositionMs = positionMs.coerceAtLeast(0)
        if (started) {
            requireOwned()
            api.control(id, "seek", "position", (requestedPositionMs / 1000).toInt())
        }
        _state.value = _state.value.copy(positionMs = requestedPositionMs)
    }

    override suspend fun setVolume(volume: Float) = lock.withLock {
        val level = (volume.coerceIn(0f, 1f) * 100).roundToInt()
        if (started) requireOwned()
        api.control(id, "volume_set", "volume_level", level)
        _state.value = _state.value.copy(volume = level / 100f)
    }

    private suspend fun stopOwned() {
        if (started && url?.let { assistantOwnsTrack(api.queue(id), it) } == true) api.control(id, "stop")
        started = false
    }

    override suspend fun stop() = lock.withLock {
        stopOwned()
        _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
    }

    override fun close() {
        poll?.cancel()
        _state.value = _state.value.copy(connected = false)
    }
}
