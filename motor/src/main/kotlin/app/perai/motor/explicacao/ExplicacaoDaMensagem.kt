package app.perai.motor.explicacao

import app.perai.motor.mensagem.Avaliacao
import app.perai.motor.mensagem.Sinal

/** Motivos do alerta, do mais grave para o mais leve. */
val Avaliacao.motivos: List<String>
    get() = sinais.sortedByDescending { it.peso }.map { it.explicacao }

/** O que fazer agora, em uma frase. */
val Avaliacao.conselho: String
    get() = conselhoPara(sinais)

/** O texto que a pessoa lê, por isso é curto e sem jargão. */
internal val Sinal.explicacao: String
    get() = when (this) {
        Sinal.DESCONHECIDO -> "Este número não está salvo na sua agenda."
        Sinal.PEDE_DINHEIRO -> "Está pedindo dinheiro ou pagamento."
        Sinal.URGENCIA -> "Está com pressa. Golpista não quer que você pare para pensar."
        Sinal.TROCOU_NUMERO -> "Diz que trocou de número. É o começo mais comum do golpe do falso parente."
        Sinal.FINGE_PARENTE -> "Fala como se fosse da sua família."
        Sinal.EVITA_LIGACAO -> "Pede segredo ou diz que não pode falar por ligação."
        Sinal.CONTA_DE_TERCEIRO -> "Pede para pagar na conta de outra pessoa."
        Sinal.PEDE_CODIGO -> "Quer o código que chegou no seu celular. Com ele, roubam o seu WhatsApp."
        Sinal.PEDE_SENHA -> "Quer a sua senha ou os dados do seu cartão. Banco nunca pede isso."
        Sinal.ACESSO_REMOTO -> "Quer que você instale um programa. Com ele, controlam o seu celular."
        Sinal.FALSA_CENTRAL -> "Fala como se fosse o banco, sobre compra ou conta bloqueada."
        Sinal.FALSO_ADVOGADO -> "Fala de processo ou dinheiro liberado na Justiça."
        Sinal.TAXA_DE_ENTREGA -> "Cobra uma taxa para liberar encomenda."
        Sinal.PREMIO -> "Promete prêmio ou dinheiro fácil."
        Sinal.FALSO_EMPREGO -> "Oferece ganho alto por tarefa simples."
        Sinal.FALSO_INVESTIMENTO -> "Promete lucro com investimento, robô ou moeda digital."
        Sinal.FALSO_BENEFICIO -> "Usa o nome de um auxílio do governo para você clicar ou se cadastrar."
        Sinal.EMPRESTIMO_FACIL -> "Oferece empréstimo fácil demais. Costumam cobrar uma entrada e sumir."
        Sinal.LINK_CURTO -> "Tem um link que esconde o endereço verdadeiro."
        Sinal.LINK_FALSO -> "O link imita o site de uma empresa conhecida, mas não é o oficial."
    }

private fun conselhoPara(sinais: Set<Sinal>): String = when {
    Sinal.PEDE_CODIGO in sinais -> "Não passe o código para ninguém, nem para conhecidos."
    Sinal.PEDE_SENHA in sinais -> "Não passe a senha nem os dados do cartão para ninguém."
    Sinal.ACESSO_REMOTO in sinais -> "Não instale nada que pediram por mensagem."
    Sinal.FALSA_CENTRAL in sinais ->
        "Não ligue para o número da mensagem. Ligue para o número que está atrás do seu cartão."
    Sinal.FALSO_ADVOGADO in sinais ->
        "Não pague nada. Ligue para o seu advogado no número que você já tinha."
    Sinal.TROCOU_NUMERO in sinais || Sinal.FINGE_PARENTE in sinais ->
        "Não pague nada agora. Ligue para a pessoa no número antigo e ouça a voz dela."
    Sinal.FALSO_INVESTIMENTO in sinais -> "Não mande dinheiro. Lucro garantido não existe."
    Sinal.EMPRESTIMO_FACIL in sinais -> "Não pague nada adiantado. Empréstimo de verdade não cobra entrada."
    Sinal.FALSO_BENEFICIO in sinais -> "Não toque no link. Consulte no aplicativo oficial ou em uma agência da Caixa."
    Sinal.LINK_FALSO in sinais || Sinal.LINK_CURTO in sinais || Sinal.TAXA_DE_ENTREGA in sinais ->
        "Não toque no link. Abra o aplicativo ou o site oficial da empresa."
    else -> "Não pague nada agora. Mostre esta mensagem para alguém de confiança."
}
