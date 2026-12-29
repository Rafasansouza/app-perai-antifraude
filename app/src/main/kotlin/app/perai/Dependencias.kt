package app.perai

import android.content.Context
import app.perai.alerta.NotificadorDeAlertas
import app.perai.motor.casosdeuso.AvaliarMensagem
import app.perai.motor.casosdeuso.ConferirConteudo
import app.perai.motor.casosdeuso.VigiarConversas
import app.perai.motor.mensagem.DetectorDeSinais
import app.perai.motor.mensagem.regras.DetectorPorRegras

/** Único lugar que escolhe as implementações e liga umas às outras. */
internal class Dependencias(contexto: Context) {
    private val detector: DetectorDeSinais = DetectorPorRegras()

    val avaliarMensagem = AvaliarMensagem(detector)
    val conferirConteudo = ConferirConteudo(avaliarMensagem)
    val notificador = NotificadorDeAlertas(contexto)

    /** Cada chamada começa sem memória de conversas anteriores. */
    fun novaVigilancia() = VigiarConversas(detector)
}
