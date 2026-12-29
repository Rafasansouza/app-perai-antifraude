package app.perai.motor.pagamento

import app.perai.motor.texto.soDigitos
import java.math.BigDecimal
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Confere os números de um boleto e extrai banco, valor e vencimento. */
object LeitorDeBoleto {
    private const val SEPARADORES = " .-\t\r\n\u00A0"
    private const val INICIO_CONTA_DE_CONSUMO = '8'

    /** Aceita a linha digitável (47 ou 48 números) ou o código de barras (44). Null se não parecer boleto. */
    fun ler(entrada: String, hoje: LocalDate): ResultadoBoleto? {
        if (entrada.any { !it.isDigit() && it !in SEPARADORES }) return null
        val numeros = soDigitos(entrada)
        val consumo = numeros.startsWith(INICIO_CONTA_DE_CONSUMO)
        return when {
            numeros.length == 47 -> linhaDeCobranca(numeros, hoje)
            numeros.length == 48 && consumo -> linhaDeConsumo(numeros)
            numeros.length == 44 && consumo -> barrasDeConsumo(numeros)
            numeros.length == 44 -> barrasDeCobranca(numeros, hoje)
            else -> null
        }
    }

    private fun linhaDeCobranca(linha: String, hoje: LocalDate): ResultadoBoleto {
        val campos = listOf(linha.substring(0, 10), linha.substring(10, 21), linha.substring(21, 32))
        if (campos.any { !terminaCom(it, DigitoVerificador::modulo10) }) return ResultadoBoleto.NumerosErrados

        val bancoEMoeda = linha.substring(0, 4)
        val digitoGeral = linha[32]
        val vencimentoEValor = linha.substring(33)
        val campoLivre = campos[0].substring(4, 9) + campos[1].dropLast(1) + campos[2].dropLast(1)
        return barrasDeCobranca(bancoEMoeda + digitoGeral + vencimentoEValor + campoLivre, hoje)
    }

    private fun barrasDeCobranca(barras: String, hoje: LocalDate): ResultadoBoleto {
        val digito = DigitoVerificador.modulo11Cobranca(barras.removeRange(4, 5))
        if (digito != barras[4].digitToInt()) return ResultadoBoleto.NumerosErrados
        return ResultadoBoleto.NumerosCorretos(
            banco = Banco(barras.substring(0, 3)),
            valor = centavos(barras.substring(9, 19)),
            vencimento = vencimento(barras.substring(5, 9).toInt(), hoje),
            contaDeConsumo = false,
        )
    }

    private fun linhaDeConsumo(linha: String): ResultadoBoleto {
        val calcularDigito = digitoDeConsumo(linha[2]) ?: return ResultadoBoleto.NumerosErrados
        val blocos = linha.chunked(12)
        if (blocos.any { !terminaCom(it, calcularDigito) }) return ResultadoBoleto.NumerosErrados
        return barrasDeConsumo(blocos.joinToString("") { it.dropLast(1) })
    }

    private fun barrasDeConsumo(barras: String): ResultadoBoleto {
        val tipo = barras[2]
        val calcularDigito = digitoDeConsumo(tipo) ?: return ResultadoBoleto.NumerosErrados
        if (calcularDigito(barras.removeRange(3, 4)) != barras[3].digitToInt()) return ResultadoBoleto.NumerosErrados
        // 6 e 8: valor em reais. 7 e 9: quantidade de referência, que não dá para mostrar como valor.
        val valor = if (tipo == '6' || tipo == '8') centavos(barras.substring(4, 15)) else null
        return ResultadoBoleto.NumerosCorretos(banco = null, valor = valor, vencimento = null, contaDeConsumo = true)
    }

    private fun digitoDeConsumo(tipo: Char): ((String) -> Int)? = when (tipo) {
        '6', '7' -> DigitoVerificador::modulo10
        '8', '9' -> DigitoVerificador::modulo11Consumo
        else -> null
    }

    private fun terminaCom(campo: String, calcularDigito: (String) -> Int) =
        calcularDigito(campo.dropLast(1)) == campo.last().digitToInt()

    private fun centavos(numero: String): BigDecimal? =
        BigDecimal(numero).movePointLeft(2).takeIf { it.signum() > 0 }

    private val BASE_DO_FATOR: LocalDate = LocalDate.of(1997, 10, 7)
    private const val MENOR_FATOR = 1000
    private const val CICLO_DO_FATOR_EM_DIAS = 9000L
    private const val MAXIMO_NO_PASSADO_EM_DIAS = 3000L

    /**
     * O fator tem 4 dígitos e voltou para 1000 em 22/02/2025, então o mesmo número serve para duas datas
     * separadas por 9000 dias. Vale a que cair entre 3000 dias atrás e 6000 dias à frente.
     */
    internal fun vencimento(fator: Int, hoje: LocalDate): LocalDate? {
        if (fator < MENOR_FATOR) return null
        var data = BASE_DO_FATOR.plusDays(fator.toLong())
        while (ChronoUnit.DAYS.between(data, hoje) > MAXIMO_NO_PASSADO_EM_DIAS) {
            data = data.plusDays(CICLO_DO_FATOR_EM_DIAS)
        }
        return data
    }
}
