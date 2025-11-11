package com.example.observer.infra

import com.example.observer.ports.ExternalEmailServiceClient
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

/**
 * Simple HTTP based implementation of [ExternalEmailServiceClient].
 *
 * It calls a remote service at POST {baseUrl}/email with a JSON payload.
 * WireMock will simulate this external service during integration tests.
 */
class HttpExternalEmailServiceClient(
    private val baseUrl: String,
    private val httpClient: HttpClient = HttpClient.newHttpClient()
) : ExternalEmailServiceClient {

    override fun sendEmail(to: String, subject: String, content: String) {
        val bodyJson = """
            {
              "to": "$to",
              "subject": "$subject",
              "content": "$content"
            }
        """.trimIndent()

        val request = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl/email"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(bodyJson))
            .build()

        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())

        if (response.statusCode() >= 400) {
            throw RuntimeException("Failed to send email. Status code: ${response.statusCode()}")
        }
    }
}
