package app.perai.motor.casosdeuso

import app.perai.motor.mensagem.Avaliacao
import app.perai.motor.mensagem.Mensagem
import app.perai.motor.pagamento.ChavePix
import app.perai.motor.pagamento.CodigoPix
import app.perai.motor.pagamento.LeitorDeBoleto
import app.perai.motor.pagamento.LeitorDePix
import app.perai.motor.pagamento.ResultadoBoleto
import app.perai.motor.pagamento.TipoChave
import java.time.LocalDate

/** O que foi reconhecido no conteúdo que a pessoa colou. */
sealed interface Conferencia {
    data object Vazia : Conferencia
    data class DeBoleto(val resultado: ResultadoBoleto) : Conferencia
    data class DePix(val codigo: CodigoPix) : Conferencia
    data class DeChave(val tipo: TipoChave) : Conferencia
    data class DeMensagem(val avaliacao: Avaliacao) : Conferencia
}

/** Descobre se o conteúdo é boleto, Pix ou mensagem e confere do jeito certo. */
class ConferirConteudo(private val avaliarMensagem: AvaliarMensagem) {
    fun conferir(entrada: String, hoje: LocalDate = LocalDate.now()): Conferencia {
        val texto = entrada.trim()
        if (texto.isEmpty()) return Conferencia.Vazia
        LeitorDeBoleto.ler(texto, hoje)?.let { return Conferencia.DeBoleto(it) }
        LeitorDePix.ler(texto)?.let { return Conferencia.DePix(it) }
        ChavePix.tipo(texto)?.let { return Conferencia.DeChave(it) }
        // Quem veio até aqui conferir já desconfiou: trata como número desconhecido.
        return Conferencia.DeMensagem(avaliarMensagem.avaliar(Mensagem(texto, contatoSalvo = false)))
    }
}
