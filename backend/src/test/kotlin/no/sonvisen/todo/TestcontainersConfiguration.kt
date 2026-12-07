package no.sonvisen.todo

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.postgresql.PostgreSQLContainer

/**
 * Starts a throwaway PostgreSQL in Docker for the tests.
 * @ServiceConnection points the datasource at this container, overriding the
 * localhost:5433 URL in application.yaml, so tests never touch the local database.
 */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    fun postgresContainer(): PostgreSQLContainer = PostgreSQLContainer(POSTGRES_IMAGE)

    private companion object {
        // Same major version as docker-compose.yaml.
        const val POSTGRES_IMAGE = "postgres:18"
    }
}
