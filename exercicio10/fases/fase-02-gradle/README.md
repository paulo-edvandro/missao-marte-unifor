# Fase 2, Gradle Wrapper e JUnit 5

Implementa a issue #3 (MM-03). O código é o mesmo da Fase 1, sem mudança de comportamento, agora com build reproduzível e testes automatizados.

## Requisitos

Java 17. O Gradle vem pelo Wrapper, não precisa instalar.

## Comandos

```
./gradlew test        # roda os testes
./gradlew build       # compila e empacota
./gradlew run         # abre o jogo no console
```

No Windows: `gradlew.bat test`.

## Testes

16 casos em JUnit 5:

- `NaveTest`: posição inicial, limite do mapa e perda de vida.
- `MissaoTest`: passageiro na posição, capacidade, entrega e posição livre.
- `SessaoPartidaTest`: custo do movimento, pontos do embarque, vitória, abandono e comando inválido.
- `RankingArquivoTest`: ordem do ranking, limite e limpeza.

## Estrutura

```
src/main/java/missaomarte/   mesmo código da Fase 1
src/test/java/missaomarte/   testes JUnit 5
gradle/wrapper/              Wrapper versionado (Gradle 9.8.2)
```
