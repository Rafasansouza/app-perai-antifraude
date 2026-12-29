package app.perai.motor.mensagem

import app.perai.motor.texto.semInvisiveis
import app.perai.motor.texto.soDigitos

/** Descobre quem mandou a mensagem a partir do que a notificação do WhatsApp mostra. */
data class Remetente(val nome: String, val conversa: String, val salvo: Boolean) {
    companion object {
        private val TELEFONE = Regex("^\\+?[\\d\\s().-]{8,24}$")
        private val CONTADOR = Regex("\\s*\\(\\d+ (?:mensagens|mensagem|messages|message)\\)")

        fun de(titulo: String, autor: String?, grupo: Boolean): Remetente {
            val conversa = titulo.replace(CONTADOR, "").limpo()
            val nome = autor?.limpo()?.takeIf { it.isNotEmpty() } ?: conversa
            return Remetente(
                nome = nome.removePrefix("~").trim(),
                conversa = if (grupo) "$conversa|$nome" else conversa,
                salvo = !desconhecido(if (grupo) nome else conversa),
            )
        }

        /** Contato fora da agenda aparece como número de telefone ou como "~Nome". */
        private fun desconhecido(nome: String) =
            nome.startsWith("~") || (TELEFONE.matches(nome) && soDigitos(nome).length >= 8)

        private fun String.limpo() = semInvisiveis(this).replace('\u00A0', ' ').trim()
    }
}
