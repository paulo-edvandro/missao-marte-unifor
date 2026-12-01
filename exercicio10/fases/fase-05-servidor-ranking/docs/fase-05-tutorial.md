Atualizacao em 30/11/2026: o cliente real da Fase 4 foi localizado e evoluido em [cliente/](../cliente/README.md). Consulte o [registro atual de integracao](validacao-integracao-2026-11-30.md). As secoes abaixo preservam o estado historico de 28/11/2026; nao representam a disponibilidade atual das branches. Revisao humana continua pendente.

---

# Tutorial da Fase 5 — implementação real

## Arquitetura existente

```mermaid
flowchart LR
  HTTP[Requisição HTTP] --> SEG[Spring Security: JWT]
  SEG --> C[Controller e DTO validado]
  C --> S[Service: caso de uso]
  S --> R[Repository Spring Data]
  R --> H[(H2)]
  S --> D[DTO de resposta]
```

Não existe cliente libGDX integrado neste repositório. O diagrama representa o servidor; o cliente futuro usará HTTP, sem importar suas entidades. O servidor também não importa o jogo ou libGDX.

## Inicialização

Wrapper → Gradle → tarefa bootRun → ServidorApplication.main → SpringApplication.run → contexto Spring → beans, JPA/H2 e servidor HTTP Tomcat. Gradle organiza compilação, dependências, testes e empacotamento. Spring Boot configura e inicia componentes da aplicação. H2 armazena os dados; não recebe diretamente as requisições HTTP.

## Divisão do código

Controllers adaptam HTTP para chamadas de serviço; DTOs definem entradas/saídas e validação. Services coordenam persistência e transações. Repositories descrevem acesso ao banco; Spring Data fornece implementação. Entidades mapeiam tabelas, nunca são devolvidas pela API. Essa separação reduz o acoplamento do contrato HTTP ao esquema, mas os serviços e entidades usam Spring/JPA: não se afirma domínio puro ou arquitetura hexagonal completa. Injeção por construtor explicita dependências; Clock injetado permite controlar o tempo nos testes.

Cadastro: Credenciais → UsuarioService → BCrypt → UsuarioRepository.saveAndFlush → constraint única de nome normalizado → UsuarioResposta. Locale.ROOT evita dependência do idioma da máquina. A constraint resolve também concorrência; consulta prévia sozinha não resolveria. O conflito vira 409 sem SQL.

Login: AuthService consulta o nome e compara BCrypt. Quando não encontra, compara com hash falso para reduzir diferenças de trabalho; não garante tempo constante. JWT HS256 contém id no sub e vence em duas horas. Decoder aceita explicitamente HS256, valida emissor, expiração e id. O filtro autentica antes do controller. Senha não entra no token. Sem sessão/cookie: token Bearer é enviado explicitamente; por isso CSRF está desativado neste contrato. Se autenticação por cookie for adicionada, revisar essa decisão.

PartidaService obtém o usuário pelo sub autenticado, determina data pelo Clock e grava. Campos extras do cliente são ignorados: usuario/id/dataHora não dão autoridade. Histórico filtra por dono no banco e pagina, ordenando data/id decrescentes.

Ranking usa NOT EXISTS: uma vitória positiva é candidata somente se não existe outra melhor do mesmo jogador. Melhor significa pontos maiores, duração menor, data anterior e id menor. A consulta ordena os candidatos pelos mesmos critérios e limita a dez. MAX(pontuacao) isolado perderia duração/data e não selecionaria corretamente a partida. Não há ranking separado por dificuldade.

## Erros e segurança

ErrosApi produz ProblemDetail com mensagens seguras e campos inválidos sem os valores recebidos. Configuração de segurança produz 401/403 compatíveis antes do controller. Publicidade restrita a POST cadastro/login e GET saúde; dispatch de erro interno preserva respostas, sem liberar GET /error diretamente. DTOs com senha/token ocultam esses valores em toString. Não há logging de corpos ou tokens.

## Banco e testes

Desenvolvimento usa arquivo configurável; perfil test usa H2 em memória, limpeza entre métodos e Clock fixo. Testes MockMvc passam pelos filtros/controllers/services/repositories reais, sem abrir porta. O smoke abre HTTP real, usa outro banco temporário e reinicia para verificar persistência. Constraint e cadastros concorrentes têm testes próprios. A versão efetiva de Jupiter e o conflito com JUnit 5 estão em validacao-servidor.md.

## Decisões e limites

Nomes ASCII, paginação zero, tamanho padrão dez e desempate final por id são decisões explícitas do contrato. ddl-auto=update atende o exercício, mas não substitui migrações, backup nem ambiente de produção. H2 em arquivo serve a uma instância. Pontuação é declarada pelo cliente: faixa válida não é antifraude. Sem refresh/revogação, rate limiting ou idempotência. HTTPS depende de infraestrutura futura. Docker, celular e integração ainda exigem evidência própria.

Problemas reais encontrados: propriedade antiga de enum incompatível com Jackson 3, corrigida para datatype.enum.fail-on-numbers-for-enums; JUnit 5 incompatível com SpringExtension da versão exigida; sub numérico fora do limite de Long corrigido para 401. Ver comandos e resultados em validacao-servidor.md.
