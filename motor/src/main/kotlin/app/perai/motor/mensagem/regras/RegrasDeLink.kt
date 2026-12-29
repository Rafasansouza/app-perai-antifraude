package app.perai.motor.mensagem.regras

import app.perai.motor.mensagem.Sinal

/** Encontra links encurtados, que imitam empresas conhecidas ou que baixam aplicativos. */
internal object RegrasDeLink {
    private val URL = Regex("(?:https?://)?((?:[a-z0-9_-]+\\.)+[a-z]{2,24}|(?:\\d{1,3}\\.){3}\\d{1,3})(?::\\d+)?(/\\S*)?")

    private val ENCURTADORES = setOf(
        "bit.ly", "tinyurl.com", "is.gd", "cutt.ly", "t.ly", "rb.gy", "goo.su", "shorturl.at", "encurtador.com.br",
    )

    /** Pedaço do nome que chama atenção → finais de endereço oficiais. */
    private val MARCAS = mapOf(
        "nubank" to listOf("nubank.com.br"),
        "itau" to listOf("itau.com.br", "itau"),
        "bradesco" to listOf("bradesco.com.br", "bradesco"),
        "bancodobrasil" to listOf("bb.com.br"),
        "caixatem" to listOf("caixa.gov.br"),
        "caixaeconomica" to listOf("caixa.gov.br"),
        "santander" to listOf("santander.com.br", "santander.com"),
        "correios" to listOf("correios.com.br"),
        "serasa" to listOf("serasa.com.br", "serasaexperian.com.br"),
        "mercadolivre" to listOf("mercadolivre.com.br", "mercadolivre.com"),
        "mercadopago" to listOf("mercadopago.com.br", "mercadopago.com"),
    )

    private val GOVERNO = Regex("(^|[.-])gov[.-]?br([.-]|$)")

    /** "https://nubank@site.ru" abre site.ru: o que vem antes do @ é só isca. */
    private val ISCA_COM_ARROBA = Regex("https?://[^\\s/]+@[^\\s/]+")

    fun sinais(normalizado: String): Set<Sinal> = buildSet {
        if (ISCA_COM_ARROBA.containsMatchIn(normalizado)) add(Sinal.LINK_FALSO)
        for (achado in URL.findAll(normalizado)) {
            val host = achado.groupValues[1]
            if (ENCURTADORES.any { host.termina(it) }) add(Sinal.LINK_CURTO)
            if (imita(host, achado.value.startsWith("http"))) add(Sinal.LINK_FALSO)
            if (achado.groupValues[2].substringBefore('?').endsWith(".apk")) add(Sinal.ACESSO_REMOTO)
        }
    }

    private fun imita(host: String, comHttp: Boolean): Boolean {
        if (host.split('.').any { it.startsWith("xn--") }) return true
        if (host.all { it.isDigit() || it == '.' }) return comHttp && host.split('.').all { it.toInt() <= 255 }
        if (GOVERNO.containsMatchIn(host) && !host.termina("gov.br")) return true
        val junto = host.replace("-", "")
        return MARCAS.any { (marca, oficiais) -> marca in junto && oficiais.none { host.termina(it) } }
    }

    private fun String.termina(dominio: String) = this == dominio || endsWith(".$dominio")
}
