# Cliente desktop da Fase 5 — integração da equipe

Evolução da Fase 4 de Emerson, preservada em `../../fase-04-interface-grafica/`. Origem: `6c09e691202fc2c48fb52f4485875c5239b2bcd2`, reunida com o servidor pelo histórico de `5ea03743921ef1c5ddc4433882e6e8b760ec2979`. A integração de Paulo adiciona conta, comunicação assíncrona e conexão do ranking local. Não usa o cliente pronto do professor. `ASSETS.md` conserva o crédito e a descrição dos recursos procedurais originais.

## Executar no PowerShell

Em dois terminais, partindo da raiz de `entrega/`:

```powershell
# Em ambos os terminais
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:DEBUG = ''
java --version
```

```powershell
# Terminal 1: servidor independente, H2 em arquivo por padrão
cd exercicio10/fases/fase-05-servidor-ranking/servidor
.\gradlew.bat bootRun --console=plain
```

```powershell
# Terminal 2: cliente gráfico
cd exercicio10/fases/fase-05-servidor-ranking/cliente
$env:MISSAOMARTE_API_URL = 'http://127.0.0.1:8080'
.\gradlew.bat :desktop:run --console=plain
```

A URL padrão é `http://127.0.0.1:8080`; configure HTTPS para um servidor externo. Sem servidor, o jogo continua disponível. O cliente não inicia o Spring Boot.

## Controles

- Menu: `1/2/3` escolhem dificuldade; `Enter` inicia; `F1` abre conta/resultados.
- Conta: `L` login, `C` cadastro; `Tab` troca nome/senha, `Enter` envia, `F1` sai do formulário. Senha mascarada e apagada após envio/saída. Nome: 3–20 caracteres ASCII (letras, números, `_`, `-`); senha: mínimo 8 caracteres, máximo 72 bytes UTF-8.
- Conta: `H` histórico, `R` ranking global, `O` ranking local, `S` sai da conta, `T` repete a consulta, setas paginam histórico, `Esc` volta ao jogo. Consultas online exigem login.
- Partida: controles originais `WASD`/setas, `C`/espaço/Enter para embarcar, `Q`/Esc para abandonar. Retorno à base entrega passageiros.
- Fim: `Enter` reinicia, `Esc` menu, `F1` consulta resultados. O estado do envio aparece no relatório final.

O ranking local usa o componente da equipe e grava vitórias positivas em `ranking-local.txt`, no diretório de execução, ignorado pelo Git. Falhas de leitura/escrita são informadas e não interrompem o jogo.

## Caminho do código

`DesktopLauncher` → `MissaoMarteGame` → telas originais e `TelaConta` → `ContaOnline` → porta `ServicoOnline` → `ApiHttp` → `TransporteGdx` → API.

- Domínio e aplicação original permanecem iguais à Fase 4. `aplicacao/online` contém estado de conta/envio e tipos Java, sem HTTP/libGDX.
- `infra/online` traduz a porta para HTTP/JSON. `JsonWriter` escapa os campos; `JsonReader` valida a estrutura esperada. Timeout de 8 segundos, sem redirects, sem logs de credenciais/token/corpos.
- `ContaOnline` recebe um executor. No jogo, ele usa `Gdx.app.postRunnable`: respostas HTTP só modificam o estado visual na thread libGDX. Testes controlam essa fila sem janela.
- O token fica apenas em memória, oculto no `toString`. Resposta 401 de operação protegida remove a sessão; login inválido mostra erro de credenciais.
- A partida fica ligada à conta de seu início. Convidados não enviam resultados, e autenticar depois não transfere uma partida de convidado para a conta.
- Vitória e derrota enviam uma vez; abandono não envia. Eventos repetidos não repetem POST nem ranking local. Trocar de tela não reinicia o envio.

## Falhas e duplicatas

Consultas e formulários oferecem nova tentativa. Nenhum POST de resultado é repetido automaticamente, inclusive se a resposta se perder depois da gravação. O contrato não tem idempotência; a tela informa consultar o histórico. Isso evita reenvio pelo cliente, mas não promete entrega garantida ou deduplicação entre instalações. Não há fila persistente nem recuperação de envio após fechar o programa. O servidor continua recebendo pontuação declarada pelo cliente, sem antifraude.

## Verificação

```powershell
.\gradlew.bat build :desktop:installDist --rerun-tasks --console=plain
# Exige o jar previamente criado por gradlew assemble em ../servidor
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verificar-integracao.ps1
```

O script inicia servidor próprio em porta livre e H2 em memória, executa `ServidorRealTest` e encerra o processo em `finally`. Espera inicial configurável (180 s); chamadas do cliente mantêm 8 s. A suíte comum pula esse teste quando `MISSAOMARTE_TEST_API` não existe. Isso é intencional; resultado pulado não é aprovação de integração.

Cliente mantém JUnit 5.11.4 da equipe. Servidor mantém Jupiter 6.0.3 gerenciado pelo Boot; a divergência com JUnit 5 solicitado academicamente permanece registrada e pendente de confirmação.

Consulte [evidências desta implementação](../docs/validacao-integracao-2026-11-30.md). Revisão por colega e validação visual completa continuam necessárias. Android não foi alterado.