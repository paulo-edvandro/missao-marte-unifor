# Fase 1, separação em domínio, aplicação e console

Implementa as issues #1 (MM-01) e #2 (MM-02). A análise do jogo anterior está em [docs/fase-01-analise.md](docs/fase-01-analise.md).

## Como compilar e jogar

Sem build automatizado nesta fase, de propósito. O projeto Gradle é a Fase 2.

```
javac -encoding UTF-8 -d build/classes $(find src -name '*.java')
java -cp build/classes missaomarte.Main
```

No PowerShell, a partir da pasta desta fase:

```powershell
$fontes = @(Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName)
New-Item -ItemType Directory -Force build/classes | Out-Null
javac -encoding UTF-8 -d build/classes $fontes
java -cp build/classes missaomarte.Main
```

Requer Java 17.

## Comandos do jogo

`w`, `a`, `s`, `d` movem a nave e custam 1 ponto. `c` embarca o passageiro que está na mesma posição. `q` abandona a partida.

## Estrutura

```
src/missaomarte/
  dominio/      Missao, Nave, Passageiro, Perigo, Dificuldade
  aplicacao/    SessaoPartida, Acao, Aviso, Situacao, FabricaMissao
  console/      ConsoleJogo, DesenhoMapa
  ranking/      RepositorioRanking, RankingArquivo, RegistroRanking
  Main.java
```

`dominio` e `aplicacao` não importam `console` nem `ranking`. Só o `Main` conhece todas as peças.
