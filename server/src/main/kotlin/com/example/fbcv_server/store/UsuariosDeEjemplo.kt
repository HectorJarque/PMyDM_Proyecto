package com.example.fbcv_server.store

import com.example.fbcv_server.model.Usuario
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.dao.DataAccessException
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

/** Cuenta de prueba de datos/Usuarios.json (las credenciales están en el README). */
data class UsuarioEjemplo(val nombre: String, val email: String, val password: String)

/** Crea las cuentas de prueba que falten, con MongoDB o en modo demo. */
@Component
class UsuariosDeEjemplo(private val datos: DataStore, private val mapper: JsonMapper) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(javaClass)
    private val encoder = BCryptPasswordEncoder()

    override fun run(args: ApplicationArguments) {
        try {
            leer(mapper, Ficheros.USUARIOS, Array<UsuarioEjemplo>::class.java)
                .filterNot { datos.existeUsuario(it.email) }
                .forEach {
                    datos.guardarUsuario(
                        Usuario(nombre = it.nombre, email = it.email, passwordHash = encoder.encode(it.password)!!)
                    )
                }
        } catch (e: DataAccessException) {
            log.warn("No se han podido crear los usuarios de ejemplo: ¿está MongoDB en marcha?", e)
        }
    }
}
