package app.perai.motor.pagamento

import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LeitorDeBoletoTest {
    private val hoje = LocalDate.of(2026, 12, 28)

    // Exemplo do manual de cobrança do Santander (abril de 2025).
    private val santander = "03399.02827 03356.661243 57800.201014 8 20460000027371"

    @Test fun `le boleto bancario`() {
        val r = assertIs<ResultadoBoleto.NumerosCorretos>(LeitorDeBoleto.ler(santander, hoje))
        assertEquals("Santander", r.banco?.nome)
        assertEquals(BigDecimal("273.71"), r.valor)
    }

    @Test fun `qualquer digito trocado no boleto e percebido`() {
        val n = santander.filter { it.isDigit() }
        for (i in n.indices) {
            val trocado = n.replaceRange(i, i + 1, ((n[i].digitToInt() + 1) % 10).toString())
            assertEquals(ResultadoBoleto.NumerosErrados, LeitorDeBoleto.ler(trocado, hoje), "posição $i")
        }
    }

    @Test fun `fator de vencimento depois da virada de 2025`() {
        assertEquals(LocalDate.of(2025, 2, 21), LeitorDeBoleto.vencimento(9999, hoje))
        assertEquals(LocalDate.of(2025, 2, 22), LeitorDeBoleto.vencimento(1000, hoje))
        assertEquals(LocalDate.of(2025, 2, 24), LeitorDeBoleto.vencimento(1002, hoje))
        assertNull(LeitorDeBoleto.vencimento(0, hoje))
    }

    @Test fun `conta de consumo com modulo 10 e modulo 11`() {
        for (tipo in listOf('6', '8')) {
            val linha = montarConsumo(tipo, "00000012345")
            val r = assertIs<ResultadoBoleto.NumerosCorretos>(LeitorDeBoleto.ler(linha, hoje))
            assertTrue(r.contaDeConsumo)
            assertEquals(BigDecimal("123.45"), r.valor)
            val trocado = linha.replaceRange(20, 21, ((linha[20].digitToInt() + 1) % 10).toString())
            assertEquals(ResultadoBoleto.NumerosErrados, LeitorDeBoleto.ler(trocado, hoje))
        }
    }

    /** Monta uma conta fictícia calculando os dígitos por um caminho separado do código do app. */
    private fun montarConsumo(tipo: Char, valor: String): String {
        fun dv(s: String): Int {
            var soma = 0
            var peso = 2
            for (i in s.length - 1 downTo 0) {
                val p = (s[i] - '0') * peso
                if (tipo == '6') {
                    soma += if (p > 9) p - 9 else p
                    peso = 3 - peso
                } else {
                    soma += p
                    peso = if (peso == 9) 2 else peso + 1
                }
            }
            return if (tipo == '6') (10 - soma % 10) % 10 else (11 - soma % 11).let { if (it >= 10) 0 else it }
        }
        val resto = valor + "0048" + "1234567890123456789012345"
        val geral = dv("83$tipo$resto")
        return "83$tipo$geral$resto".chunked(11).joinToString("") { it + dv(it) }
    }
}
