package app.perai.motor.casosdeuso

import app.perai.motor.explicacao.conselho
import app.perai.motor.mensagem.Mensagem
import app.perai.motor.mensagem.Risco
import app.perai.motor.mensagem.regras.DetectorPorRegras
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class VigiarConversasTest {
    private val conversas = VigiarConversas(DetectorPorRegras())

    private fun chega(texto: String, hora: Long, conversa: String = "+55 11 91234-5678") =
        conversas.receber(conversa, Mensagem(texto, false), hora)

    @Test fun `golpe em pedacos soma os sinais`() {
        assertNull(chega("Oi mãe", 1))
        assertEquals(Risco.ATENCAO, chega("troquei de número", 2)?.risco)
        assertNull(chega("tudo bem com a senhora?", 3))
        assertEquals(Risco.ALTO, chega("preciso de um pix", 4)?.risco)
    }

    @Test fun `nao repete aviso para a mesma mensagem`() {
        assertNotNull(chega("Oi mãe, troquei de número, me faz um pix", 10))
        assertNull(chega("Oi mãe, troquei de número, me faz um pix", 10))
        assertNull(chega("mensagem antiga pedindo pix", 5))
    }

    @Test fun `avisa de novo se insistir no dinheiro`() {
        assertNotNull(chega("Oi mãe, troquei de número, me faz um pix", 10))
        assertNull(chega("é urgente", 11))
        assertNotNull(chega("a chave pix é essa", 12))
    }

    @Test fun `pedido de codigo avisa mesmo depois de outro alerta`() {
        assertNotNull(chega("Oi mãe, troquei de número, me faz um pix", 10))
        val aviso = assertNotNull(chega("me passa o código que chegou por SMS", 11))
        assertEquals("Não passe o código para ninguém, nem para conhecidos.", aviso.conselho)
    }

    @Test fun `mensagens soltas da familia nao se somam`() {
        listOf("me faz um pix de 50 reais", "é urgente", "meu app travou", "não me liga agora").forEachIndexed { i, t ->
            assertNull(conversas.receber("Amor", Mensagem(t, contatoSalvo = true), i.toLong()), t)
        }
    }

    @Test fun `conversas diferentes nao se misturam e o tempo zera`() {
        assertNotNull(chega("Oi mãe, troquei de número", 1, "A"))
        assertNull(chega("me faz um pix", 2, "B"))
        assertNull(chega("me faz um pix", 1 + 49L * 3600 * 1000, "A"))
    }
}
