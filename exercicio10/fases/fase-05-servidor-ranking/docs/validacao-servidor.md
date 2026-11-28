# Validação do servidor — 28/11/2026

## Ambiente e fontes consultadas

Windows 11/PowerShell 5, Java e javac Temurin 17.0.21. JAVA_HOME definido no processo para `C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot`, bin primeiro no PATH. Gradle 9.8.2 com Launcher e Daemon JVM 17.0.21. Spring Boot 4.1.2. Branch feat/servidor-base; base b763e7fc089a5ecaffad183ae1f51cc3fc65300f; origin https://github.com/paulo-edvandro/missao-marte-unifor.git.

Fonte de requisitos: [T200-ProjArqSist no commit d16cdaad47f0a5aad6a133fea2444bd91417801d](https://github.com/marcelobezerra-dotcom/T200-ProjArqSist/tree/d16cdaad47f0a5aad6a133fea2444bd91417801d/missaoMarteUnifor/projetoExtensaoFinal). Lidos ENUNCIADO_AVA.md, README da Fase 5, exercicio10/fases/fase-05-servidor-ranking/docs/fase-05-enunciado.md (blob 11dd4ef58c590cf057b2ab01cf7ad21db19f40c2) e fase-06-android/docs/fase-06-enunciado.md (blob 50c5b3b08acb5fa901508d6a9f5e4a4338f8ed1e). Mesmo commit da preparação, sem mudança de requisito observada. A implementação pronta do professor não foi consultada nem copiada para gerar este servidor. Issues #7/#8/#9/#12/#15 consultadas somente para leitura; nenhuma alterada.

Versões verificadas em [release Boot 4.1.2](https://github.com/spring-projects/spring-boot/releases/tag/v4.1.2), [release Gradle 9.8.2](https://docs.gradle.org/9.8.2/release-notes.html) e [requisitos da linha Boot 4.1](https://docs.spring.io/spring-boot/4.1/system-requirements.html). Esta última página acompanha a linha e já mostrava 4.1.3; não é prova isolada da versão 4.1.2. O build executado usa 4.1.2. Configuração JWT consultada na [documentação Spring Security](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).

Wrapper completo: gradlew, gradlew.bat, properties e JAR. SHA256 JAR `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`; ZIP `21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`, conferidos com [checksums oficiais](https://gradle.org/release-checksums/). Properties fixa URL/hash; .gitattributes preserva LF no script Unix.

## Comandos e resultados efetivos

Comandos na pasta servidor, com Java 17 configurado. Execução pelo agente nesta tarefa, salvo os testes históricos explicitamente atribuídos ao aluno.

| Comando | Resultado |
| --- | --- |
| `java --version`, `javac --version` | 17.0.21 |
| `gradlew.bat --version` | 9.8.2, JVM 17.0.21 |
| `gradlew.bat test --tests '*CadastroTest' --tests '*AutenticacaoTest' --tests '*ServidorApplicationTest' --console=plain` | Após correção Jackson: 29 testes, zero falhas |
| `gradlew.bat test --tests '*PartidasTest' --tests '*RankingTest' --console=plain` | 37 testes, zero falhas |
| `gradlew.bat clean build --console=plain` com override JUnit 5.14.5 | Falhou: 5 erros de inicialização, NoSuchMethodError em SpringExtension |
| `gradlew.bat clean build --console=plain` com dependências gerenciadas, após revisão | BUILD SUCCESSFUL; 69 testes, zero falhas/erros/ignorados; 8 tarefas executadas |
| `gradlew.bat dependencyInsight --dependency junit-jupiter-api --configuration testRuntimeClasspath --console=plain` | Jupiter API/engine/BOM 6.0.3; build successful |
| `docker version` | Cliente 29.1.3 encontrado; acesso ao config negado no sandbox e pipe docker_engine ausente. Build/run Docker não executados |
| `git diff --check` | Sem erros nas alterações rastreadas; staging final revisado separadamente |
| `git check-ignore -v` com dados/build/.env/.env.example/Wrapper | Dados/build/.env ignorados; exemplo e JAR explicitamente permitidos |
| SHA256 de anterior/ (exceto .git) antes/depois e git status | Hashes iguais; status sem alterações |

Relatórios finais locais: servidor/build/reports/tests/test/index.html e build/test-results/test/TEST-*.xml, ignorados pelo Git. Contagem extraída dos XML: CadastroTest 24, AutenticacaoTest 7, PartidasTest 32, RankingTest 5, ServidorApplicationTest 1. Os 69 incluem três casos adicionados na revisão: cadastros simultâneos (201/409), sub fora do intervalo Long (401) e token sem assinatura (401).

## Conflito explícito: pedido de JUnit 5

O BOM do Boot 4.1.2 gerencia Jupiter 6.0.3. Foi tentado `ext['junit-jupiter.version']='5.14.5'`, release consultada em [JUnit](https://docs.junit.org/5.14.5/release-notes.html). A execução falhou em todas as classes, antes dos métodos, porque SpringExtension chamou `ExtensionContext.Store.computeIfAbsent(Object, Function, Class)`, inexistente nessa API carregada. O override foi removido; Boot 4.1.2 e Java 17 foram preservados. Testes usam a API Jupiter, mas **não são apresentados como JUnit 5**. Confirmação acadêmica dessa divergência permanece pendente; não há aprovação do professor registrada. Não se reduziu a versão do Spring para mascarar o conflito.

## Falhas encontradas e revisão

- Jackson 3: a configuração antiga FAIL_ON_NUMBERS_FOR_ENUMS em deserialization impedia o contexto. Inspeção do JAR e documentação da migração identificaram EnumFeature; passou a `spring.jackson.datatype.enum.fail-on-numbers-for-enums=true`. Testes garantem enum numérico inválido e rejeição de coerções de números.
- JWT: sub com 19 dígitos podia exceder Long apesar da regex. Decoder passou a validar também conversão/range; teste exige 401.
- Scripts PowerShell bloqueados pela política local: execução em processo filho com `-ExecutionPolicy Bypass`, sem alteração global.
- Smoke com timeout 2s falhou no login após cadastro/conflito. Aumentado para 30s para este ambiente; isso não prova desempenho nem latência adequada em celular.
- Smoke exigia campos para enum inválido, mas desserialização falha antes de Bean Validation. Cenário corrigido para enum válido com campos ausentes; a API não foi afrouxada.
- Revisão crítica feita pelo próprio agente: conferidos dono pelo JWT, constraint no banco, concorrência, limites/nulos, desempates nas duas camadas, hashes/senhas fora dos DTOs, toString seguro, proteção padrão e ausência de imports do cliente. Não houve revisor externo.

## Limites e origem dos testes

Os quatro programas JogoServiceTest, ArquivoRankingRepositoryTest, MapaRendererTest e SolidPauloTest da entrega anterior foram executados **pelo aluno**, com sucesso informado por ele; possuem main e não são JUnit. Não foram executados novamente pelo agente nem entram nos 69 testes do servidor.

Não verificados: cliente libGDX, Android/aparelho, publicação HTTPS/nuvem, Docker build/run, outra máquina, revisão humana, encerramento gracioso sob carga, desempenho ou antifraude. Os testes usam memória e o smoke usa diretório temporário próprio, sem tocar no banco de desenvolvimento existente. Warnings de API de teste depreciada e CDS da JVM ocorreram sem falhas; não são tratados como testes adicionais.
## Smoke HTTP real concluído

Executado: `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\smoke.ps1`, com JAVA_HOME 17 e DEBUG vazio. Resultado final: **SMOKE OK**, exit code 0. GET saúde 200; ranking sem token 401; cadastro 201; duplicata 409; login 200; partida 201; histórico 200 com um registro; ranking 200 com 80 pontos; campos ausentes 400 com ProblemDetail. Após parar e reiniciar sobre o mesmo arquivo: login 200 e histórico ainda com um registro.

Diretório isolado desta execução: `%TEMP%/marte-smoke-9099c43888154f12ba5757dc84d0e17e`. Arquivo banco.mv.db confirmado. Os processos criados pelo script foram encerrados em finally; nenhum processo preexistente foi encerrado. Logs comparados em memória com senha fictícia/tokens usados: nenhum desses valores encontrado. Banco/logs temporários não entram no repositório. A porta é livre e escolhida pelo script; escuta explicitamente 127.0.0.1. Os defaults 127.0.0.1:8080 estão em application.properties; o smoke usa override para não disputar uma porta ocupada. Parada com Stop-Process não prova graceful shutdown sob carga.