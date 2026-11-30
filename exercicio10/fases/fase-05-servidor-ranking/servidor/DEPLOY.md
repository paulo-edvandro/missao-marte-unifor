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

No provedor, configure segredo externo, PORT, volume persistente em /dados, rota de saúde /api/saude e HTTPS no proxy do provedor. Não há provedor escolhido ou publicação realizada. Planos gratuitos podem usar disco efêmero (perder o banco), suspender a aplicação e causar partida a frio maior que o timeout do cliente. Faça backup consistente com o servidor parado; ddl-auto=update não substitui migrações ou backup. H2 local não é arquitetura para várias réplicas.

Swagger não foi instalado; não há rotas públicas de documentação para desativar. Não há limite de tentativas de login, revogação/renovação de JWT ou proteção antifraude. Não exponha este protótipo na Internet sem revisar esses limites, HTTPS, segredos e persistência.
