package app.perai.motor.casosdeuso

import app.perai.motor.explicacao.conselho
import app.perai.motor.mensagem.Mensagem
import app.perai.motor.mensagem.Risco
import app.perai.motor.mensagem.Sinal
import app.perai.motor.mensagem.regras.DetectorPorRegras
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AvaliarMensagemTest {
    private val avaliarMensagem = AvaliarMensagem(DetectorPorRegras())

    private fun risco(texto: String, salvo: Boolean = false) = avaliarMensagem.avaliar(Mensagem(texto, salvo))

    private fun espera(esperado: Risco, casos: List<String>, salvo: Boolean = false) {
        val errados = casos.map { it to risco(it, salvo) }.filter { it.second.risco != esperado }
        assertTrue(errados.isEmpty(), errados.joinToString("\n") { "[${it.second.risco} ${it.second.sinais}] ${it.first}" })
    }

    @Test fun `golpes conhecidos de numero desconhecido dao risco alto`() = espera(
        Risco.ALTO,
        listOf(
            "Oi mãe, troquei de número, me faz um PIX urgente",
            "Oi pai, meu celular quebrou, salva esse número. Preciso pagar uma conta hoje, consegue fazer um pix?",
            "vó sou eu seu neto, esse é meu número novo, me empresta 800 reais que te devolvo amanhã",
            "Mãe estou sem limite, meu app do banco travou. Faz a transferência no nome de Carlos Souza pra mim agora mesmo",
            "Central de Segurança: compra de R$ 2.499,00 aprovada. Não reconhece? Ligue 0800 imediatamente",
            "Enviei um código por engano pro seu celular, pode me passar os 6 números?",
            "Me informa o código que chegou por SMS para confirmar seu cadastro",
            "Aqui é do banco, preciso que confirme a senha do cartão",
            "Sua encomenda foi taxada. Regularize em https://correios-rastreio.com/pagar",
            "Boa tarde, seu processo foi favorável. Para liberar o alvará é preciso pagar as custas judiciais hoje via pix",
            "Parabéns, você foi sorteado! Resgate seu prêmio em bit.ly/premio-tv",
            "Para resolver, instale o AnyDesk no seu celular",
            "Você pode ganhar 10.000 reais investindo em bitcoin, lucro garantido, deposite hoje",
            "Consulte o seu Auxílio e faça o saque via Pix: https://auxilio.exemplo.social",
            "Empréstimo de 2 mil mesmo negativado, você só paga 200 de entrada",
            "Baixe a atualização http://meubanco-app.com/atualiza.apk",
        ),
    )

    @Test fun `conversa normal de numero desconhecido nao incomoda`() = espera(
        Risco.NENHUM,
        listOf(
            "Oi, tudo bem?",
            "Bom dia, aqui é o João do conserto da geladeira, posso passar às 14h?",
            "O conserto ficou em 150 reais, pode ser no pix",
            "Seu pedido saiu para entrega",
            "Oi, peguei seu contato com a Ana, você ainda faz bolo?",
            "Reunião confirmada para amanhã às 9h https://meet.google.com/abc-defg-hij",
            "Pesquisadora ganhou prêmio de ciência ontem",
            "Processo 8.100.20.1 já está no sistema",
            "Consulta confirmada: dra. Paula, quinta às 10h",
        ),
    )

    @Test fun `familia salva na agenda pode pedir pix sem alarme`() = espera(
        Risco.NENHUM,
        listOf(
            "Amor, me faz um pix de 50 reais pro mercado?",
            "Mãe, paga o boleto da escola hoje? é urgente",
            "me manda a senha do wifi",
            "chego rapidinho",
            "troquei de celular, ficou ótimo",
        ),
        salvo = true,
    )

    @Test fun `contato salvo com conta roubada tambem avisa`() = espera(
        Risco.ATENCAO,
        listOf(
            "Oi, me passa o código de 6 dígitos que chegou aí por SMS",
            "Consegue me emprestar 900 reais? meu app travou, faz no nome de Marcos Lima",
        ),
        salvo = true,
    )

    @Test fun `primeira isca sem pedido de dinheiro ja pede atencao`() =
        assertEquals(Risco.ATENCAO, risco("Oi mãe, esse é meu número novo").risco)

    @Test fun `truques de escrita nao escapam`() {
        assertTrue(Sinal.PEDE_DINHEIRO in risco("faz um P.I.X pra mim").sinais)
        assertTrue(Sinal.PEDE_DINHEIRO in risco("faz um p\u200Bix pra mim").sinais)
        assertTrue(Sinal.URGENCIA in risco("é URGÊNCIA").sinais)
    }

    @Test fun `site oficial passa e imitacao nao`() {
        fun falso(t: String) = Sinal.LINK_FALSO in risco(t).sinais
        val oficiais = listOf(
            "https://www.itau.com.br/cartoes",
            "https://banco.bradesco/html",
            "www.gov.br/receitafederal",
            "https://rastreamento.correios.com.br/app",
            "https://nubank.com.br",
        )
        val imitacoes = listOf(
            "https://itau-seguranca.com",
            "http://gov.br.regulariza.site/cpf",
            "https://gov-br.com",
            "http://nubank.com.br.app-x.net",
            "http://192.168.10.20/login",
            "https://nubank@premio.example/22",
            "http://xn--ita-hoa.com",
        )
        oficiais.forEach { assertTrue(!falso(it), it) }
        imitacoes.forEach { assertTrue(falso(it), it) }
    }

    @Test fun `conselho combina com o golpe`() {
        assertTrue("número antigo" in risco("Oi mãe, troquei de número, me faz um pix").conselho)
        assertTrue("código" in risco("me passa o código que chegou no sms").conselho)
        assertTrue("atrás do seu cartão" in risco("Central de segurança: compra aprovada, ligue urgente").conselho)
    }
}
