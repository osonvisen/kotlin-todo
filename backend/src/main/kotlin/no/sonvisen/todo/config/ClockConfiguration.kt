package no.sonvisen.todo.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock

/** The one source of "now" in the app, so tests can replace it with a clock they control. */
@Configuration(proxyBeanMethods = false)
class ClockConfiguration {

    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
