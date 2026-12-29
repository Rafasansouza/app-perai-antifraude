package app.perai.motor.pagamento

/** Banco identificado pelo código de três dígitos. */
data class Banco(val codigo: String) {
    /** null quando o código não está na lista dos bancos mais comuns. */
    val nome: String? get() = NOMES[codigo]

    private companion object {
        val NOMES = mapOf(
            "001" to "Banco do Brasil",
            "033" to "Santander",
            "041" to "Banrisul",
            "070" to "BRB",
            "077" to "Banco Inter",
            "104" to "Caixa Econômica Federal",
            "208" to "BTG Pactual",
            "237" to "Bradesco",
            "260" to "Nubank",
            "290" to "PagBank",
            "323" to "Mercado Pago",
            "336" to "C6 Bank",
            "341" to "Itaú",
            "422" to "Safra",
            "748" to "Sicredi",
            "756" to "Sicoob",
        )
    }
}
