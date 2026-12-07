package no.sonvisen.todo

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import

/**
 * Shared setup for tests that run the whole application against a real PostgreSQL.
 * Every test class using it gets the same configuration, so Spring caches and reuses
 * one application context (and one database container) across all of them.
 * The system clock is replaced with a TestClock that the tests control.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class, TestClockConfiguration::class)
annotation class IntegrationTest
