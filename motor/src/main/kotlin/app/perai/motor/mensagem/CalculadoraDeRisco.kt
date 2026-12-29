package app.perai.motor.mensagem

/** Soma os pesos dos sinais e decide o nível de risco. */
internal object CalculadoraDeRisco {
    private const val PONTOS_ATENCAO = 5
    private const val PONTOS_ALTO = 7
    private const val PONTOS_CONTA_ROUBADA = 1

    fun calcular(sinaisDoTexto: Set<Sinal>, contatoSalvo: Boolean): Avaliacao {
        // Número desconhecido sozinho não é golpe: só pesa quando o texto também chama atenção.
        if (sinaisDoTexto.isEmpty()) return Avaliacao(Risco.NENHUM, emptySet(), 0)

        val sinais = if (contatoSalvo) sinaisDoTexto else sinaisDoTexto + Sinal.DESCONHECIDO
        val extra = if (contatoSalvo && pareceContaRoubada(sinais)) PONTOS_CONTA_ROUBADA else 0
        val pontos = sinais.sumOf { it.peso } + extra
        return Avaliacao(nivel(pontos), sinais, pontos)
    }

    /** Contato salvo pedindo dinheiro na conta de outra pessoa: o WhatsApp dele pode ter sido roubado. */
    private fun pareceContaRoubada(sinais: Set<Sinal>) =
        Sinal.PEDE_DINHEIRO in sinais && Sinal.CONTA_DE_TERCEIRO in sinais

    private fun nivel(pontos: Int) = when {
        pontos >= PONTOS_ALTO -> Risco.ALTO
        pontos >= PONTOS_ATENCAO -> Risco.ATENCAO
        else -> Risco.NENHUM
    }
}
