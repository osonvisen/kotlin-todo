package no.sonvisen.todo

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** A clock that stands still until a test moves it, so "now" is under the test's control. */
class TestClock(private var now: Instant = Instant.parse("2026-01-01T09:00:00Z")) : Clock() {

    fun setTo(instant: Instant) {
        now = instant
    }

    override fun instant(): Instant = now

    override fun getZone(): ZoneId = ZoneOffset.UTC

    // A snapshot in the requested zone; nothing in the app changes zone today.
    override fun withZone(zone: ZoneId): Clock = fixed(now, zone)
}
