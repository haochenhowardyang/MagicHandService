package com.boneclaw.core.network.api

import com.boneclaw.core.network.BuildConfig
import com.boneclaw.core.network.dto.ChatRequestDto
import com.boneclaw.core.network.dto.ChatStreamEventDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatStreamHandler @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {
    fun streamChat(request: ChatRequestDto): Flow<ChatStreamEventDto> = callbackFlow {
        val requestBody = json.encodeToString(request)
            .toRequestBody("application/json".toMediaType())

        val sseRequest = Request.Builder()
            .url("${BuildConfig.BASE_URL}chat/stream")
            .post(requestBody)
            .header("Accept", "text/event-stream")
            .header("Cache-Control", "no-cache")
            .build()

        val eventSourceListener = object : EventSourceListener() {
            override fun onEvent(
                eventSource: EventSource,
                id: String?,
                type: String?,
                data: String
            ) {
                try {
                    val event = json.decodeFromString<ChatStreamEventDto>(data)
                    trySend(event)
                } catch (e: Exception) {
                    // Log parsing error but continue
                }
            }

            override fun onClosed(eventSource: EventSource) {
                close()
            }

            override fun onFailure(
                eventSource: EventSource,
                t: Throwable?,
                response: Response?
            ) {
                close(t ?: Exception("SSE connection failed: ${response?.message}"))
            }

            override fun onOpen(eventSource: EventSource, response: Response) {
                // Connection opened successfully
            }
        }

        val eventSource = EventSources.createFactory(okHttpClient)
            .newEventSource(sseRequest, eventSourceListener)

        awaitClose {
            eventSource.cancel()
        }
    }
}
