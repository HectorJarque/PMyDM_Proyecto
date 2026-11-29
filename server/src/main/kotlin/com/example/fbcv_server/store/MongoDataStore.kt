package com.example.fbcv_server.store

import com.example.fbcv_server.model.Club
import com.example.fbcv_server.model.Competicion
import com.example.fbcv_server.model.Jugador
import com.example.fbcv_server.model.Partido
import com.example.fbcv_server.model.Usuario
import com.example.fbcv_server.repository.ClubRepository
import com.example.fbcv_server.repository.CompeticionRepository
import com.example.fbcv_server.repository.JugadorRepository
import com.example.fbcv_server.repository.PartidoRepository
import com.example.fbcv_server.repository.UsuarioRepository
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

@Component
@Profile("!demo")
class MongoDataStore(
    private val clubRepository: ClubRepository,
    private val competicionRepository: CompeticionRepository,
    private val partidoRepository: PartidoRepository,
    private val jugadorRepository: JugadorRepository,
    private val usuarioRepository: UsuarioRepository
) : DataStore {

    override fun clubes(): List<Club> = clubRepository.findAll()
    override fun club(id: String): Club? = clubRepository.findById(id).orElse(null)
    override fun clubesPorNombre(texto: String): List<Club> =
        clubRepository.findByNombreContainingIgnoreCase(texto)

    override fun competiciones(): List<Competicion> = competicionRepository.findAll()
    override fun competicion(id: String): Competicion? = competicionRepository.findById(id).orElse(null)

    override fun partidos(): List<Partido> = partidoRepository.findAll()
    override fun partidosEnDirecto(): List<Partido> = partidoRepository.findByEnDirectoTrue()
    override fun partido(id: String): Partido? = partidoRepository.findById(id).orElse(null)
    override fun partidosDeClub(clubId: String): List<Partido> =
        partidoRepository.findByLocalClubIdOrVisitanteClubId(clubId, clubId)

    override fun jugadoresDeClub(clubId: String): List<Jugador> = jugadorRepository.findByClubId(clubId)

    override fun usuarioPorEmail(email: String): Usuario? = usuarioRepository.findByEmail(email)
    override fun existeUsuario(email: String): Boolean = usuarioRepository.existsByEmail(email)
    override fun guardarUsuario(usuario: Usuario): Usuario = usuarioRepository.save(usuario)

    override fun estado(): String =
        try {
            "ok (${clubRepository.count()} clubes)"
        } catch (e: Exception) {
            "error: ${e.javaClass.simpleName}"
        }
}
