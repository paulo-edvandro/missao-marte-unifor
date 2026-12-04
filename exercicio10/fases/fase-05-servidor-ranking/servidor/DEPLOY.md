# Preparação do servidor para distribuição

Esta etapa prepara arquivos e instruções; não publica em nuvem nem altera firewall. Docker e aparelho real ainda precisam de verificação na matriz.

## Variáveis e inicialização

- `JAVA_HOME` e primeiro java do PATH: JDK 17.
- `MISSAOMARTE_DADOS`: diretório persistente (padrão ./dados).
- `MISSAOMARTE_JWT_SEGREDO`: segredo externo com pelo menos 32 bytes UTF-8. Nunca imprimir ou versionar. Ausente: chave aleatória temporária; tokens anteriores deixam de valer ao reiniciar.
- `MISSAOMARTE_ENDERECO`: 127.0.0.1 por padrão; 0.0.0.0 apenas quando explicitamente configurado para acesso externo.
- `PORT`: 8080 por padrão (também é possível usar SERVER_PORT do Spring).
- JAR: `build/libs/missao-marte-servidor.jar`; `java -jar ...`.
- `GET /api/saude` é público e retorna somente status ok. As demais operações, exceto cadastro/login POST, continuam protegidas.
- Encerramento gracioso: Spring aguarda até 20 segundos. Use Ctrl+C no terminal ou o sinal de parada do contêiner.

## A — Wi-Fi local

No PowerShell da pasta servidor:
```powershell
$env:MISSAOMARTE_ENDERECO = '0.0.0.0'
$env:PORT = '8080'
$env:MISSAOMARTE_DADOS = 'C:/dados-missao-marte'
.\gradlew.bat bootRun --console=plain
```

Defina o segredo com um gerenciador de segredos/ambiente antes de iniciar; não cole em comandos compartilhados. Consulte `ipconfig` e escolha o IPv4 da rede local. Outro aparelho usará `http://IP-DO-PC:8080`; 127.0.0.1 no celular aponta para o próprio celular. Emulador Android padrão usa 10.0.2.2 para chegar ao PC. Com USB e adb disponível, `adb reverse tcp:8080 tcp:8080` permite usar localhost no aparelho.

Se necessário, o responsável pela máquina deve revisar uma regra de firewall limitada à porta e ao perfil de rede **privada**. Nenhuma regra foi criada por esta execução. Não desative o firewall. Teste /api/saude no aparelho; isso verifica alcance da API, não demonstra integração do jogo. HTTP somente em rede de confiança e com credenciais fictícias. Resta testar dispositivo/cliente reais.

## B — Contêiner e provedor com HTTPS

```powershell
docker build -t missao-marte-servidor .
docker volume create marte-dados
docker run --rm --name marte-api -p 127.0.0.1:8080:8080 --env MISSAOMARTE_JWT_SEGREDO --mount source=marte-dados,target=/dados missao-marte-servidor
```

O Dockerfile compila/testa com JDK 17 em uma etapa e executa só o JAR com usuário sem privilégios na segunda. A escuta 0.0.0.0 é explícita dentro do contêiner; o exemplo publica a porta somente no loopback do host. O volume guarda o H2; não execute duas instâncias sobre o mesmo arquivo.

No provedor, configure segredo externo, PORT, volume persistente em /dados (ou banco PostgreSQL gerenciado), rota de saúde /api/saude e HTTPS no proxy do provedor. Planos gratuitos podem usar disco efêmero (perder o H2 local), suspender a aplicação e causar partida a frio (*cold start*). Faça backup consistente com o servidor parado; ddl-auto=update não substitui migrações ou backup. H2 local não é arquitetura para várias réplicas.

## C — Deploy no Render.com (Docker + PostgreSQL)

O repositório inclui o Blueprint `render.yaml` na raiz, configurado para construir a API via `Dockerfile` a partir de `exercicio10/fases/fase-05-servidor-ranking/servidor`. O `build.gradle` inclui tanto o driver H2 (desenvolvimento/testes locais) quanto `org.postgresql:postgresql`, e o Spring Boot detecta automaticamente o driver a partir da URL configurada.

### Passo a passo

1. **Crie o banco PostgreSQL** no painel do Render (**New → PostgreSQL**, plano *Free*) ou em outro provedor PostgreSQL compatível. Anote *Hostname*, *Port* (`5432`), *Database*, *Username* e *Password*.
2. **Crie o Web Service** no Render:
   - **Via Blueprint (recomendado):** **New → Blueprint**, conecte este repositório e confirme o `render.yaml` da raiz.
   - **Manual (Docker):** **New → Web Service**, defina:
     - **Root Directory:** `exercicio10/fases/fase-05-servidor-ranking/servidor`
     - **Runtime:** `Docker` (`Dockerfile` padrão da pasta)
     - **Instance Type:** `Free`
     - **Health Check Path:** `/api/saude`
3. **Configure as variáveis de ambiente obrigatórias** no Web Service:
   - `MISSAOMARTE_ENDERECO` = `0.0.0.0` (já definido no `Dockerfile` e no `render.yaml`)
   - `MISSAOMARTE_JWT_SEGREDO` = segredo aleatório com **pelo menos 32 bytes UTF-8** (o `render.yaml` usa `generateValue: true` para gerar automaticamente; se configurar manualmente, gere com gerenciador de segredos e nunca versione).
   - `SPRING_DATASOURCE_URL` = URL no formato **JDBC** do PostgreSQL, por exemplo:
     - Host interno do Render (mesma região): `jdbc:postgresql://<internal-host>:5432/<database>`
     - Host externo: `jdbc:postgresql://<external-host>:5432/<database>?sslmode=require`
     - *(Atenção: o Spring Boot exige o prefixo `jdbc:postgresql://`, e não `postgres://`.)*
   - `SPRING_DATASOURCE_USERNAME` = usuário do banco PostgreSQL
   - `SPRING_DATASOURCE_PASSWORD` = senha do banco PostgreSQL
   - *(Não é necessário definir `PORT`: o Render injeta `PORT` automaticamente e a API lê `server.port=${PORT:8080}`.)*
4. **Valide a publicação:**
   - Acesse `GET https://<seu-servico>.onrender.com/api/saude` e confirme HTTP `200` com `{"status":"ok"}`.
5. **Conecte o cliente (Desktop ou Android):**
   - Abra **Conta / Ranking → Servidor** e informe `https://<seu-servico>.onrender.com` (ou defina a variável `MISSAOMARTE_API_URL` antes de iniciar o jogo).
   - O cliente utiliza timeout de **60 segundos** para absorver o *cold start* do plano gratuito na primeira requisição após hibernação.

Swagger não foi instalado; não há rotas públicas de documentação para desativar. Não há limite de tentativas de login, revogação/renovação de JWT ou proteção antifraude. Não exponha este protótipo na Internet sem revisar esses limites, HTTPS, segredos e persistência.
