# Missão Marte — relatório final

**Equipe:** Lucas, Emerson e Paulo

**Curso:** Projeto e Arquitetura de Sistemas — Unifor

**Data do registro:** 03/12/2026

**Repositório:** <https://github.com/paulo-edvandro/missao-marte-unifor>

**Project/Kanban:** <https://github.com/users/paulo-edvandro/projects/4>

## 1. Objetivo e evolução

O projeto evoluiu um jogo de missão espacial em Java por sete fases preservadas no repositório: refatoração de regras, build Gradle e testes, cliente libGDX, interface gráfica, API de ranking e integração, Android e uma melhoria livre. A versão atual está em `exercicio10/fases/fase-07-evolucao-livre/`. O jogador controla uma nave, resgata passageiros e evita perigos; pode jogar como convidado ou usar conta para enviar resultados e consultar histórico e ranking. A Fase 7 introduziu pressão progressiva: os perigos passam de um para dois passos por turno no oitavo turno e para três no décimo sexto, com teto de três.

## 2. Arquitetura e decisões

O cliente separa `dominio` (nave, missão, passageiros, perigos e ritmo), `aplicacao` (sessão, pontuação e fluxo), `ranking` (contrato de armazenamento), `gdx` (telas e controles) e `infra/online` (HTTP e JSON). Os módulos `desktop` e `android` apenas inicializam o mesmo `core`; não duplicam regras. A API Spring Boot reside em outro projeto Gradle na Fase 5, com controladores, serviços, repositórios JPA e H2 em arquivo. A conexão é HTTP/JSON e não é necessária para o modo convidado.

O fluxo principal é `DesktopLauncher` ou `AndroidLauncher` → `MissaoMarteGame` → `TelaPartida` → `SessaoPartida` → `Missao`. Para a conta, `TelaConta` → `ContaOnline` → `ServicoOnline` → `ApiHttp` → API. A resposta de rede volta à thread do libGDX antes de alterar a interface. A partida fica associada à conta presente ao iniciar; uma partida de convidado não vira online após login. Essa separação preserva a execução offline e permite testar regras sem abrir janela.

Há dois exemplos concretos de inversão de dependência. `SessaoPartida` recebe a interface `RitmoDosPerigos`; `RitmoProgressivo` implementa `passos(int turno)`, somando um nível a cada oito turnos e limitando a três. Assim, a regra pode ser substituída em teste sem editar a sessão. `ContaOnline` depende de `ServicoOnline`, enquanto `ApiHttp` implementa a comunicação real. O domínio não importa classes `com.badlogic.gdx` ou `android`. `Relogio` injetado e `Random` controlado permitem testes determinísticos de tempo e movimento. O cliente usa tratamento explícito de falhas de rede, evitando repetir automaticamente POST de resultado quando uma resposta se perde, pois a API não tem chave de idempotência.

## 3. API, configuração e execução

A API oferece `POST /api/usuarios`, `POST /api/auth/login`, `POST /api/partidas`, `GET /api/partidas/minhas`, `GET /api/ranking` e `GET /api/saude`. Partidas, histórico e ranking exigem JWT. O contrato e exemplos de requisição ficam em `fase-05-servidor-ranking/docs/contrato-api.md` e `servidor/requests.http`.

O servidor usa JDK 17 e inicia com `gradlew bootRun`; o cliente desktop com `gradlew :desktop:run` na Fase 7. O APK de debug é gerado por `:android:assembleDebug` com SDK 35. Por padrão, o desktop usa `http://127.0.0.1:8080` e o emulador `http://10.0.2.2:8080`; o endereço pode ser alterado na tela Conta / Ranking. Para manter dados e sessões após reinício, configurar diretório persistente `MISSAOMARTE_DADOS` e segredo externo estável `MISSAOMARTE_JWT_SEGREDO` (ao menos 32 bytes UTF-8). `DEPLOY.md` explica porta, rede local, HTTPS e limites de publicação.

## 4. Testes e evidências

A suíte do `core` cobre regras, sessão, telas, toque/layout e cliente online simulado. O servidor tem testes Spring Boot/JUnit e um smoke HTTP que cadastra, autentica, grava partida, consulta histórico/ranking e reinicia a API para conferir a persistência. `ServidorRealTest` do cliente é opcional e só roda com `MISSAOMARTE_TEST_API`; um teste ignorado na execução padrão não prova integração real. O histórico da MM-12 documenta build do APK, instalação e uso em emulador Android com API real na Fase 6. A MM-15 repete build/testes da Fase 7 em Windows e em GitHub Actions Ubuntu; os resultados datados e links estão em `docs/fechamento-mm15.md`.

## 5. Dificuldades, limites e próximos passos

A Fase 7 foi mesclada em 03/12, após a meta original de concluir funcionalidades em 29/11; as datas do plano não foram retroativamente tratadas como cumpridas. Na estabilização foi encontrada e corrigida uma divergência entre planejamento e implementação: a tentativa de embarcar sem passageiro incrementava turno. O teste de regressão cobre esse caso. O cliente e o servidor usam builds independentes, o que exige instruções claras para duas pastas e duas portas de execução. O ambiente local deste relatório não tem Android SDK/`adb`; build e abertura da Fase 7 em emulador dependem da execução do CI. Não houve prova de execução em celular físico, partida Android completa, teste de carga ou publicação em nuvem. O servidor aceita pontuação declarada pelo cliente, não oferece antifraude nem deduplicação global de resultados; H2 em arquivo é adequado ao protótipo, não a múltiplas réplicas. Melhorias futuras: idempotência na API, migrações/backup, HTTPS em hospedagem e teste visual em aparelho.

## 6. Participação registrada

Lucas conduziu as fases de arquitetura e regras (issues #1–3) e a melhoria da Fase 7 (#13–14). Emerson conduziu cliente libGDX, interface e Android (#4–6 e #10–11). Paulo conduziu a API e integração (#7–9), validação Android (#12) e coordenação do fechamento (#15). Essa distribuição vem das issues e PRs do repositório; não presume participação na apresentação oral. O desenvolvimento foi realizado com assistência de IA e os PRs foram mesclados pela equipe para `develop`. O repositório preserva as sete fases para comparar a evolução.
