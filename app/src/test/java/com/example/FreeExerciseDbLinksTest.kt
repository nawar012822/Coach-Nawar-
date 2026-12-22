package com.example

import com.example.data.local.ExtraExerciseSeed
import com.example.data.local.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class FreeExerciseDbLinksTest {

    @Test
    fun all92ExercisesHaveValidFreeExerciseDbUrls() {
        val allExercises = SeedData.exerciseCatalog + ExtraExerciseSeed.items
        assertEquals("Expected exactly 92 catalog exercises", 92, allExercises.size)
        assertEquals(
            "Expected exactly 92 Free Exercise DB slug mappings",
            92,
            SeedData.freeExerciseDbExerciseSlugs.size
        )

        val urlPattern = Regex(
            "^https://raw\\.githubusercontent\\.com/yuhonas/free-exercise-db/main/exercises/[A-Za-z0-9_\\-/]+/[01]\\.jpg$"
        )
        allExercises.forEach { exercise ->
            val startUrl = SeedData.freeExerciseDbImageUrl(exercise.id, 0)
            val endUrl = SeedData.freeExerciseDbImageUrl(exercise.id, 1)
            assertNotNull("Missing frame 0 URL for ${exercise.id}", startUrl)
            assertNotNull("Missing frame 1 URL for ${exercise.id}", endUrl)
            assertTrue("Invalid frame 0 URL format: $startUrl", urlPattern.matches(startUrl!!))
            assertTrue("Invalid frame 1 URL format: $endUrl", urlPattern.matches(endUrl!!))
        }
    }

    @Test
    fun all92FreeExerciseDbLinksReturnSuccessWithout404() {
        val urls = SeedData.freeExerciseDbExerciseSlugs.keys.sorted().flatMap { exerciseId ->
            listOf(
                "$exerciseId#0" to requireNotNull(SeedData.freeExerciseDbImageUrl(exerciseId, 0)),
                "$exerciseId#1" to requireNotNull(SeedData.freeExerciseDbImageUrl(exerciseId, 1))
            )
        }
        assertEquals(184, urls.size)

        val executor = Executors.newFixedThreadPool(12)
        try {
            val results = executor.invokeAll(
                urls.map { (label, url) -> Callable { label to probeUrl(url) } },
                60,
                TimeUnit.SECONDS
            ).mapIndexed { index, future ->
                if (future.isCancelled) {
                    urls[index].first to UrlProbeResult.NetworkError("timeout")
                } else {
                    future.get()
                }
            }

            val reachableCount = results.count { it.second !is UrlProbeResult.NetworkError }
            assumeTrue(
                "Network unavailable in this test environment; skipping live HTTP verification.",
                reachableCount > 0
            )

            val broken = results.mapNotNull { (label, result) ->
                when (result) {
                    is UrlProbeResult.HttpStatus ->
                        if (result.code in 200..299) null else "$label -> HTTP ${result.code}"
                    is UrlProbeResult.NetworkError ->
                        "$label -> ${result.reason}"
                }
            }
            assertTrue(
                "Broken Free Exercise DB image URLs (${broken.size}):\n${broken.joinToString("\n")}",
                broken.isEmpty()
            )
        } finally {
            executor.shutdownNow()
        }
    }

    private sealed interface UrlProbeResult {
        data class HttpStatus(val code: Int) : UrlProbeResult
        data class NetworkError(val reason: String) : UrlProbeResult
    }

    private fun probeUrl(urlString: String): UrlProbeResult {
        return try {
            val headCode = requestCode(urlString, "HEAD")
            val finalCode = if (headCode == HttpURLConnection.HTTP_BAD_METHOD || headCode == 501) {
                requestCode(urlString, "GET")
            } else {
                headCode
            }
            UrlProbeResult.HttpStatus(finalCode)
        } catch (e: IOException) {
            UrlProbeResult.NetworkError(e.javaClass.simpleName + ": " + e.message.orEmpty())
        }
    }

    private fun requestCode(urlString: String, method: String): Int {
        val conn = (URI(urlString).toURL().openConnection() as HttpURLConnection).apply {
            requestMethod = method
            instanceFollowRedirects = true
            connectTimeout = 5_000
            readTimeout = 5_000
        }
        return try {
            conn.responseCode
        } finally {
            conn.disconnect()
        }
    }
}
