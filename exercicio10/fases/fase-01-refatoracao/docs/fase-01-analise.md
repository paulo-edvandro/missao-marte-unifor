# Fase 1, análise do jogo atual e proposta de separação

Registro de 29/11/2026. Este documento atende a issue #1 (MM-01) e serve de base para a #2 (MM-02).

## Ambiente usado

- Temurin 17.0.21.1, javac 17.0.21.1, Windows.
- Versão analisada: `projeto_marte_missao`, commit `0e4304f`, pasta `src/solidexercicio10`.

## Comandos executados

Compilação da versão analisada:

```
javac -encoding UTF-8 -d build/classes src/solidexercicio10/**/*.java
```

Execução com entrada roteirizada, para registrar o comportamento sem abrir um jogo manual:

```
printf '1\nLucas\n2\n3\n\nw\nc\ns\nq\n4\n' | java -cp build/classes solidexercicio10.Main
```

Os quatro programas de teste da versão anterior também foram executados e passaram: `JogoServiceTest`, `ArquivoRankingRepositoryTest`, `MapaRendererTest` e `SolidPauloTest`.

## Regras observadas na execução

- Pontuação inicial: 30 no fácil, 20 no médio, 15 no difícil.
- Cada movimento custa 1 ponto. Chegar a zero encerra a partida.
- A nave começa na base, na posição (0,0), com 3 vidas.
- Cada colisão com asteroide ou inimigo tira 1 vida. Sem vidas, a partida termina.
- O mapa é quadrado, de -tamanho a +tamanho, e o tamanho aceito vai de 2 a 50.
- São 5 passageiros no mapa, cada um com uma pontuação própria, e a nave carrega no máximo 2.
- O comando `c` embarca o passageiro que estiver na mesma posição da nave.
- A vitória exige embarcar todos os passageiros, entregar todos na base e estar em (0,0).
- O ranking guarda as melhores pontuações em arquivo e mostra as 5 primeiras.
- O comando `q` abandona a partida sem gravar no ranking.

## Fluxo de uma partida

1. O menu pede nome do piloto, dificuldade e tamanho do mapa.
2. A missão é criada com nave, passageiros e perigos sorteados, sem repetir posição.
3. A cada turno o mapa é desenhado, o jogador digita um comando e as regras são aplicadas.
4. Os inimigos se movem depois do comando do jogador.
5. O fim chega por vitória, por falta de vidas, por falta de pontos ou por abandono.
6. Na vitória, a pontuação vai para o ranking.

## Classes e responsabilidades na versão anterior

| Pacote | Classes | Responsabilidade |
| --- | --- | --- |
| model | Nave, Missao, Passageiro, Professor, Engenheiro, Astronauta, Asteroide, Inimigo, Dificuldade, EntidadeMapa, Movel, Posicionavel | Regras e estado do jogo |
| service | JogoService, FabricaMissao | Menus, leitura de entrada e regras da partida |
| presentation | JogoConsole, MapaRenderer | Textos, leitura de comando e desenho do mapa |
| repository | RankingRepository, ArquivoRankingRepository, RankingEntry | Gravação do ranking em arquivo |

## Acoplamento encontrado

- O `JogoService` importa `JogoConsole`, `MapaRenderer` e `RankingEntry`, ou seja, a camada de regras conhece a interface e a infraestrutura.
- O mesmo `JogoService` lê `Scanner`, interpreta `char` e converte texto em número dentro do laço da partida.
- O desenho do mapa e a decisão de fim de partida ficam no mesmo método, o que impede testar a regra sem console.
- `MapaRenderer` recebe a missão inteira para desenhar, misturando leitura de estado com saída de texto.

## Arquitetura atual

```
Main
  -> JogoService (regras + menu + Scanner + tempo)
       -> JogoConsole (texto e leitura)
       -> MapaRenderer (desenho)
       -> ArquivoRankingRepository (arquivo)
       -> FabricaMissao
       -> model
```

## Arquitetura proposta nesta fase

```
Main  (monta as dependências)
  -> ConsoleJogo (adaptador: menu, leitura e escrita)
       -> SessaoPartida (coordena o turno)
            -> Missao, Nave, Passageiro, Perigo (regras)
            -> FabricaMissao
       -> RankingArquivo (infraestrutura, atrás da interface RepositorioRanking)
```

Regras da separação:

- `dominio` não importa nada de `console`, `aplicacao` ou `ranking`.
- `aplicacao` importa `dominio` e usa `Random` como dependência, sem ler entrada nem escrever texto.
- `console` é o único que lê `Scanner` e imprime.
- `ranking` fica atrás da interface `RepositorioRanking`, então o console não conhece arquivo.

## Decisões pendentes que continuam abertas

- Pontuação inicial do difícil: 15 no código anterior, 45 na Fase 0 oficial. Esta refatoração preservou 15.
- Penalidade extra de pontos na colisão: a Fase 1 pede verificar perda de vida e de pontos. Aqui a colisão só tira vida, e o custo do movimento que levou até ela já foi descontado.

## O que foi simplificado de propósito

- Os três tipos de passageiro viraram uma classe `Passageiro` com nome e pontuação, sem herança.
- O ranking passou de JSON para linhas de texto no formato `nome;pontos`. O que o jogador vê continua igual.

## Justificativa dos princípios aplicados

**SRP (responsabilidade única).** Cada classe ficou com um motivo só para mudar: `Missao` guarda o estado do mapa, `SessaoPartida` decide o resultado de um turno, `ConsoleJogo` fala com o jogador, `RankingArquivo` grava em disco. Antes, o `JogoService` mudava por quatro motivos diferentes.

**OCP (aberto para extensão, fechado para modificação).** Um passageiro novo ou outro tipo de perigo entra como dado, sem alterar `SessaoPartida`. Trocar o ranking de arquivo para banco não exige mexer em regra nenhuma, só criar outra implementação de `RepositorioRanking`.

**DIP (inversão de dependência).** `ConsoleJogo` depende da interface `RepositorioRanking`, não de `RankingArquivo`. As regras dependem de `Random` recebido no construtor, e não de um sorteio criado lá dentro. Isso é o que permite testar sem arquivo e com sorteio fixo.

**ISP (segregação de interfaces).** `RepositorioRanking` tem só os três métodos que o jogo usa: `salvar`, `melhores` e `limpar`. Nada de interface com método que ninguém chama.

**GRASP, controlador.** `SessaoPartida` é o controlador do caso de uso "jogar uma partida". Ele recebe a ação já interpretada e devolve o resultado, sem saber que existe teclado.

**GRASP, criador.** `FabricaMissao` é quem cria a missão, os passageiros e os perigos, porque é ela que tem os dados para isso. O console não monta o mapa.

**GRASP, baixo acoplamento e alta coesão.** `dominio` não importa nada das outras camadas. O acoplamento entre console e regras passa por dois tipos simples, `Acao` e `Aviso`, então trocar o console por uma tela gráfica não muda a regra.
