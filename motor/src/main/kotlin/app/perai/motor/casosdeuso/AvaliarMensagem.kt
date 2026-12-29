package app.perai.motor.casosdeuso

import app.perai.motor.mensagem.Avaliacao
import app.perai.motor.mensagem.CalculadoraDeRisco
import app.perai.motor.mensagem.DetectorDeSinais
import app.perai.motor.mensagem.Mensagem

/** Avalia uma mensagem isolada, sem levar em conta o resto da conversa. */
class AvaliarMensagem(private val detector: DetectorDeSinais) {
    fun avaliar(mensagem: Mensagem): Avaliacao =
        CalculadoraDeRisco.calcular(detector.detectar(mensagem.texto), mensagem.contatoSalvo)
}
