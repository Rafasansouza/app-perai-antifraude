package app.perai.notificacao

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import app.perai.dependencias
import app.perai.motor.casosdeuso.VigiarConversas
import app.perai.motor.mensagem.Mensagem
import app.perai.motor.mensagem.Remetente

/**
 * Lê as notificações do WhatsApp e entrega o texto ao motor.
 * Nada é gravado: nem em arquivo, nem em log.
 */
class EscutaNotificacoes : NotificationListenerService() {
    private lateinit var vigiarConversas: VigiarConversas

    override fun onCreate() {
        super.onCreate()
        vigiarConversas = dependencias.novaVigilancia()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in APPS) return
        LeitorDeNotificacao.ler(sbn).forEach { analisar(sbn.packageName, it) }
    }

    private fun analisar(app: String, recebida: MensagemRecebida) {
        val remetente = Remetente.de(recebida.titulo, recebida.autor, recebida.emGrupo)
        val avaliacao = vigiarConversas.receber(
            idDaConversa = "$app|${remetente.conversa}",
            mensagem = Mensagem(recebida.texto, remetente.salvo),
            horaMs = recebida.horaMs,
        ) ?: return
        dependencias.notificador.mostrar(remetente.nome, remetente.conversa, avaliacao)
    }

    private companion object {
        val APPS = setOf("com.whatsapp", "com.whatsapp.w4b")
    }
}
