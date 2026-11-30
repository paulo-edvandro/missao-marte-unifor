# Contrato da API — parte de Paulo

Base local: `http://127.0.0.1:8080`. JSON UTF-8. Datas do servidor em UTC ISO-8601 (sufixo Z). Identidades, proprietário e datas são definidos pelo servidor. Versão inicial do contrato em 28/11/2026; implementação/testes estão na matriz de evidências.

## Rotas

| Método/rota | Acesso | Entrada | Sucesso |
| --- | --- | --- | --- |
| POST /api/usuarios | público | nome, senha | 201: id, nome |
| POST /api/auth/login | público | nome, senha | 200: token, tipo, expiraEm |
| POST /api/partidas | Bearer | dificuldade, resultado, pontuacao, duracaoSegundos, movimentos | 201: partida |
| GET /api/partidas/minhas?pagina=0&tamanho=10 | Bearer | pagina e tamanho | 200: página |
| GET /api/ranking | Bearer | nenhum | 200: lista Top 10 |
| GET /api/saude | público | nenhum | 200: {"status":"ok"} |

Cabeçalho protegido: `Authorization: Bearer <token>`. A saúde confirma processo HTTP ativo; não é uma prova de disponibilidade de todos os serviços externos ou de execução do cliente.

## Cadastro e login

Exemplo fictício de corpo: `{"nome":"JogadorExemplo","senha":"senha-ficticia-123"}`.
Cadastro: `{"id":1,"nome":"JogadorExemplo"}`.
Login: `{"token":"<JWT>","tipo":"Bearer","expiraEm":"2026-11-28T14:00:00Z"}`.
O token vence em duas horas. Nomes aceitam apenas ASCII A–Z/a–z/0–9/_/-, 3–20 caracteres. Normalização com Locale.ROOT; nome de exibição preservado. Senha não branca, mínimo de 8 pontos de código Unicode e máximo de 72 bytes UTF-8. A validação vale também no login. Nome duplicado em outra caixa: 409. Credenciais bem formadas mas incorretas: 401, mesma resposta para ausente e senha incorreta.

## Partida e histórico

Corpo:
```json
{"dificuldade":"MEDIO","resultado":"VITORIA","pontuacao":80,"duracaoSegundos":45,"movimentos":20}
```
Resposta:
```json
{"id":1,"dificuldade":"MEDIO","resultado":"VITORIA","pontuacao":80,"duracaoSegundos":45,"movimentos":20,"dataHora":"2026-11-28T12:00:00Z"}
```

Dificuldade: FACIL, MEDIO, DIFICIL. Resultado: VITORIA, DERROTA; abandono não é enviado. Campos numéricos inteiros JSON: pontuacao [-100000,100000], duracaoSegundos [0,86400], movimentos [0,100000]. Ausente/null, enum numérico/desconhecido, fração ou string em número: 400. Campos desconhecidos são ignorados, inclusive usuario, id e dataHora; não mudam o dono nem a data.

Histórico: `{"conteudo":[<partida>],"pagina":0,"tamanho":10,"totalElementos":1,"totalPaginas":1}`.
Página começa em zero; tamanho 1–50 (padrão 10); inválidos retornam 400. Página além do final retorna lista vazia. Ordem dataHora decrescente, id decrescente no empate. Apenas o dono do JWT pode ler suas partidas; não há parâmetro para escolher outro usuário.

## Ranking

Resposta é um array de `{"usuarioId":1,"nome":"JogadorExemplo","pontuacao":80,"duracaoSegundos":45,"dataHora":"2026-11-28T12:00:00Z"}`.
Uma linha por jogador, melhor VITORIA com pontuacao > 0. Maior pontuação, menor duração, data mais antiga, id da partida crescente como desempate final estável. Essa ordem seleciona a melhor partida de cada jogador e ordena os jogadores. Máximo 10, sem divisão por dificuldade. Vazio: `[]`.

## Erros

Content-Type: `application/problem+json`, formato RFC 9457:
```json
{"type":"about:blank","title":"Bad Request","status":400,"detail":"Campos invalidos.","campos":{"nome":"deve ter 3 a 20 letras ASCII, numeros, _ ou -"}}
```
`instance` pode indicar o caminho. `campos` existe em erros de validação de DTO, sem valores rejeitados. JSON malformado ou tipo inválido: 400 com detalhe seguro. Sem token/token inválido/expirado: 401 e WWW-Authenticate Bearer; autorização insuficiente: 403. Nome duplicado: 409. Erros internos: 500 sem stacktrace/SQL. Método ou media type não suportado: 405/415. Login e cadastro públicos somente por POST; saúde somente por GET. Dispatcher de erro interno é permitido para preservar o status; GET /error direto permanece protegido.

## Limites

Sem antifraude: pontuação declarada pelo cliente. Sem rate limiting, revogação, refresh token, idempotência de POST ou HTTPS embutido. Repetir POST pode criar outra partida. O cliente deve impedir envios simultâneos e informar falhas. HTTP direto não comprova integração libGDX. Segredos e tokens nunca entram no material de demonstração.
