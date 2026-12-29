# Arquitetura

O Peraí segue as ideias da Clean Architecture em uma versão enxuta: a regra de negócio não conhece o Android, e as dependências apontam sempre para dentro.

```mermaid
flowchart LR
    subgraph app["app (Android)"]
        notificacao["notificacao<br>lê o WhatsApp"]
        principal["principal<br>tela inicial"]
        alerta["alerta<br>aviso e tela cheia"]
    end
    subgraph motor["motor (Kotlin puro)"]
        explicacao["explicacao<br>textos para a pessoa"]
        casosdeuso["casosdeuso<br>o que o app faz"]
        dominio["mensagem e pagamento<br>regras de negócio"]
    end
    notificacao --> alerta
    principal --> alerta
    notificacao --> casosdeuso
    principal --> casosdeuso
    principal --> explicacao
    alerta --> explicacao
    explicacao --> casosdeuso
    explicacao --> dominio
    casosdeuso --> dominio
```

## Módulo `motor`

É Kotlin puro. Como não depende do Android, o Gradle recusa qualquer `import android.*` nele, e os testes rodam em segundos no computador.

| Pacote | Responsabilidade |
|---|---|
| `mensagem` | Sinais de golpe, cálculo do risco e identificação do remetente |
| `mensagem.regras` | Detector atual, feito de expressões regulares |
| `pagamento` | Leitura e validação de boleto, chave Pix e copia e cola |
| `casosdeuso` | `AvaliarMensagem`, `VigiarConversas` e `ConferirConteudo` |
| `explicacao` | Transforma os resultados nas frases que a pessoa lê |
| `texto` | Normalização de texto, de uso interno |

## Módulo `app`

| Pacote | Responsabilidade |
|---|---|
| `notificacao` | Recebe as notificações e extrai as mensagens |
| `alerta` | Monta a notificação de aviso e a tela cheia |
| `principal` | Tela inicial, permissões e conferência |

`Dependencias.kt` é o único lugar que escolhe as implementações. As outras classes recebem prontas as peças de que precisam.

## Caminho de uma mensagem

1. `EscutaNotificacoes` recebe a notificação, e `LeitorDeNotificacao` extrai as mensagens.
2. `Remetente` descobre quem mandou e se está na agenda.
3. `VigiarConversas` pede os sinais ao `DetectorDeSinais`, soma com os da conversa e decide se é hora de avisar.
4. `NotificadorDeAlertas` mostra o aviso, com os textos de `explicacao`.

## Decisões

- **Sem bibliotecas externas.** O app é pequeno, então a injeção de dependências é manual e as telas usam só o que vem no Android. Isso também facilita a auditoria de um app que lê notificações.
- **Uma interface só onde há troca prevista.** `DetectorDeSinais` existe porque o [classificador BERT](PLANO-BERT.md) deve entrar ali. Classes com uma única implementação não têm interface.
- **Textos do alerta no `motor`.** Eles fazem parte da orientação de segurança e são testados junto com as regras. Os rótulos das telas ficam em `strings.xml`.
- **Nomes em português.** O assunto é brasileiro (boleto, Pix, golpe do falso parente), e o código usa as mesmas palavras.

## Como acrescentar um golpe

1. Em `RegrasDeTexto.kt`, acrescente a expressão a um sinal que já existe ou crie um `Sinal` novo.
2. Se criou um sinal, escreva a explicação em `ExplicacaoDaMensagem.kt`. Sem ela, o projeto não compila.
3. Em `AvaliarMensagemTest.kt`, inclua um exemplo do golpe e uma mensagem normal parecida, que **não** deve gerar alerta.
