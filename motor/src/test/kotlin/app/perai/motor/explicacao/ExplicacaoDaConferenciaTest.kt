package app.perai.motor.explicacao

import app.perai.motor.casosdeuso.AvaliarMensagem
import app.perai.motor.casosdeuso.ConferirConteudo
import app.perai.motor.mensagem.Risco
import app.perai.motor.mensagem.regras.DetectorPorRegras
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExplicacaoDaConferenciaTest {
    private val hoje = LocalDate.of(2026, 12, 28)
    private val conferirConteudo = ConferirConteudo(AvaliarMensagem(DetectorPorRegras()))

    // Exemplo do manual de cobrança do Santander (abril de 2025).
    private val santander = "03399.02827 03356.661243 57800.201014 8 20460000027371"

    // Código fictício. O CRC (CEDC) foi calculado fora do app, com binascii.crc_hqx do Python.
    private val brCode = "00020126580014br.gov.bcb.pix0136123e4567-e12b-12d3-a456-4266554400005204000053039865802BR" +
        "5913Fulano de Tal6008BRASILIA62070503***6304CEDC"

    private fun conferir(texto: String) = conferirConteudo.conferir(texto, hoje).explicar(hoje)

    @Test fun `tela de conferir nunca diz que boleto e seguro`() {
        val c = conferir(santander)
        assertEquals(Risco.ATENCAO, c.risco)
        assertTrue(c.linhas.any { "R$ 273,71" in it }, c.linhas.toString())
        assertTrue(c.linhas.any { "também pode ter números corretos" in it })
        assertEquals(Risco.ALTO, conferir(brCode.replace("Fulano", "Fulana")).risco)
        assertEquals(Risco.ALTO, conferir("Oi mãe, troquei de número, me faz um pix").risco)
        assertEquals(Risco.NENHUM, conferir("   ").risco)
    }
}
