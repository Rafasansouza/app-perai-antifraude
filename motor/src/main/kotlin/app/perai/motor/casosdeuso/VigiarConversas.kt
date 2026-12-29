package app.perai.motor.casosdeuso

import app.perai.motor.mensagem.Avaliacao
import app.perai.motor.mensagem.CalculadoraDeRisco
import app.perai.motor.mensagem.DetectorDeSinais
import app.perai.motor.mensagem.Mensagem
import app.perai.motor.mensagem.Risco
import app.perai.motor.mensagem.Sinal

/**
 * Golpista costuma quebrar a conversa: "oi mãe" / "troquei de número" / "me faz um pix".
 * Esta classe soma os sinais por conversa. Guarda só os sinais, nunca o texto, e só em memória.
 */
class VigiarConversas(
    private val detector: DetectorDeSinais,
    private val janelaMs: Long = JANELA_PADRAO_MS,
    private val maximoDeConversas: Int = MAXIMO_PADRAO,
) {
    private class Conversa {
        val sinais = mutableSetOf<Sinal>()
        var avisado = Risco.NENHUM
        var ultimaMs = 0L
            private set
        private var ultimoHash = 0

        /** O WhatsApp repete as mensagens antigas a cada notificação nova. */
        fun jaViu(horaMs: Long, hash: Int) = horaMs < ultimaMs || (horaMs == ultimaMs && hash == ultimoHash)

        fun registrar(horaMs: Long, hash: Int) {
            ultimaMs = horaMs
            ultimoHash = hash
        }
    }

    /** Em ordem de acesso: ao passar do limite, sai a conversa parada há mais tempo. */
    private val conversas = object : LinkedHashMap<String, Conversa>(16, 0.75f, true) {
        override fun removeEldestEntry(maisAntiga: Map.Entry<String, Conversa>) = size > maximoDeConversas
    }

    /** Devolve a avaliação quando é hora de avisar; null quando não há nada novo a dizer. */
    @Synchronized
    fun receber(idDaConversa: String, mensagem: Mensagem, horaMs: Long): Avaliacao? {
        val hash = mensagem.texto.hashCode()
        val conhecida = conversas[idDaConversa]
        if (conhecida != null && conhecida.jaViu(horaMs, hash)) return null

        val conversa = conhecida?.takeIf { horaMs - it.ultimaMs <= janelaMs }
            ?: Conversa().also { conversas[idDaConversa] = it }
        conversa.registrar(horaMs, hash)

        val novos = detector.detectar(mensagem.texto)
        if (novos.isEmpty()) return null
        // Família fala de Pix, pressa e conta em mensagens soltas: para contato salvo, cada mensagem vale sozinha.
        if (mensagem.contatoSalvo) conversa.sinais.clear()
        conversa.sinais += novos

        val avaliacao = CalculadoraDeRisco.calcular(conversa.sinais.toSet(), mensagem.contatoSalvo)
        if (!deveAvisar(avaliacao, novos, conversa.avisado)) return null
        conversa.avisado = avaliacao.risco
        return avaliacao
    }

    private fun deveAvisar(avaliacao: Avaliacao, novos: Set<Sinal>, jaAvisado: Risco): Boolean {
        val riscoSubiu = avaliacao.risco > jaAvisado
        val pedidoPerigoso = avaliacao.risco != Risco.NENHUM && novos.any { it in PEDIDOS }
        return riscoSubiu || pedidoPerigoso
    }

    private companion object {
        const val JANELA_PADRAO_MS = 48L * 60 * 60 * 1000
        const val MAXIMO_PADRAO = 200

        /** Pedidos que causam o prejuízo: avisam sempre, mesmo que a conversa já tenha sido marcada. */
        val PEDIDOS = setOf(Sinal.PEDE_DINHEIRO, Sinal.PEDE_CODIGO, Sinal.PEDE_SENHA, Sinal.ACESSO_REMOTO)
    }
}
