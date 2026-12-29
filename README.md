# Peraí

Aplicativo Android de código aberto que avisa quando uma mensagem do WhatsApp parece golpe. Também confere boleto e Pix antes do pagamento.

Foi pensado para quem mais cai em golpe: letras grandes, frases curtas e uma orientação clara sobre o que fazer.

> **Estado: 0.1.0, protótipo.** O motor de regras tem testes. O app ainda não foi testado em um celular. Ele ajuda a desconfiar, mas não garante que uma mensagem, um boleto ou uma chave sejam seguros.

## O que faz

- **Alerta de mensagem:** soma indícios como número desconhecido, pedido de dinheiro, pressa e "troquei de número". Também junta os indícios quando o golpista divide a conversa em várias mensagens.
- **Conferência de boleto:** valida os dígitos e mostra banco, valor e vencimento para comparar com o papel.
- **Conferência de Pix:** identifica o tipo da chave. No copia e cola, mostra nome e valor e percebe se o código foi alterado.
- **Compartilhar:** dá para enviar uma mensagem do WhatsApp para o Peraí pelo menu Compartilhar.

## Privacidade

O app não pede a permissão `INTERNET`, então o Android não deixa nada sair do celular. O build falha se alguém acrescentar essa permissão. O texto das mensagens não é gravado: em memória ficam só os indícios de cada conversa.

## Como gerar o APK

No GitHub, cada push roda os testes e gera o APK. Ele fica em **Actions → última execução → perai-apk**.

No computador, com Android Studio ou com JDK 17 e o SDK do Android:

```bash
./gradlew :motor:test
./gradlew :app:lintDebug
./gradlew :app:installDebug   # com o celular ligado por USB
```

Cada build do GitHub usa uma assinatura de teste diferente. Para instalar um APK novo por cima do antigo, desinstale o antigo primeiro.

O passo a passo para testar está em [docs/ROTEIRO-DE-TESTE.md](docs/ROTEIRO-DE-TESTE.md).

## Como está organizado

| Pasta | O que tem |
|---|---|
| `motor/` | Regras de golpe, boleto e Pix. Kotlin puro, sem Android, testável em qualquer computador. |
| `app/` | Leitura das notificações, alerta e telas. Sem bibliotecas externas além do Kotlin. |
| `docs/` | Arquitetura, roteiro de teste e plano do classificador. |

As camadas, as decisões e o passo a passo para acrescentar um golpe novo estão em [docs/ARQUITETURA.md](docs/ARQUITETURA.md).

## Quanto as regras acertam

Medição feita com as bases públicas [FraudWhatsApp.Br e FraudTelegram.Br](https://github.com/jmmfilho/sec-fraudimabr), que não estão incluídas aqui. As regras foram ajustadas em metade das mensagens, e os números são da outra metade:

| Base | Golpes com aviso | Alarmes falsos |
|---|---|---|
| WhatsApp | 26 de 43 (60%) | 20 de 1.367 (1,5%) |
| Telegram | 1.062 de 1.437 (74%) | 13 de 630 (2,1%) |

Três cuidados ao ler esses números:

- São mensagens de **grupos de 2022**, na maioria falso investimento. Não medem o golpe do falso parente nem conversas entre duas pessoas.
- Todos os remetentes foram tratados como desconhecidos.
- Há textos parecidos entre as duas metades, e parte dos erros da base inteira foi vista antes da divisão. O resultado real pode ser pior.

## Limites conhecidos

- O WhatsApp não deixa outro app ler as conversas. O Peraí só vê o que aparece na **notificação**: conversa silenciada, conversa aberta na tela ou notificação sem prévia do texto não geram alerta.
- Áudio, imagem e PDF não são analisados.
- Saber se o contato está salvo depende de como o WhatsApp escreve o nome na notificação. Uma conta comercial fora da agenda pode aparecer com nome e passar por conhecida.
- Boleto falso pode ter números corretos. O nome de quem recebe só o aplicativo do banco confirma.

## Próximos passos

1. Testar em celulares reais e ajustar os alertas.
2. Acrescentar um classificador BERT pequeno, dentro do celular. Veja [docs/PLANO-BERT.md](docs/PLANO-BERT.md).

## Licença

[MIT](LICENSE)
