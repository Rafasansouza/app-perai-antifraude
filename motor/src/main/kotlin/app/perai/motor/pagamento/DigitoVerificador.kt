package app.perai.motor.pagamento

/** Contas de dígito verificador usadas em boletos, CPF e CNPJ. */
internal object DigitoVerificador {
    fun modulo10(numero: String): Int {
        val soma = numero.reversed().withIndex().sumOf { (i, c) ->
            val produto = c.digitToInt() * if (i % 2 == 0) 2 else 1
            produto / 10 + produto % 10
        }
        return (10 - soma % 10) % 10
    }

    fun modulo11Cobranca(numero: String): Int {
        val digito = 11 - somaModulo11(numero) % 11
        return if (digito > 9) 1 else digito
    }

    fun modulo11Consumo(numero: String): Int {
        val resto = somaModulo11(numero) % 11
        return if (resto <= 1) 0 else 11 - resto
    }

    fun cpfValido(cpf: String): Boolean {
        if (cpf.length != 11 || cpf.all { it == cpf[0] }) return false
        fun digito(n: Int) = ((0 until n).sumOf { cpf[it].digitToInt() * (n + 1 - it) } * 10 % 11) % 10
        return digito(9) == cpf[9].digitToInt() && digito(10) == cpf[10].digitToInt()
    }

    /** Aceita também o CNPJ com letras: cada caractere vale o código ASCII menos 48. */
    fun cnpjValido(cnpj: String): Boolean {
        if (cnpj.length != 14 || cnpj.all { it == cnpj[0] }) return false
        fun digito(n: Int): Int {
            val resto = (0 until n).sumOf { (cnpj[it].code - 48) * (2 + (n - 1 - it) % 8) } % 11
            return if (resto < 2) 0 else 11 - resto
        }
        return digito(12) == cnpj[12].digitToInt() && digito(13) == cnpj[13].digitToInt()
    }

    private fun somaModulo11(numero: String): Int =
        numero.reversed().withIndex().sumOf { (i, c) -> c.digitToInt() * (2 + i % 8) }
}
