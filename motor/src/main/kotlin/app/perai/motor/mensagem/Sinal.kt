package app.perai.motor.mensagem

/**
 * Indícios de golpe que o motor procura. [peso] entra na soma do risco.
 * O texto que a pessoa lê sobre cada um fica no pacote `explicacao`.
 */
enum class Sinal(val peso: Int) {
    DESCONHECIDO(2),
    PEDE_DINHEIRO(2),
    URGENCIA(1),
    TROCOU_NUMERO(3),
    FINGE_PARENTE(1),
    EVITA_LIGACAO(2),
    CONTA_DE_TERCEIRO(2),
    PEDE_CODIGO(5),
    PEDE_SENHA(5),
    ACESSO_REMOTO(5),
    FALSA_CENTRAL(4),
    FALSO_ADVOGADO(3),
    TAXA_DE_ENTREGA(3),
    PREMIO(3),
    FALSO_EMPREGO(3),
    FALSO_INVESTIMENTO(3),
    FALSO_BENEFICIO(3),
    EMPRESTIMO_FACIL(3),
    LINK_CURTO(2),
    LINK_FALSO(4),
}
