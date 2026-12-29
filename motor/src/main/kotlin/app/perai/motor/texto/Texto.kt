package app.perai.motor.texto

import java.text.Normalizer

private val ACENTOS = Regex("\\p{Mn}+")
private val INVISIVEIS = Regex("[\\u200B-\\u200F\\u202A-\\u202E\\u2060-\\u2069\\uFEFF]")
private val ESPACOS = Regex("\\s+")

/** Minúsculas, sem acento e sem caracteres invisíveis (truque usado para fugir de filtros). */
internal fun normalizar(texto: String): String =
    Normalizer.normalize(semInvisiveis(texto), Normalizer.Form.NFKD)
        .replace(ACENTOS, "")
        .lowercase()
        .replace(ESPACOS, " ")
        .trim()

internal fun semInvisiveis(texto: String): String = texto.replace(INVISIVEIS, "")

internal fun soDigitos(texto: String): String = texto.filter { it in '0'..'9' }
