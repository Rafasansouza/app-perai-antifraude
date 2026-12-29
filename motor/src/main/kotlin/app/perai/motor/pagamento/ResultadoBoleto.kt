package app.perai.motor.pagamento

import java.math.BigDecimal
import java.time.LocalDate

sealed interface ResultadoBoleto {
    /** Os dígitos verificadores batem. Isso NÃO prova que o boleto é verdadeiro. */
    data class NumerosCorretos(
        val banco: Banco?,
        val valor: BigDecimal?,
        val vencimento: LocalDate?,
        val contaDeConsumo: Boolean,
    ) : ResultadoBoleto

    data object NumerosErrados : ResultadoBoleto
}
