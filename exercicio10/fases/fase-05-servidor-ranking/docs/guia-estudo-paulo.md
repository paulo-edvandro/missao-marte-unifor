# Guia de estudo de Paulo

Este material foi produzido com assistência de IA. Implementação disponível não significa que Paulo já a escreveu pessoalmente, revisou ou domina. Use pequenos checkpoints e explique com suas palavras.

## 1. Rodar e observar

Comece pelo README do servidor: confirme java --version, execute gradlew clean build e scripts/smoke.ps1. Depois bootRun e GET /api/saude. Compare teste MockMvc (sem porta) com processo HTTP real. Leia os resultados reais em validacao-servidor.md.

## 2. Ordem de leitura

No servidor: build.gradle → ServidorApplication → application.properties → config/SegurancaConfig → usuario/Credenciais, UsuarioController, UsuarioService, Usuario, UsuarioRepository e UsuarioResposta → auth/AuthController, AuthService, LoginResposta → partida/NovaPartida, PartidaController, PartidaService e PartidaRepository → ranking/RankingService e RankingController → erro/ErrosApi. Depois leia ApiTestBase, CadastroTest, AutenticacaoTest, PartidasTest e RankingTest em src/test/java.

## 3. Siga um cadastro

POST /api/usuarios passa pela regra pública do filtro. Jackson cria Credenciais; Bean Validation valida nome e senha. Controller chama o serviço. O serviço calcula BCrypt, cria Usuario com nome normalizado e instante do Clock, grava com saveAndFlush e retorna DTO id/nome. A constraint impede duplicata mesmo entre duas requisições simultâneas. Pergunte em cada arquivo: o que entra, o que sai e quem decide?

## 4. Login e chamada protegida

BCrypt verifica uma senha sem recuperá-la do hash. JWT assinado permite verificar integridade; não criptografa o payload. AuthService emite sub=id e expiração; SegurancaConfig verifica assinatura HS256, emissor, tempo e id. O controller de partidas usa o JWT autenticado, não o usuario do corpo. Compare token ausente, expirado e login errado nos testes. O segredo nunca deve aparecer em apresentação.

## 5. Persistência e ranking

Desenhe Usuario 1 → N Partida. Explique por que DTO evita expor hash/relacionamentos. No histórico, encontre o filtro do dono e a ordenação. No ranking, invente três partidas: 80 pontos/50s, 80/40s e 70/20s. A segunda vence. Acrescente empate em duração: a data anterior vence; empate completo: menor id. Leia RankingTest para seleção por usuário e ordem entre usuários.

## 6. Cliente

Ainda não existe base da equipe para integrar. Estude integracao-cliente.md e o contrato. HTTP direto não prova funcionamento do jogo. Você deverá explicar a porta assíncrona, adaptador gdx, callbacks na thread de UI, modo convidado e descarte da sessão em 401 antes de implementar na base real.

## 7. Exercícios pequenos

- Prever: pontuação ausente vira zero? Não: Integer + @NotNull devolve 400. Teste PartidasTest.
- Prever: enviar usuarioId de outra conta troca o dono? Não: a identidade vem do JWT. Localize a conversão do sub.
- Modificar em branch de estudo: tamanho padrão do histórico de 10 para 5. Atualize somente contrato/default e teste correspondente; não mude máximo 50. Explique a diferença entre padrão e limite.
- Depurar: registre dois nomes com caixas diferentes. Coloque breakpoint no saveAndFlush e no tratamento do conflito, sem imprimir senha. Mostre por que a constraint é necessária.
- Prever: reiniciar sem segredo externo mantém tokens? Não: a chave temporária muda; contas/partidas continuam no arquivo.

## 8. Perguntas de apresentação e respostas comentadas

1. Quem inicia o HTTP? Spring Boot cria o contexto e configura Tomcat ao executar ServidorApplication; Gradle apenas organiza a execução.
2. Por que Controller, Service e Repository? Adaptar protocolo, coordenar caso de uso e acessar dados são responsabilidades distintas. Mostre UsuarioController/Service/Repository.
3. Por que não retornar Usuario? Ele contém hash e mapeamentos internos. UsuarioResposta expõe somente id/nome.
4. Como prova isolamento? PartidaRepository filtra usuarioId e PartidasTest usa dois usuários.
5. Como prova concorrência? CadastroTest inicia duas requisições e exige 201/409, além de testar a constraint diretamente.
6. Por que JWT não impede fraude de pontuação? Autentica a conta; não prova os eventos do jogo. Consulte limites do contrato.
7. Servidor completo significa MM-09 concluída? Não: faltam cliente real, callbacks, telas e testes integrados.
8. O que ainda não foi verificado? Consulte a matriz, especialmente Docker, aparelho, revisão humana e outro ambiente.

Checkpoint sugerido: explicar cadastro e demonstrar um 409 sem ler este guia. Só então avançar para login/ranking. Não há registro de que esse aprendizado já ocorreu.
