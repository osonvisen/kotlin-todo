package no.sonvisen.todo

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary

/** Replaces the system clock from ClockConfiguration with a TestClock in every integration test. */
@TestConfiguration(proxyBeanMethods = false)
class TestClockConfiguration {

    @Bean
    @Primary
    fun testClock(): TestClock = TestClock()
}
