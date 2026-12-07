package no.sonvisen.todo.web

import com.jayway.jsonpath.JsonPath
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.assertj.MockMvcTester
import org.springframework.test.web.servlet.assertj.MvcTestResult

// Small helpers so the tests read like the HTTP calls a client makes.

fun MockMvcTester.postJson(uri: String, json: String): MvcTestResult =
    post().uri(uri).contentType(MediaType.APPLICATION_JSON).content(json).exchange()

fun MockMvcTester.patchJson(uri: String, json: String): MvcTestResult =
    patch().uri(uri).contentType(MediaType.APPLICATION_JSON).content(json).exchange()

/** Reads the "id" field from a JSON response body. */
fun MvcTestResult.id(): Int = JsonPath.read(response.contentAsString, "$.id")

/** An id that no row will have: the identity columns start at 1 and never get near Int.MAX_VALUE. */
const val MISSING_ID = Int.MAX_VALUE
