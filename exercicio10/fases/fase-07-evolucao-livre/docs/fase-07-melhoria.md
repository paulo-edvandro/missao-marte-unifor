# Fase 7, execução da melhoria (MM-14)

Registro de 03/12/2026. Implementa o escopo fechado em `fase-07-planejamento.md`.

## O que foi feito

- `RitmoDosPerigos`, interface nova no domínio, é o ponto de extensão: qualquer regra de ritmo pode entrar sem tocar na sessão.
- `RitmoProgressivo` implementa a regra escolhida: um passo por turno, mais um passo a cada 8 turnos, teto de 3.
- `Missao.moverPerigos` agora recebe a quantidade de passos e repete o movimento do perigo.
- `SessaoPartida` conta turnos, recebe o ritmo no construtor e expõe `getTurnos` e `getPassosDosPerigos`. Quem já usava os construtores antigos continua igual, porque o padrão é o ritmo progressivo.
- `TelaPartida` mostra o ritmo no painel de telemetria, no painel compacto e no resumo do HUD.

## Resultado da suíte

- `:core:test`: **106 testes, 0 falhas**, 1 ignorado.
- O ignorado é o `ServidorRealTest`, que já existia e depende de um servidor no ar.
- Testes novos: `RitmoProgressivoTest` (4), `MissaoRitmoTest` (3), `SessaoPartidaRitmoTest` (4) e uma verificação a mais no `TelaPartidaTest`.

## O que poderia ter quebrado e não quebrou

- A suíte de telas e de layout, que desenha o painel: o espaçamento foi ajustado de 17,5 para 18,5 para caber a linha nova.
- Os testes de sessão existentes, que constroem a partida e movem a nave: o ritmo padrão começa em um passo, então o comportamento do primeiro turno é o mesmo de antes.
- A integração online e o ranking: não dependem do movimento dos perigos.

## Limitações

- O cliente gráfico não foi aberto nesta máquina durante a validação. A tela foi verificada pelo teste de cabeça (`TelaPartidaTest`), que confere o texto do resumo, e não por inspeção visual.
- O Android não foi recompilado. O módulo `:android` não foi tocado e continua reutilizando o `:core`.
- O ritmo não foi calibrado com jogadores. Os números 8 turnos e 3 passos são uma escolha inicial, fácil de mudar em `RitmoProgressivo`.

## Estabilização MM-15 (03/12/2026)

O resultado de 106 testes acima pertence ao PR original da melhoria. Na MM-15 foi corrigida a tentativa de embarque sem passageiro que consumia turno, contrariando o planejamento. A suíte completa após a correção passou com **107 testes, 0 falhas e 1 ignorado** (`ServidorRealTest`). A validação mais recente está em [fechamento-mm15.md](../../../../docs/fechamento-mm15.md).
