# Servidor Missão Marte

**Estado atual:** o cliente foi integrado na Fase 5 e evoluiu até a [Fase 7](../../fase-07-evolucao-livre/README.md). Este servidor continua independente. A [validação final](../../../../docs/fechamento-mm15.md) reúne os resultados mais recentes; registros datados abaixo são históricos.

Build independente de Paulo: cadastro, login JWT, partidas, histórico e ranking. Não importa cliente/libGDX. Java 17, Spring Boot 4.1.2 e Wrapper completo Gradle 9.8.2. Testes usam **JUnit Jupiter 6.0.3**, gerenciado pelo Boot: a tentativa de usar JUnit 5 falhou; veja a [evidência e divergência do requisito](../docs/validacao-servidor.md).

## Executar no PowerShell

A partir desta pasta, ajuste o caminho do JDK se necessário:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
java --version
javac --version
.\gradlew.bat --version
.\gradlew.bat clean build --console=plain
```

Verificação HTTP automatizada com banco temporário, sem usar ./dados:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\smoke.ps1
```

Bypass vale apenas para esse processo, sem mudar política global. O script não imprime token/senha; cria banco/logs isolados em TEMP, verifica reinício e encerra somente seus processos. O término forçado no Windows não demonstra encerramento gracioso sob carga.

Para uso manual:

```powershell
.\gradlew.bat bootRun --console=plain
# Alternativa após build:
# java -jar .\build\libs\missao-marte-servidor.jar
```

Em outro terminal:

```powershell
Invoke-RestMethod http://127.0.0.1:8080/api/saude
```

Encerre com Ctrl+C no terminal que iniciou. Não execute bootRun e o JAR na mesma porta simultaneamente. Rotas protegidas sem token retornam 401. Use [requests.http](requests.http) somente com valores fictícios; sua ferramenta HTTP pode exibir o token, portanto não compartilhe a resposta de login.

## Configuração

| Variável | Padrão / efeito |
| --- | --- |
| MISSAOMARTE_ENDERECO | 127.0.0.1; configurar 0.0.0.0 explicitamente para rede |
| PORT | 8080 |
| MISSAOMARTE_DADOS | ./dados, relativo ao diretório de execução |
| MISSAOMARTE_JWT_SEGREDO | externo, pelo menos 32 bytes UTF-8; ausente gera chave temporária |

`.env.example` documenta variáveis, mas Spring Boot não carrega `.env` automaticamente. Configure no ambiente. Não versionar segredo real. A chave temporária gera aviso sem valor; invalida tokens ao reiniciar. H2 em `dados/missao-marte.mv.db` é ignorado. Testes ativam perfil test e memória. `ddl-auto=update` atende o exercício; produção precisa migrações/backup. Não iniciar várias instâncias sobre o mesmo arquivo.

## Evidência e leitura

- [Validação real, falhas e versões](../docs/validacao-servidor.md)
- [Contrato](../docs/contrato-api.md), [matriz](../docs/matriz-evidencias.md), [tutorial](../docs/fase-05-tutorial.md)
- [Guia de estudo](../docs/guia-estudo-paulo.md) e [plano histórico de integração](../docs/integracao-cliente.md)
- [Rede, Docker e publicação futura](DEPLOY.md)

Wrapper → Gradle → ServidorApplication.main → contexto Spring → JPA/H2 e Tomcat. Gradle organiza build/testes; Boot inicia e configura; H2 persiste dados.

Paulo é responsável pelo servidor e integração, implementados com assistência de IA. O cliente integrado está documentado em [cliente/README.md](../cliente/README.md). Não foi documentada publicação em nuvem ou execução do Docker. Testes em emulador Android da Fase 6 estão registrados em [validacao-mm12.md](../../fase-06-android/docs/validacao-mm12.md); isso não equivale a teste em celular físico nem valida a interface da Fase 7. As verificações históricas deste guia não são apresentadas como execução atual.
