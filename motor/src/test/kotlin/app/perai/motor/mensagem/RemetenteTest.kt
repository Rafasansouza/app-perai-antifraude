package app.perai.motor.mensagem

import kotlin.test.Test
import kotlin.test.assertEquals

class RemetenteTest {
    @Test fun `reconhece numero fora da agenda`() {
        fun salvo(titulo: String, autor: String? = null, grupo: Boolean = false) =
            Remetente.de(titulo, autor, grupo).salvo
        assertEquals(false, salvo("+55 11 91234-5678"))
        assertEquals(false, salvo("\u200E+55\u00A011\u00A091234-5678 (2 mensagens)"))
        assertEquals(false, salvo("~Marcos"))
        assertEquals(true, salvo("Mãe"))
        assertEquals(true, salvo("Condomínio 2024", "Ana", grupo = true))
        assertEquals(false, salvo("Condomínio 2024", "~ Zé", grupo = true))
        assertEquals("Marcos", Remetente.de("~Marcos", null, false).nome)
    }
}
