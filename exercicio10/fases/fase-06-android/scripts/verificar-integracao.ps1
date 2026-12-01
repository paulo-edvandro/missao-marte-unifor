param([string]$JavaHome = $env:JAVA_HOME, [int]$EsperaInicialSegundos = 180)
$ErrorActionPreference = 'Stop'
$cliente = Split-Path $PSScriptRoot -Parent
$servidor = Join-Path (Split-Path $cliente -Parent) 'servidor'
$jar = Join-Path $servidor 'build/libs/missao-marte-servidor.jar'
$java = Join-Path $JavaHome 'bin/java.exe'
if (!(Test-Path $jar) -or !(Test-Path $java)) { throw 'Configure JDK 17 e execute assemble no servidor.' }
# Compilar antes de iniciar o servidor evita disputar recursos durante a subida.
Push-Location $cliente
try {
    & .\gradlew.bat :core:testClasses --console=plain --max-workers=2
    if ($LASTEXITCODE -ne 0) { throw 'Compilacao dos testes falhou.' }
} finally { Pop-Location }
$pasta = Join-Path ([IO.Path]::GetTempPath()) ('marte-integracao-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory $pasta | Out-Null
$listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
$listener.Start(); $porta = $listener.LocalEndpoint.Port; $listener.Stop()
$anterior = $env:MISSAOMARTE_TEST_API
$env:MISSAOMARTE_TEST_API = "http://127.0.0.1:$porta"
$processo = $null
try {
    $argumentos = @('-jar', ('"' + $jar + '"'), '--server.address=127.0.0.1', "--server.port=$porta", '--spring.datasource.url=jdbc:h2:mem:integracao;DB_CLOSE_DELAY=-1')
    $processo = Start-Process -FilePath $java -ArgumentList $argumentos -PassThru -WindowStyle Hidden -WorkingDirectory $pasta -RedirectStandardOutput (Join-Path $pasta 'servidor.log') -RedirectStandardError (Join-Path $pasta 'erro.log')
    $limite = [DateTime]::UtcNow.AddSeconds($EsperaInicialSegundos)
    $pronto = $false
    do {
        if ($processo.HasExited) { throw "Servidor encerrou. Logs: $pasta" }
        try { $r = Invoke-WebRequest "$env:MISSAOMARTE_TEST_API/api/saude" -UseBasicParsing -TimeoutSec 2; $pronto = $r.StatusCode -eq 200 } catch { }
        if (!$pronto) { Start-Sleep -Milliseconds 300 }
    } while (!$pronto -and [DateTime]::UtcNow -lt $limite)
    if (!$pronto) { throw "Servidor nao iniciou em $EsperaInicialSegundos segundos." }
    Push-Location $cliente
    try {
        & .\gradlew.bat :core:cleanTest :core:test --tests missaomarte.online.ServidorRealTest --console=plain --max-workers=2
        if ($LASTEXITCODE -ne 0) { throw 'Teste de integracao falhou.' }
    } finally { Pop-Location }
    Write-Host 'INTEGRACAO HTTP REAL OK: adaptador libGDX, cadastro, login, partida, envio, historico e ranking; sem janela.'
} finally {
    if ($processo -and !$processo.HasExited) { Stop-Process -Id $processo.Id; $processo.WaitForExit() }
    $env:MISSAOMARTE_TEST_API = $anterior
    Write-Host "Processo proprio encerrado. Logs isolados: $pasta"
}