package com.example.fbcv.data

import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.File
import java.io.IOException
import java.nio.charset.StandardCharsets

/** Ficha federativa del jugador. Los valores por defecto permiten leer ficheros incompletos. */
data class PlayerProfile(
    val nombre: String = "",
    val apellidos: String = "",
    val dni: String = "",
    /** dd/mm/aaaa */
    val fechaNacimiento: String = "",
    val telefono: String = "",
    val licencia: String = "",
    val club: String = "",
    val categoria: String = "",
    val dorsal: String = "",
    val posicion: String = ""
)

/** Guarda la ficha de cada usuario en un fichero JSON dentro de [folder]. */
class ProfileStore(private val folder: File) {

    private val gson = Gson()

    private fun file(userId: String) = File(folder, "ficha_$userId.json")

    /** null si no hay ficha o el fichero está dañado. */
    fun load(userId: String): PlayerProfile? {
        val file = file(userId)
        if (!file.isFile) return null
        return try {
            gson.fromJson(file.readText(StandardCharsets.UTF_8), PlayerProfile::class.java)
        } catch (e: JsonParseException) {
            null
        }
    }

    @Throws(IOException::class)
    fun save(userId: String, profile: PlayerProfile) {
        // Se escribe aparte y se renombra, para no dejar la ficha a medias si algo falla.
        val temporary = File(folder, "ficha_$userId.tmp")
        temporary.writeText(gson.toJson(profile), StandardCharsets.UTF_8)
        if (!temporary.renameTo(file(userId))) {
            temporary.copyTo(file(userId), overwrite = true)
            temporary.delete()
        }
    }
}
