package app.perai.motor.mensagem.regras

import app.perai.motor.mensagem.Sinal

/**
 * As regras são expressões simples sobre o texto já normalizado (minúsculo, sem acento).
 * Para acrescentar um golpe novo: crie a regra aqui e um exemplo em AvaliarMensagemTest.
 */
internal object RegrasDeTexto {
    private const val PEDIR =
        "(?:me |mim )?(?:" +
            "manda|mandar|envia|enviar|passa|passar|informa|informar|informe|fala|falar|diz|dizer|" +
            "digita|encaminha|encaminhar|repassa|confirma|confirmar|confirme" +
            ")"

    private val regras: Map<Sinal, Regex> = mapOf(
        Sinal.PEDE_DINHEIRO to umaDestas(
            "\\bp[\\s._-]?[i1!][\\s._-]?x\\b",
            "\\btransfer(?:e|ir|encia|isse)\\b",
            "\\bdeposit(?:a|e|ar|o)\\b",
            "\\bemprest(?:a|ar|imo|ado|asse)\\b",
            "\\bpag(?:a|ar|asse|amento)\\b.{0,30}\\b(?:conta|boleto|pra mim|para mim|hoje|agora|taxa|valor|custas)\\b",
            "\\bboleto\\b",
            "\\b(?:manda|envia|preciso de|arruma|consegue)\\b.{0,20}(?:r\\$ ?\\d|\\d+ ?(?:reais|mil|conto))",
        ),
        Sinal.URGENCIA to umaDestas(
            "\\burgen(?:te|cia|temente)\\b",
            "\\bagora mesmo\\b",
            "\\bimediat(?:o|a|amente)\\b",
            "\\bo mais rapido\\b",
            "\\brapid(?:o|inho)\\b",
            "\\bultim[oa]s? (?:chance|horas?|dia|aviso)\\b",
            "\\bainda hoje\\b",
            "\\bate hoje\\b",
            "\\bvence hoje\\b",
            "\\bem \\d+ ?(?:min|minutos|h|horas)\\b",
        ),
        Sinal.TROCOU_NUMERO to umaDestas(
            "\\b(?:troquei|mudei|mudando|trocando)\\b.{0,20}\\b(?:numero|celular|telefone|chip|whats\\w*)\\b",
            "\\b(?:numero|whats\\w*|contato) novo\\b",
            "\\bnovo (?:numero|whats\\w*|contato)\\b",
            "\\b(?:salva|anota|adiciona)\\b.{0,20}\\b(?:numero|contato)\\b",
            "\\b(?:celular|telefone)\\b.{0,15}\\b(?:quebrou|caiu|estragou|molhou|pifou)\\b",
            "\\b(?:perdi|quebrei) (?:o |meu |o meu )?(?:celular|telefone)\\b",
        ),
        Sinal.FINGE_PARENTE to umaDestas(
            "^(?:oi+|ola|bom dia|boa tarde|boa noite|e ai)?,? ?(?:mae|maezinha|pai|paizinho|vo|vovo|vozinha|tia|tio|filh[oa]|amor)\\b",
            "\\b(?:sou eu|e o seu|e a sua|e seu|e sua),? (?:mae|pai|filh[oa]|net[oa]|sobrinh[oa]|irma[o]?|prim[oa])\\b",
        ),
        Sinal.EVITA_LIGACAO to umaDestas(
            "\\bnao (?:conta|fala|comenta|diz)\\b.{0,15}\\b(?:ninguem|nada)\\b",
            "\\bnao (?:me )?lig(?:a|ue)\\b",
            "\\bnao (?:posso|consigo|da pra|da para)\\b.{0,15}\\b(?:ligar|falar|atender|ligacao|audio)\\b",
            "\\b(?:microfone|audio)\\b.{0,20}\\b(?:quebrad|ruim|nao funciona)",
        ),
        Sinal.CONTA_DE_TERCEIRO to umaDestas(
            "\\b(?:limite|app|aplicativo|conta)\\b.{0,30}\\b(?:estourou|excedid|atingi|bloquead|travou|travad|fora do ar|nao (?:abre|entra|funciona))",
            "\\b(?:no|em) nome d[eoa]\\b",
            "\\bconta d[eoa] (?:um |uma )?(?:amig|colega|vendedor|fornecedor|lojista)",
        ),
        Sinal.PEDE_CODIGO to umaDestas(
            "\\b$PEDIR\\b.{0,30}\\bcodigo\\b.{0,60}\\b(?:chegou|chegar|sms|digitos|numeros|verificacao|confirmacao|whats\\w*|recebeu|recebido|engano)\\b",
            "\\bcodigo\\b.{0,60}\\b(?:chegou|chegar|sms|digitos|engano|recebeu|enviei|mandei)\\b.{0,60}\\b$PEDIR\\b",
        ),
        Sinal.PEDE_SENHA to umaDestas(
            "\\b$PEDIR\\b.{0,25}\\b(?:senha(?! (?:do |da |de )?(?:wi-?fi|internet|rede|netflix))|cvv|token|numero do cartao|dados do cartao)\\b",
        ),
        Sinal.ACESSO_REMOTO to umaDestas(
            "\\b(?:any ?desk|team ?viewer|rust ?desk|quick ?support|air ?droid)\\b",
            "\\b(?:instala|instale|instalar|baixa|baixe|baixar)\\b.{0,30}\\b(?:apk|aplicativo de seguranca|modulo de seguranca)\\b",
        ),
        Sinal.FALSA_CENTRAL to umaDestas(
            "\\bcentral de (?:seguranca|atendimento|prevencao|cartoes|relacionamento)\\b",
            "\\bcompra\\b.{0,40}\\b(?:aprovada|suspeita|nao reconhec\\w*|em analise)\\b",
            "\\bnao reconhec\\w*.{0,20}\\b(?:compra|transacao)\\b",
            "\\b(?:sua )?conta\\b.{0,20}\\b(?:sera|foi|esta)\\b.{0,10}\\b(?:bloquead|suspens|cancelad)",
            "\\b(?:transacao|movimentacao|acesso) suspeit[oa]\\b",
            "\\bpontos\\b.{0,30}\\b(?:expira|vence)",
        ),
        Sinal.FALSO_ADVOGADO to umaDestas(
            "\\b(?:alvara|precatorio|causa ganha|ganhou a causa|valores? (?:a receber|liberad\\w+))\\b",
            "\\bprocesso\\b.{0,60}\\b(?:liberad\\w+|ganh\\w+|favoravel|receber|custas)\\b",
            "\\bcustas (?:processuais|judiciais)\\b",
        ),
        Sinal.TAXA_DE_ENTREGA to umaDestas(
            "\\b(?:encomenda|pacote|entrega|objeto|pedido)\\b.{0,50}\\b(?:taxad\\w+|retid\\w+|taxa|alfandeg\\w+|tribut\\w+)\\b",
            "\\btaxa\\b.{0,30}\\b(?:encomenda|pacote|entrega|alfandeg\\w+)\\b",
        ),
        Sinal.PREMIO to umaDestas(
            "\\bvoce (?:foi|e) (?:o |a )?(?:sortead|contemplad|ganhador|premiad|selecionad)",
            "\\bvoce (?:acaba de ganhar|ganhou)\\b.{0,30}\\b(?:premio|sorteio|iphone|celular|carro|r\\$|pix)",
            "\\bresgat(?:e|ar)\\b.{0,20}\\b(?:premio|brinde|bonus)\\b",
        ),
        Sinal.FALSO_INVESTIMENTO to umaDestas(
            "\\b(?:invest\\w+|trad(?:er|ing|e)|forex|bitcoins?|btc|cripto\\w*|plataforma|robo|bot)\\b.{0,100}\\b(?:lucr\\w+|retornos?|ganh(?:ar|e|ando|ei|os)|garanti\\w+)\\b",
            "\\b(?:lucr\\w+|retornos?|ganh(?:ar|e|ando|ei|os)|garanti\\w+)\\b.{0,100}\\b(?:invest\\w+|trad(?:er|ing|e)|forex|bitcoins?|btc|cripto\\w*)\\b",
            "\\b(?:comece|comecar) a (?:ganhar|lucrar)\\b",
            "\\bpix\\b.{0,30}\\b(?:multiplicad\\w+|em dobro|turbinad\\w+)\\b",
        ),
        Sinal.FALSO_BENEFICIO to umaDestas(
            "\\b(?:consulte|faca o saque|cadastre|solicite|clique|resgate)\\b.{0,80}\\b(?:auxilio|bolsa familia|fgts|abono|beneficio|valores a receber)\\b",
            "\\b(?:auxilio|bolsa familia|fgts|abono|beneficio)\\b.{0,80}\\b(?:consulte|faca o saque|cadastre|solicite|clique|resgate)\\b",
        ),
        Sinal.EMPRESTIMO_FACIL to umaDestas(
            "\\bemprestimos?\\b.{0,80}\\b(?:negativad\\w+|sem consulta|de entrada|sem burocracia)\\b",
            "\\bnegativad\\w+\\b.{0,80}\\bemprestimos?\\b",
        ),
        Sinal.FALSO_EMPREGO to umaDestas(
            "\\brenda extra\\b",
            "\\b(?:ganh(?:e|ar|a|ando)|receb(?:a|er))\\b.{0,30}\\b(?:por dia|por hora|diarios?|por tarefa)\\b",
            "\\b(?:curtir|avaliar|seguir)\\b.{0,20}\\b(?:videos?|perfis|produtos|lojas|hoteis)\\b",
            "\\bvaga\\b.{0,40}\\b(?:meio periodo|home office|sem experiencia)\\b",
        ),
    )

    fun sinais(normalizado: String): Set<Sinal> =
        regras.filterValues { it.containsMatchIn(normalizado) }.keys

    private fun umaDestas(vararg alternativas: String) = Regex(alternativas.joinToString("|"))
}
