package no.sonvisen.todo.web

import no.sonvisen.todo.application.InboxItemNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ErrorHandler {
    @ExceptionHandler(InboxItemNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun inboxItemNotFound(){}
    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun invalidRequest() {
    }
}