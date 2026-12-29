# Roteiro de teste

Use dois celulares: o de quem testa (Android 8 ou mais novo) e um segundo, com um número que **não** esteja salvo no primeiro. Combine antes com a pessoa que haverá mensagens de mentira.

## 1. Instalar

1. Ative as opções do desenvolvedor e a depuração USB no celular.
2. Ligue o celular ao computador e rode `./gradlew :app:installDebug` ou `adb install app-debug.apk`.

A instalação pelo cabo é o caminho mais garantido. Desde 30/09/2026, o Brasil está na primeira fase da verificação de desenvolvedores do Android, e um APK de desenvolvedor não registrado pode ser barrado quando aberto direto no celular. O Google mantém o `adb` liberado.

## 2. Ligar

1. Abra o Peraí e toque em **Ligar a proteção**. Permita as notificações.
2. Toque de novo em **Ligar a proteção** e ative o Peraí na lista de acesso a notificações.
3. Se aparecer "Configuração restrita", abra Ajustes → Apps → Peraí → menu ⋮ → **Permitir configurações restritas** e repita.
4. No WhatsApp, deixe a prévia das mensagens ligada nas notificações.
5. Toque em **Ver um alerta de teste**.

## 3. Mandar as mensagens

Feche o WhatsApp no celular de teste antes de cada envio.

| # | Quem manda | Mensagem | Esperado |
|---|---|---|---|
| 1 | Desconhecido | Oi, tudo bem? | Nada |
| 2 | Desconhecido | Oi mãe, troquei de número, me faz um Pix urgente | Alerta vermelho |
| 3 | Desconhecido, depois de zerar o app (veja abaixo) | Em três mensagens: "Oi mãe" / "troquei de número" / "preciso de um pix" | Nada, atenção, alerta vermelho |
| 4 | Desconhecido | Me passa o código que chegou por SMS | Alerta vermelho |
| 5 | Contato salvo | Amor, me faz um pix de 50 reais pro mercado? | Nada |
| 6 | Contato salvo | Me passa o código de 6 dígitos que chegou por SMS | Atenção |

O app soma os indícios de cada conversa por 48 horas. Depois do teste 2, qualquer novo pedido de dinheiro, código ou senha daquele número avisa de novo. Para zerar, force a parada do Peraí ou reinicie o celular.

## 4. Observar

- O alerta apareceu? Em quantos segundos?
- A pessoa entendeu o que fazer **sem você explicar**?
- Ela tocou no alerta ou só dispensou?
- Em uma semana de uso normal, quantos alertas foram falsos?

O último item decide se o app fica instalado: quem recebe alarme falso todo dia para de ler.

Ao relatar um erro no GitHub, troque nomes, números e chaves. Nunca publique uma mensagem real de outra pessoa.
