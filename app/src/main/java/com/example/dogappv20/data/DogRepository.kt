package com.example.dogappv20.data

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class DogRepository @Inject constructor(private val api: DogApi) {
    private val mutex = Mutex()
    private var breeds: List<String>? = null

    suspend fun suggestions(input: String): List<String> {
        val prefix = input.trim()
        if (prefix.length < 2) return emptyList()
        val all = mutex.withLock {
            breeds ?: api.breeds().message.keys.sorted().also { breeds = it }
        }
        return all.filter { it.startsWith(prefix, ignoreCase = true) }
    }

    suspend fun image(breed: String): String = api.image(breed.trim().lowercase()).message
}
