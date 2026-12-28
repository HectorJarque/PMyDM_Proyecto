package com.example.fbcv_server.store

import com.example.fbcv_server.model.Club
import com.example.fbcv_server.model.Competicion
import com.example.fbcv_server.model.Jugador
import com.example.fbcv_server.model.Partido
import com.example.fbcv_server.model.Usuario
import org.springframework.context.annotation.Profile
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Component
@Profile("demo")
class DemoDataStore(mapper: JsonMapper) : DataStore {

    private val datosClubes = leer(mapper, Ficheros.CLUBES, Array<Club>::class.java)
    private val datosCompeticiones = leer(mapper, Ficheros.COMPETICIONES, Array<Competicion>::class.java)
    private val datosPartidos = leer(mapper, Ficheros.PARTIDOS, Array<Partido>::class.java)
    private val datosJugadores = leer(mapper, Ficheros.JUGADORES, Array<Jugador>::class.java)
    private val usuarios = ConcurrentHashMap<String, Usuario>()

    override fun clubes(): List<Club> = datosClubes
    override fun club(id: String): Club? = datosClubes.firstOrNull { it.id == id }
    override fun clubesPorNombre(texto: String): List<Club> =
        datosClubes.filter { it.nombre.contains(texto, ignoreCase = true) }

    override fun competiciones(): List<Competicion> = datosCompeticiones
    override fun competicion(id: String): Competicion? = datosCompeticiones.firstOrNull { it.id == id }

    override fun partidos(): List<Partido> = datosPartidos
    override fun partidosEnDirecto(): List<Partido> = datosPartidos.filter { it.enDirecto }
    override fun partido(id: String): Partido? = datosPartidos.firstOrNull { it.id == id }
    override fun partidosDeClub(clubId: String): List<Partido> =
        datosPartidos.filter { it.local.clubId == clubId || it.visitante.clubId == clubId }

    override fun jugadoresDeClub(clubId: String): List<Jugador> =
        datosJugadores.filter { it.clubId == clubId }

    override fun usuarioPorEmail(email: String): Usuario? = usuarios[email]
    override fun existeUsuario(email: String): Boolean = usuarios.containsKey(email)
    override fun guardarUsuario(usuario: Usuario): Usuario {
        val guardado = usuario.copy(id = usuario.id ?: UUID.randomUUID().toString())
        usuarios[guardado.email] = guardado
        return guardado
    }

    override fun estado(): String = "modo demo, datos en memoria (${datosClubes.size} clubes)"
}

internal fun <T> leer(mapper: JsonMapper, nombre: String, tipo: Class<Array<T>>): List<T> {
    val texto = ClassPathResource("datos/$nombre.json").inputStream
        .use { String(it.readBytes(), Charsets.UTF_8) }
        .replace("\"_id\"", "\"id\"")
    return mapper.readValue(texto, tipo).toList()
}
