package app.perai.motor.mensagem

/**
 * Encontra indícios de golpe em um texto. Hoje só existe a versão por regras;
 * um classificador novo (veja docs/PLANO-BERT.md) entra implementando esta interface.
 */
fun interface DetectorDeSinais {
    fun detectar(texto: String): Set<Sinal>
}
