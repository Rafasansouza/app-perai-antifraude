package app.perai.alerta

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import app.perai.R
import app.perai.motor.mensagem.Avaliacao
import app.perai.motor.mensagem.Risco

/** Mostra o aviso de golpe como notificação. Há no máximo um aviso por conversa. */
internal class NotificadorDeAlertas(private val contexto: Context) {
    private val gerente = contexto.getSystemService(NotificationManager::class.java)

    fun mostrar(remetente: String, idDaConversa: String, avaliacao: Avaliacao) {
        criarCanal()
        val id = idDaConversa.hashCode()
        val alerta = Alerta.de(contexto, remetente, avaliacao)
        val abrir = abrirAlerta(id, alerta)
        gerente.notify(id, montar(alerta, avaliacao.risco, abrir))
        mostrarResumo(abrir)
    }

    /** Tira da lista o aviso que a pessoa abriu e aponta o resumo para o próximo. */
    fun marcarComoVisto(id: Int) {
        gerente.cancel(id)
        val proximo = gerente.activeNotifications
            .filter { it.notification.group == GRUPO && it.tag != RESUMO && it.id != id }
            .maxByOrNull { it.postTime }
        if (proximo == null) {
            gerente.cancel(RESUMO, ID_DO_RESUMO)
        } else {
            mostrarResumo(proximo.notification.contentIntent)
        }
    }

    private fun criarCanal() {
        val canal = NotificationChannel(
            CANAL,
            contexto.getString(R.string.canal_nome),
            NotificationManager.IMPORTANCE_HIGH,
        )
        canal.description = contexto.getString(R.string.canal_descricao)
        canal.enableVibration(true)
        gerente.createNotificationChannel(canal)
    }

    private fun montar(alerta: Alerta, risco: Risco, abrir: PendingIntent): Notification {
        val texto = contexto.getString(R.string.alerta_texto, alerta.remetente, alerta.conselho)
        val cor = if (risco == Risco.ALTO) R.color.perigo else R.color.atencao
        return Notification.Builder(contexto, CANAL)
            .setSmallIcon(R.drawable.ic_aviso)
            .setColor(contexto.getColor(cor))
            .setContentTitle(alerta.titulo)
            .setContentText(alerta.conselho)
            .setStyle(Notification.BigTextStyle().bigText(texto))
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .setGroup(GRUPO)
            .build()
    }

    /**
     * Sem um resumo próprio, o Android cria um para juntar os avisos. Tocar nesse resumo abre a tela
     * inicial e apaga todos os avisos sem mostrar nenhum. Este abre o aviso mais recente e mantém os outros.
     */
    private fun mostrarResumo(abrirMaisRecente: PendingIntent) {
        val resumo = Notification.Builder(contexto, CANAL)
            .setSmallIcon(R.drawable.ic_aviso)
            .setColor(contexto.getColor(R.color.perigo))
            .setContentIntent(abrirMaisRecente)
            .setGroup(GRUPO)
            .setGroupSummary(true)
            .setGroupAlertBehavior(Notification.GROUP_ALERT_CHILDREN)
            .build()
        gerente.notify(RESUMO, ID_DO_RESUMO, resumo)
    }

    private fun abrirAlerta(id: Int, alerta: Alerta): PendingIntent = PendingIntent.getActivity(
        contexto,
        id,
        AlertaActivity.intent(contexto, id, alerta),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private companion object {
        const val CANAL = "alertas"
        const val GRUPO = "alertas"
        const val RESUMO = "resumo"
        const val ID_DO_RESUMO = 0
    }
}
