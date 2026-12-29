package app.perai.motor.pagamento

import app.perai.motor.texto.soDigitos

enum class TipoChave { CPF, CNPJ, TELEFONE, EMAIL, ALEATORIA }

object ChavePix {
    private val EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")
    private val UUID = Regex("^[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}$")
    private val CNPJ = Regex("^[0-9A-Z]{12}\\d{2}$")

    private val DDDS = (
        (11..19) + listOf(21, 22, 24, 27, 28) + (31..35) + listOf(37, 38) + (41..49) + listOf(51, 53, 54, 55) +
            (61..69) + listOf(71, 73, 74, 75, 77, 79) + (81..89) + (91..99)
        ).toSet()

    /** Diz que tipo de chave é, ou null se não for uma chave Pix válida. */
    fun tipo(entrada: String): TipoChave? {
        val chave = entrada.trim()
        val digitos = soDigitos(chave)
        val soNumeros = chave.all { it.isDigit() || it in " .-/()+" }
        val semPontuacao = chave.uppercase().filter { it !in " .-/" }
        return when {
            EMAIL.matches(chave) -> TipoChave.EMAIL
            UUID.matches(chave.lowercase()) -> TipoChave.ALEATORIA
            soNumeros && !chave.startsWith("+") && DigitoVerificador.cpfValido(digitos) -> TipoChave.CPF
            CNPJ.matches(semPontuacao) && DigitoVerificador.cnpjValido(semPontuacao) -> TipoChave.CNPJ
            soNumeros && ehCelular(semCodigoDoPais(digitos)) -> TipoChave.TELEFONE
            else -> null
        }
    }

    private fun semCodigoDoPais(digitos: String) =
        if (digitos.length == 13 && digitos.startsWith("55")) digitos.drop(2) else digitos

    private fun ehCelular(digitos: String) =
        digitos.length == 11 && digitos.take(2).toInt() in DDDS && digitos[2] == '9'
}
