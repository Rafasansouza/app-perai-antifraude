package app.perai.motor.pagamento

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PixTest {
    // Código fictício. O CRC (CEDC) foi calculado fora do app, com binascii.crc_hqx do Python.
    private val brCode = "00020126580014br.gov.bcb.pix0136123e4567-e12b-12d3-a456-4266554400005204000053039865802BR" +
        "5913Fulano de Tal6008BRASILIA62070503***6304CEDC"

    @Test fun `le pix copia e cola e percebe alteracao`() {
        val c = assertNotNull(LeitorDePix.ler(brCode))
        assertTrue(c.integro)
        assertEquals("Fulano de Tal", c.recebedor)
        assertNull(c.valor)
        assertFalse(assertNotNull(LeitorDePix.ler(brCode.replace("Fulano", "Fulana"))).integro)
        assertNull(LeitorDePix.ler("0002019"))
    }

    @Test fun `tipos de chave pix`() {
        assertEquals(TipoChave.CPF, ChavePix.tipo("529.982.247-25"))
        assertEquals(TipoChave.CNPJ, ChavePix.tipo("11.222.333/0001-81"))
        assertEquals(TipoChave.CNPJ, ChavePix.tipo("12.ABC.345/01DE-35"))
        assertEquals(TipoChave.TELEFONE, ChavePix.tipo("+55 11 91234-5678"))
        assertEquals(TipoChave.EMAIL, ChavePix.tipo("a@b.com.br"))
        assertEquals(TipoChave.ALEATORIA, ChavePix.tipo("123e4567-e12b-12d3-a456-426655440000"))
        assertNull(ChavePix.tipo("529.982.247-26"))
        assertNull(ChavePix.tipo("oi"))
    }
}
