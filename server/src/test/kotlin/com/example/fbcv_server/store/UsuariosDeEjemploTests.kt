package com.example.fbcv_server.store

import com.example.fbcv_server.model.Usuario
import org.junit.jupiter.api.Test
import org.springframework.boot.DefaultApplicationArguments
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class UsuariosDeEjemploTests {

    private val mapper = JsonMapper.builder().addModule(kotlinModule()).build()
    private val datos = DemoDataStore(mapper)

    private fun arrancar() = UsuariosDeEjemplo(datos, mapper).run(DefaultApplicationArguments())

    @Test
    fun `al arrancar existen los usuarios del README con su contrasena cifrada`() {
        arrancar()

        listOf("ana@ejemplo.com" to "secreto1", "luis@ejemplo.com" to "secreto2").forEach { (email, clave) ->
            val usuario = assertNotNull(datos.usuarioPorEmail(email), email)
            assertTrue(BCryptPasswordEncoder().matches(clave, usuario.passwordHash), email)
        }
    }

    @Test
    fun `no se pisa una cuenta que ya existe`() {
        datos.guardarUsuario(Usuario(nombre = "Otra", email = "ana@ejemplo.com", passwordHash = "hash"))

        arrancar()

        assertEquals("hash", datos.usuarioPorEmail("ana@ejemplo.com")?.passwordHash)
    }
}
