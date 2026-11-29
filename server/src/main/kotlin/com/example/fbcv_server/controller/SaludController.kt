package com.example.fbcv_server.controller

import com.example.fbcv_server.store.DataStore
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class SaludController(private val datos: DataStore) {

    @GetMapping("/api/salud")
    fun salud(): Map<String, String> =
        mapOf("servidor" to "ok", "baseDeDatos" to datos.estado())
}
