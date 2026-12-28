package com.example.fbcv.data

import com.example.fbcv.data.remote.AuthApi
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private val server = MockWebServer()
    private lateinit var repository: AuthRepository

    @Before
    fun setUp() {
        server.start()
        repository = AuthRepository(AuthApi.create(server.url("/").toString()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun respond(code: Int, body: String) {
        server.enqueue(
            MockResponse().setResponseCode(code)
                .setHeader("Content-Type", "application/json")
                .setBody(body)
        )
    }

    private val userJson = """{"id":"u1","nombre":"Ana","email":"ana@ejemplo.com"}"""
    private val user = User("u1", "Ana", "ana@ejemplo.com")

    @Test
    fun loginSendsCredentialsAndReturnsUser() = runBlocking {
        respond(200, userJson)

        val result = repository.login(" ana@ejemplo.com ", "secreto1")

        assertEquals(AuthResult.Success(user), result)
        val request = server.takeRequest()
        assertEquals("/api/auth/login", request.path)
        assertEquals("""{"email":"ana@ejemplo.com","password":"secreto1"}""", request.body.readUtf8())
    }

    @Test
    fun registerSendsNameAndReturnsUser() = runBlocking {
        respond(201, userJson)

        val result = repository.register(" Ana ", "ana@ejemplo.com", "secreto1")

        assertEquals(AuthResult.Success(user), result)
        val request = server.takeRequest()
        assertEquals("/api/auth/registro", request.path)
        assertEquals(
            """{"nombre":"Ana","email":"ana@ejemplo.com","password":"secreto1"}""",
            request.body.readUtf8()
        )
    }

    @Test
    fun serverErrorMessageIsShown() = runBlocking {
        respond(401, """{"mensaje":"Email o contraseña incorrectos"}""")

        val result = repository.login("ana@ejemplo.com", "mala123")

        assertEquals(AuthResult.Failure("Email o contraseña incorrectos"), result)
    }

    @Test
    fun errorWithoutMessageGivesGenericText() = runBlocking {
        respond(500, "<html>boom</html>")

        val result = repository.login("ana@ejemplo.com", "secreto1")

        assertEquals(AuthResult.Failure(AuthRepository.ERROR_SERVER), result)
    }

    @Test
    fun unreachableServerGivesConnectionError() = runBlocking {
        server.shutdown()

        val result = repository.login("ana@ejemplo.com", "secreto1")

        assertEquals(AuthResult.Failure(AuthRepository.ERROR_CONNECTION), result)
    }

    @Test
    fun unreadableSuccessBodyGivesGenericText() = runBlocking {
        respond(200, "<html>portal wifi</html>")

        val result = repository.login("ana@ejemplo.com", "secreto1")

        assertEquals(AuthResult.Failure(AuthRepository.ERROR_SERVER), result)
    }
}
