package com.example.androidproject.network

import java.io.IOException
import kotlinx.coroutines.delay
import retrofit2.HttpException

suspend fun <T> retryTransient(
    times: Int = 3,
    initialDelayMs: Long = 500L,
    block: suspend () -> T,
): T {
    var pause = initialDelayMs
    repeat(times - 1) {
        try {
            return block()
        } catch (e: IOException) {
            // Временный сбой сети или тайм-аут — ждём и повторяем
        } catch (e: HttpException) {
            if (e.code() !in 500..599) throw e
            // Временная ошибка на сервере (5xx) — ждём и повторяем
        }
        delay(pause)
        pause *= 2
    }
    return block()
}