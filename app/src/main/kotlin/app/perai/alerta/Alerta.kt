package app.perai.alerta

import android.content.Context
import app.perai.R
import app.perai.motor.explicacao.conselho
import app.perai.motor.explicacao.motivos
import app.perai.motor.mensagem.Avaliacao
import app.perai.motor.mensagem.Risco

/** O que a pessoa vê no aviso e na tela cheia. */
internal data class Alerta(
    val titulo: String,
    val remetente: String,
    val conselho: String,
    val motivos: List<String>,
) {
    companion object {
        fun de(contexto: Context, remetente: String, avaliacao: Avaliacao) = Alerta(
            titulo = contexto.getString(
                if (avaliacao.risco == Risco.ALTO) R.string.alerta_alto else R.string.alerta_atencao,
            ),
            remetente = remetente,
            conselho = avaliacao.conselho,
            motivos = avaliacao.motivos,
        )
    }
}
