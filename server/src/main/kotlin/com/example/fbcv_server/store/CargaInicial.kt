package com.example.fbcv_server.store

import com.example.fbcv_server.model.Club
import com.example.fbcv_server.model.Competicion
import com.example.fbcv_server.model.Jugador
import com.example.fbcv_server.model.Partido
import com.example.fbcv_server.repository.ClubRepository
import com.example.fbcv_server.repository.CompeticionRepository
import com.example.fbcv_server.repository.JugadorRepository
import com.example.fbcv_server.repository.PartidoRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.dao.DataAccessException
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

/** Rellena las colecciones vacías con src/main/resources/datos. Nunca pisa datos que ya existan. */
@Component
@Profile("!demo")
class CargaInicial(
    private val mapper: JsonMapper,
    private val clubes: ClubRepository,
    private val competiciones: CompeticionRepository,
    private val partidos: PartidoRepository,
    private val jugadores: JugadorRepository
) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        try {
            cargarSiVacia(clubes.count(), { leer(mapper, Ficheros.CLUBES, Array<Club>::class.java) }) {
                clubes.saveAll(it)
            }
            cargarSiVacia(competiciones.count(), { leer(mapper, Ficheros.COMPETICIONES, Array<Competicion>::class.java) }) {
                competiciones.saveAll(it)
            }
            cargarSiVacia(partidos.count(), { leer(mapper, Ficheros.PARTIDOS, Array<Partido>::class.java) }) {
                partidos.saveAll(it)
            }
            cargarSiVacia(jugadores.count(), { leer(mapper, Ficheros.JUGADORES, Array<Jugador>::class.java) }) {
                jugadores.saveAll(it)
            }
        } catch (e: DataAccessException) {
            // El servidor arranca igual; /api/salud indica que la base de datos falla.
            log.warn("No se han podido cargar los datos de ejemplo: ¿está MongoDB en marcha?", e)
        }
    }
}

fun <T> cargarSiVacia(cuantos: Long, leer: () -> List<T>, guardar: (List<T>) -> Unit) {
    if (cuantos == 0L) guardar(leer())
}
