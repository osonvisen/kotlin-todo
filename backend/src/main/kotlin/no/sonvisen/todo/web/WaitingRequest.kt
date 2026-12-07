package no.sonvisen.todo.web

import jakarta.validation.constraints.Pattern
import java.time.LocalDate

class WaitingRequest(
    @field:Pattern(regexp = ".*\\S.*", flags = [Pattern.Flag.DOTALL]) val waitingFor: String? = null,
    val followUpOn: LocalDate,
)