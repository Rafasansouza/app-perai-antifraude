package app.perai.motor.explicacao

import app.perai.motor.casosdeuso.Conferencia
import app.perai.motor.mensagem.Avaliacao
import app.perai.motor.mensagem.Risco
import app.perai.motor.mensagem.Sinal
import app.perai.motor.pagamento.Banco
import app.perai.motor.pagamento.CodigoPix
import app.perai.motor.pagamento.ResultadoBoleto
import app.perai.motor.pagamento.TipoChave
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** O resultado de uma conferência, pronto para a tela. */
data class Explicacao(val risco: Risco, val titulo: String, val linhas: List<String>)

private val DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val BRASIL = Locale.forLanguageTag("pt-BR")

fun Conferencia.explicar(hoje: LocalDate = LocalDate.now()): Explicacao = when (this) {
    Conferencia.Vazia -> Explicacao(Risco.NENHUM, "Cole algo para conferir", emptyList())
    is Conferencia.DeBoleto -> explicarBoleto(resultado, hoje)
    is Conferencia.DePix -> explicarPix(codigo)
    is Conferencia.DeChave -> explicarChave(tipo)
    is Conferencia.DeMensagem -> explicarMensagem(avaliacao)
}

private fun explicarBoleto(resultado: ResultadoBoleto, hoje: LocalDate) = when (resultado) {
    ResultadoBoleto.NumerosErrados -> Explicacao(
        Risco.ALTO,
        "Não pague: os números não batem",
        listOf(
            "O número pode ter sido copiado errado ou alterado.",
            "Peça o boleto de novo pelo site ou aplicativo oficial da empresa.",
        ),
    )
    is ResultadoBoleto.NumerosCorretos -> Explicacao(
        Risco.ATENCAO,
        "Compare antes de pagar",
        buildList {
            resultado.banco?.let { add("Banco: ${nomeDo(it)}") }
            if (resultado.contaDeConsumo) add("Tipo: conta de consumo ou imposto")
            add("Valor: ${resultado.valor?.let(::reais) ?: "não informado no número"}")
            resultado.vencimento?.let { add("Vencimento: ${it.format(DATA)}" + if (it < hoje) " (vencido)" else "") }
            add("Se algo aqui for diferente do papel, não pague.")
            add(
                "Boleto falso também pode ter números corretos. " +
                    "No aplicativo do banco, confira o nome de quem vai receber.",
            )
        },
    )
}

private fun explicarPix(codigo: CodigoPix) = if (codigo.integro) {
    Explicacao(
        Risco.ATENCAO,
        "Compare antes de pagar",
        buildList {
            codigo.recebedor?.let { add("Nome escrito no código: $it") }
            add("Valor: ${codigo.valor?.let(::reais) ?: "você é quem digita"}")
            add("O nome acima pode ser inventado. Vale o nome que o aplicativo do banco mostrar antes da senha.")
        },
    )
} else {
    Explicacao(
        Risco.ALTO,
        "Não pague: o código está alterado ou incompleto",
        listOf("Peça um código novo para quem vai receber."),
    )
}

private fun explicarChave(tipo: TipoChave) = Explicacao(
    Risco.ATENCAO,
    "Esta chave Pix é ${descricaoDa(tipo)}",
    listOf(
        "Não dá para saber de quem é só pela chave.",
        "No aplicativo do banco, confira o nome completo antes de colocar a senha. Se não for quem você espera, pare.",
    ),
)

private fun explicarMensagem(avaliacao: Avaliacao): Explicacao {
    // A pessoa colou só o texto: não sabemos se quem mandou está na agenda.
    val motivosEConselho = avaliacao.motivos - Sinal.DESCONHECIDO.explicacao + avaliacao.conselho
    return when (avaliacao.risco) {
        Risco.ALTO -> Explicacao(avaliacao.risco, "Peraí! Isso parece golpe", motivosEConselho)
        Risco.ATENCAO -> Explicacao(avaliacao.risco, "Cuidado com esta mensagem", motivosEConselho)
        Risco.NENHUM -> Explicacao(
            avaliacao.risco,
            "Não encontrei sinais conhecidos de golpe",
            listOf("Isso não é garantia. Se pedirem dinheiro, senha ou código, ligue para a pessoa antes."),
        )
    }
}

private fun nomeDo(banco: Banco) = banco.nome ?: "banco de código ${banco.codigo}"

private fun descricaoDa(tipo: TipoChave) = when (tipo) {
    TipoChave.CPF -> "um CPF"
    TipoChave.CNPJ -> "um CNPJ"
    TipoChave.TELEFONE -> "um número de celular"
    TipoChave.EMAIL -> "um e-mail"
    TipoChave.ALEATORIA -> "uma chave aleatória"
}

private fun reais(valor: BigDecimal): String = "R$ " + "%,.2f".format(BRASIL, valor)
