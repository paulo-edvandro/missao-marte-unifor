Atualizacao de 30/11/2026: esta branch inclui as fases da equipe e a [integracao desktop da Fase 5](exercicio10/fases/fase-05-servidor-ranking/cliente/README.md). Consulte as [evidencias atuais e pendencias](exercicio10/fases/fase-05-servidor-ranking/docs/validacao-integracao-2026-11-30.md). O texto da preparacao abaixo conserva o contexto historico e nao descreve mais o inventario atual.

---

# Missão Marte — Evolução Arquitetural

Repositório acadêmico da equipe **Lucas, Emerson e Paulo**. O jogo Java de console será evoluído por fases, até cliente gráfico, Android e servidor independente. A preparação documental foi publicada em `main`. Na branch `feat/servidor-base`, está implementado o [servidor independente da Fase 5](exercicio10/fases/fase-05-servidor-ranking/servidor/README.md). As demais fases e o cliente ainda não foram implementados neste repositório.

## Documentos

- [Origem e contribuições](docs/origem-e-contribuicoes.md): repositórios, commits, caminhos consultados e autoria histórica.
- [Decisões](docs/decisoes.md): requisitos, comportamento observado, propostas e dúvidas abertas.
- [Validação](docs/validacao.md): evidências informadas pelo aluno e verificações desta etapa.
- [Plano de trabalho](docs/plano-de-trabalho.md): responsabilidades, estrutura futura e checkpoints.

## Ambiente

O trabalho exige **JDK 17**. Em 16/11/2026, neste terminal, `JAVA_HOME`, `java -version` e `javac -version` indicaram Temurin 17.0.21. A máquina também tem Java 25; cada terminal e build futuro precisará confirmar a JVM efetiva. A verificação do novo build do servidor está no README da pasta `servidor/`.

## Fontes e responsabilidades

A entrega anterior está em `../anterior/` apenas no workspace local. A [fonte oficial](https://github.com/marcelobezerra-dotcom/T200-ProjArqSist/tree/d16cdaad47f0a5aad6a133fea2444bd91417801d/missaoMarteUnifor/projetoExtensaoFinal) foi consultada como referência. A base da Fase 0 e as regras divergentes aguardam decisão em [decisoes.md](docs/decisoes.md).

**Lucas** conduz arquitetura, regras do jogo, Gradle e regra da melhoria final. **Emerson** conduz libGDX, interface e Android. **Paulo** conduz servidor Spring Boot e integração, participa das decisões arquiteturais e coordena esta preparação. Autoria da entrega anterior e trabalho novo são registrados separadamente.

O servidor da Fase 5 contém cadastro, JWT, partidas, histórico e ranking, com testes e documentação próprios. Integração libGDX depende da base da equipe; não está concluída. As outras fases terão instruções e evidências próprias quando forem realizadas. Consulte o [guia de estudo de Paulo](exercicio10/fases/fase-05-servidor-ranking/docs/guia-estudo-paulo.md).
