# Plano do classificador BERT

**Decisão:** duas camadas, regras e um BERT pequeno, ambos dentro do celular. Sem LLM.

**Estado:** ainda não começou. A versão 0.1.0 usa só as regras.

## Como as camadas se combinam

1. As regras rodam sempre. São rápidas e explicam o motivo do alerta.
2. O BERT avalia o texto e pode subir o risco quando as regras não reconhecem as palavras.
3. O BERT nunca baixa um alerta alto das regras.

No código, ele entra como uma implementação de `DetectorDeSinais`. Veja [ARQUITETURA.md](ARQUITETURA.md).

## Tamanho do modelo

| Modelo | Parâmetros | Tamanho estimado em 8 bits |
|---|---|---|
| BERTimbau base | cerca de 110 milhões | cerca de 110 MB |
| [bert-tiny inglês-português](https://huggingface.co/cnmoro/bert-tiny-embeddings-english-portuguese) | 4,39 milhões | cerca de 4,5 MB |

Só o tamanho *tiny* cabe em um app leve. A página desse modelo não informa a licença, que precisa ser esclarecida antes do uso.

## Dados

- [FraudWhatsApp.Br e FraudTelegram.Br](https://github.com/jmmfilho/sec-fraudimabr): mensagens reais em português, de grupos. O repositório não tem arquivo de licença, então é preciso pedir autorização aos autores.
- Faltam conversas entre duas pessoas: falso parente, falsa central e falso advogado. É o que mais importa para este app.
- Toda mensagem coletada precisa de autorização e deve ter nomes, números e chaves trocados.

## Quando entra no app

Só se, em mensagens que não foram usadas no treino, o conjunto regras + BERT:

- avisar em mais golpes do que as regras sozinhas;
- não aumentar os alarmes falsos em conversas normais;
- responder em menos de 200 ms em um celular simples.

A comparação deve incluir um modelo clássico (TF-IDF com regressão logística). Se ele empatar com o BERT, fica o mais simples.
