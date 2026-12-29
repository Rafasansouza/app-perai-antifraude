package app.perai.notificacao

import android.app.Notification
import android.os.Bundle
import android.service.notification.StatusBarNotification

/** Uma mensagem como veio na notificação, antes de descobrir quem é o remetente. */
internal data class MensagemRecebida(
    val titulo: String,
    /** Quem escreveu, quando a notificação informa. Em grupo, é diferente do título. */
    val autor: String?,
    val texto: String,
    val emGrupo: Boolean,
    val horaMs: Long,
)

/** Extrai as mensagens de uma notificação de conversa. */
internal object LeitorDeNotificacao {
    private const val EXTRA_MENSAGENS = "android.messages" // Notification.EXTRA_MESSAGES
    private const val EXTRA_GRUPO = "android.isGroupConversation" // Notification.EXTRA_IS_GROUP_CONVERSATION

    // Chaves que o Android usa dentro de cada item de EXTRA_MENSAGENS.
    private const val TEXTO = "text"
    private const val AUTOR = "sender"
    private const val HORA = "time"

    fun ler(sbn: StatusBarNotification): List<MensagemRecebida> {
        val notificacao = sbn.notification ?: return emptyList()
        // O resumo ("5 mensagens de 2 conversas") repete o que as outras notificações já trazem.
        if (notificacao.flags and Notification.FLAG_GROUP_SUMMARY != 0) return emptyList()

        val extras = notificacao.extras ?: return emptyList()
        val titulo = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return emptyList()
        val emGrupo = extras.getBoolean(EXTRA_GRUPO, false)
        return historico(extras, titulo, emGrupo, sbn.postTime)
            .ifEmpty { listOfNotNull(textoSimples(extras, titulo, emGrupo, sbn.postTime)) }
    }

    private fun historico(extras: Bundle, titulo: String, emGrupo: Boolean, postadaEm: Long): List<MensagemRecebida> {
        @Suppress("DEPRECATION") // a versão com tipo só existe a partir do Android 13
        val itens = extras.getParcelableArray(EXTRA_MENSAGENS).orEmpty().filterIsInstance<Bundle>()
        return itens.mapNotNull { item ->
            val texto = item.getCharSequence(TEXTO)?.toString() ?: return@mapNotNull null
            val autor = item.getCharSequence(AUTOR)?.toString()
            MensagemRecebida(titulo, autor, texto, emGrupo, item.getLong(HORA, postadaEm))
        }
    }

    private fun textoSimples(extras: Bundle, titulo: String, emGrupo: Boolean, postadaEm: Long): MensagemRecebida? {
        val texto = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)
            ?: return null
        return MensagemRecebida(titulo, autor = null, texto.toString(), emGrupo, postadaEm)
    }
}
