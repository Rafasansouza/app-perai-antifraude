package app.perai.motor.mensagem

/** Uma mensagem recebida, já separada da notificação. */
data class Mensagem(
    val texto: String,
    /** false quando o remetente não está na agenda (o WhatsApp mostra o número ou "~Nome"). */
    val contatoSalvo: Boolean,
)
