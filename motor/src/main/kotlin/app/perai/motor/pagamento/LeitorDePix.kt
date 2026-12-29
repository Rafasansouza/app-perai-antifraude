package app.perai.motor.pagamento

import java.math.BigDecimal

data class CodigoPix(
    val recebedor: String?,
    val cidade: String?,
    val valor: BigDecimal?,
    val chave: String?,
    /** false quando o código foi alterado ou copiado pela metade. */
    val integro: Boolean,
)

/** Lê o "Pix copia e cola", que segue o padrão EMV: identificador, tamanho e valor em sequência. */
object LeitorDePix {
    private const val INICIO = "000201"
    private const val DOMINIO_DO_PIX = "br.gov.bcb.pix"
    private val CONTAS = 26..51
    private const val VALOR = "54"
    private const val RECEBEDOR = "59"
    private const val CIDADE = "60"
    private const val CRC = "63"

    /** Null se não for um código Pix. */
    fun ler(entrada: String): CodigoPix? {
        val codigo = entrada.trim()
        if (!codigo.startsWith(INICIO)) return null
        val campos = campos(codigo) ?: return null
        val conta = contaPix(campos) ?: return null
        return CodigoPix(
            recebedor = campos[RECEBEDOR]?.trim()?.ifEmpty { null },
            cidade = campos[CIDADE]?.trim()?.ifEmpty { null },
            valor = campos[VALOR]?.toBigDecimalOrNull(),
            chave = conta["01"],
            integro = campos[CRC].equals(crc16(codigo.dropLast(4)), ignoreCase = true),
        )
    }

    private fun contaPix(campos: Map<String, String>): Map<String, String>? =
        CONTAS.firstNotNullOfOrNull { id ->
            campos[id.toString()]?.let(::campos)?.takeIf { it["00"].equals(DOMINIO_DO_PIX, ignoreCase = true) }
        }

    private fun campos(texto: String): Map<String, String>? {
        val campos = linkedMapOf<String, String>()
        var inicio = 0
        while (inicio < texto.length) {
            val inicioDoValor = inicio + 4
            if (inicioDoValor > texto.length) return null
            val tamanho = texto.substring(inicio + 2, inicioDoValor).toIntOrNull() ?: return null
            val fim = inicioDoValor + tamanho
            if (tamanho < 0 || fim > texto.length) return null
            campos[texto.substring(inicio, inicio + 2)] = texto.substring(inicioDoValor, fim)
            inicio = fim
        }
        return campos
    }

    /** CRC-16/CCITT-FALSE, o verificador exigido pelo Banco Central. */
    private fun crc16(texto: String): String {
        var crc = 0xFFFF
        for (byte in texto.toByteArray(Charsets.UTF_8)) {
            crc = crc xor ((byte.toInt() and 0xFF) shl 8)
            repeat(8) { crc = (if (crc and 0x8000 != 0) (crc shl 1) xor 0x1021 else crc shl 1) and 0xFFFF }
        }
        return "%04X".format(crc)
    }
}
