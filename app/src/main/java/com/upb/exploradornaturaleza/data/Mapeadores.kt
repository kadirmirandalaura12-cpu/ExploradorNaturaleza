package com.upb.exploradornaturaleza.data

import com.upb.exploradornaturaleza.data.local.DatoGatoCacheEntity
import com.upb.exploradornaturaleza.data.remote.ClimaResponseDto
import com.upb.exploradornaturaleza.data.remote.DatoGatoDto
import com.upb.exploradornaturaleza.data.remote.RazasResponseDto
import com.upb.exploradornaturaleza.model.Clima
import com.upb.exploradornaturaleza.model.DatoGato
import com.upb.exploradornaturaleza.model.Raza

// "2026-12-03T08:30" -> "08:30"
fun ClimaResponseDto.aClima(): Clima =
    Clima(
        temperatura = current.temperatura,
        humedad = current.humedad,
        viento = current.viento,
        hora = current.time.substringAfter("T")
    )

// {"akita": [], "african": ["wild"]} -> [Raza("akita", []), Raza("african", ["wild"])]
fun RazasResponseDto.aRazas(): List<Raza> =
    message.map { (nombre, subrazas) -> Raza(nombre = nombre, subrazas = subrazas) }

fun DatoGatoDto.aDatoGato(): DatoGato =
    DatoGato(texto = fact, longitud = length)

fun DatoGato.aEntidadCache(): DatoGatoCacheEntity =
    DatoGatoCacheEntity(texto = texto, longitud = longitud)

fun DatoGatoCacheEntity.aDatoGato(): DatoGato =
    DatoGato(texto = texto, longitud = longitud)
