package io.github.colonelpanic8.freefall.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomProviderTest {
    @Test
    fun `base url gets the signaling path appended once`() {
        val provider = CustomProvider("", "https://api.example.test/v1/", "key", "model")
        assertEquals("https://api.example.test/v1/realtime/sd", provider.endpointUrl)
        assertEquals(
            "https://api.example.test/v1/realtime/sd",
            provider.copy(baseUrl = "https://api.example.test/v1/realtime/sd").endpointUrl,
        )
    }

    @Test
    fun `validation rejects missing fields and non-http urls`() {
        assertTrue(parseCustomProvider("", "ftp://example.test", "key", "model").isFailure)
        assertTrue(parseCustomProvider("", "http://example.test", "key", "model").isFailure)
        assertTrue(parseCustomProvider("", "https://example.test", "", "model").isFailure)
        assertTrue(parseCustomProvider("", "https://example.test", "key", " ").isFailure)
        val provider = parseCustomProvider(" Relay ", "https://example.test/v1/", " key ", " model ").getOrThrow()
        assertEquals("Relay", provider.name)
        assertEquals("Relay", provider.displayName)
        assertEquals("Relay · model · example.test", provider.description)
        assertEquals("https://example.test/v1", provider.baseUrl)
        assertEquals("key", provider.apiKey)
        assertEquals("model", provider.model)
        assertEquals(
            "http://localhost:8080/realtime/sd",
            parseCustomProvider("", "http://localhost:8080", "key", "model").getOrThrow().endpointUrl,
        )
    }
}
