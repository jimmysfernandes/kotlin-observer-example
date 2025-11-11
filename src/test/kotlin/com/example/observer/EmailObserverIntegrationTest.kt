package com.example.observer

import com.example.observer.application.EmailNotificationListener
import com.example.observer.application.EventManager
import com.example.observer.application.EventProducer
import com.example.observer.domain.EmailEvent
import com.example.observer.infra.HttpExternalEmailServiceClient
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.*
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.options
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.testcontainers.containers.GenericContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName

/**
 * Integration tests that combine:
 * - The Observer flow (producer -> event manager -> listener)
 * - WireMock simulating an external email HTTP service
 * - Testcontainers managing a Docker container to make this a true integration test
 *
 * The Docker container started by Testcontainers here is a simple Alpine container.
 * It does not play a functional role in the email flow, but demonstrates how Testcontainers
 * can be used to orchestrate external dependencies during integration tests.
 */
@Testcontainers
class EmailObserverIntegrationTest {

    companion object {
        @Container
        @JvmStatic
        val dummyContainer: GenericContainer<*> = GenericContainer(
            DockerImageName.parse("alpine:3.19")
        ).withCommand("sleep", "60")
    }

    private lateinit var wireMockServer: WireMockServer
    private lateinit var eventManager: EventManager
    private lateinit var producer: EventProducer

    @BeforeEach
    fun setUp() {
        wireMockServer = WireMockServer(options().dynamicPort())
        wireMockServer.start()
        configureFor("localhost", wireMockServer.port())

        // Default behavior: external service successfully sends emails
        stubFor(
            post(urlEqualTo("/email"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                )
        )

        val baseUrl = "http://localhost:${wireMockServer.port()}"
        val emailClient = HttpExternalEmailServiceClient(baseUrl)
        val listener = EmailNotificationListener(emailClient)

        eventManager = EventManager()
        eventManager.registerListener(EmailEvent::class.java, listener)

        producer = EventProducer(eventManager)
    }

    @AfterEach
    fun tearDown() {
        wireMockServer.stop()
    }

    @Test
    fun `should send email when event is produced`() {
        val userEmail = "integration@example.com"

        producer.produceWelcomeEmail(userEmail)

        verify(
            postRequestedFor(urlEqualTo("/email"))
                .withRequestBody(matchingJsonPath("$.to", equalTo(userEmail)))
        )
    }

    @Test
    fun `should fail when external email service returns server error`() {
        // Reconfigure WireMock to simulate external system failure
        wireMockServer.resetAll()

        stubFor(
            post(urlEqualTo("/email"))
                .willReturn(
                    aResponse()
                        .withStatus(500)
                )
        )

        val exception = assertThrows<RuntimeException> {
            producer.produceWelcomeEmail("failure@example.com")
        }

        Assertions.assertTrue(
            exception.message?.contains("Failed to send email") == true,
            "Expected failure message when external service returns HTTP 500"
        )

        verify(postRequestedFor(urlEqualTo("/email")))
    }
}
