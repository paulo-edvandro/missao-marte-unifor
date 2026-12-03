# Fase 7, planejamento da melhoria (MM-13)

Registro de 03/12/2026. Responsável: Lucas. Este documento fecha o escopo antes de qualquer linha de código, como a issue #13 pede.

## 1. De onde partimos

A pasta `fase-07-evolucao-livre` é uma cópia da `fase-06-android`, sem `build`, `.gradle`, `local.properties` e `ranking.json`. As fases anteriores não foram alteradas.

Motivo da escolha: o AVA diz para usar o código existente apenas como referência e não copiar código, enquanto o enunciado da própria Fase 7 manda partir da pasta `fase-07-evolucao-livre` do professor. Essa pasta de referência é um cliente bem maior do que o nosso: dois modos de jogo, clássico e dinâmico, com arma e inimigo perseguidor, 208 testes no cliente e 36 no servidor. Copiar essa base contrariaria a regra do AVA e apagaria a autoria das nossas Fases 1 a 6.

Decisão registrada: **seguimos a nossa própria evolução**, que é o que o AVA pede, e a pasta do professor fica como leitura de referência. A melhoria abaixo é pequena de propósito, para caber no tempo que resta e ser demonstrável.

## 2. Melhoria escolhida

**Ritmo progressivo dos perigos.** A cada turno os perigos se movem, e a quantidade de passos por turno cresce conforme a partida avança.

Regra:

| Turnos jogados | Passos por perigo a cada turno |
| --- | --- |
| 0 a 7 | 1 |
| 8 a 15 | 2 |
| 16 em diante | 3, e não passa disso |

O turno conta cada comando que chega à partida, ou seja, movimento ou embarque. Comando inválido, abandono e tentativa de embarque sem passageiro não contam.

Efeito no modo clássico, declarado como o enunciado exige: o modo clássico não é mais estático. Antes os inimigos andavam sempre uma célula por turno; agora a pressão aumenta com o tempo. Nenhuma outra regra mudou. Pontuação, vidas, capacidade da nave, vitória e ranking continuam iguais.

## 3. Alternativas descartadas

- **Personalização da nave pela cor.** Rápida, mas quase toda dentro da tela, rende pouco em arquitetura.
- **Novo comportamento de inimigo atrás de uma interface de movimento.** Daria mais SOLID, mas exige refatorar `Perigo` e o tempo até a apresentação é curto.
- **Nova arma ou modo dinâmico.** Fora do tamanho do nosso cliente, que não tem tiro nem tempo real.
- **Nova dificuldade no enum.** O servidor valida o enum, então exigiria mudança de API e nova publicação.

## 4. Camadas e classes tocadas

| Camada | Arquivo | Papel |
| --- | --- | --- |
| dominio | `RitmoDosPerigos` | Interface nova, o ponto de extensão da regra |
| dominio | `RitmoProgressivo` | Implementação padrão: 1 passo, sobe a cada 8 turnos, teto 3 |
| dominio | `Missao` | `moverPerigos` passa a receber quantos passos dar |
| aplicacao | `SessaoPartida` | Conta turnos, guarda o ritmo e pergunta os passos |
| gdx | `TelaPartida` | Mostra o ritmo atual no painel e no resumo |

`dominio` e `aplicacao` continuam sem importar `com.badlogic`. O tempo segue como parâmetro, pelo `Relogio`.

## 5. Riscos

- **Testes antigos dependem do movimento dos perigos.** Mitigado rodando a suíte inteira, não só os testes novos.
- **Uma linha a mais no painel de telemetria.** Mitigado ajustando o espaçamento do painel de 17,5 para 18,5 para caber a linha nova.
- **Ritmo agressivo demais.** O teto de 3 passos e a subida a cada 8 turnos deixam a partida difícil, mas vencível no mapa padrão.
- **Servidor.** Nada muda na API, porque o ritmo é regra de cliente.

## 6. Critério de aceite

- A regra nova vale em partida normal, sem mudar mais nada.
- Os testes antigos continuam passando sem alteração de expectativa.
- Existe teste que falha se o ritmo voltar a ser fixo.
- O ritmo aparece na tela, no painel e no resumo.
- `:core:test` verde com a suíte inteira.

## 7. Testes definidos antes de implementar

- `RitmoProgressivoTest`: um passo até o turno 7, dois passos no 8, três a partir do 16, teto respeitado, turno negativo não quebra.
- `MissaoRitmoTest`: um passo anda uma célula, três passos andam três células e o perigo para na borda do mapa.
- `SessaoPartidaRitmoTest`: cada comando conta um turno, comando inválido não conta, o ritmo define os passos, partida nova começa com um passo.
- `TelaPartidaTest`: o resumo do painel mostra o ritmo atual.
