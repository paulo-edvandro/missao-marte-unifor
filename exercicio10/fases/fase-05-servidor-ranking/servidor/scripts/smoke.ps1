param([string]$JavaHome = $env:JAVA_HOME, [int]$StartupTimeoutSeconds = 180)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Net.Http
$raiz = Split-Path $PSScriptRoot -Parent
$java = Join-Path $JavaHome 'bin/java.exe'
$jar = Join-Path $raiz 'build/libs/missao-marte-servidor.jar'
if (!(Test-Path $java) -or !(Test-Path $jar)) { throw 'Configure JAVA_HOME e execute gradlew clean build antes.' }
$pasta = Join-Path ([IO.Path]::GetTempPath()) ('marte-smoke-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory $pasta | Out-Null
$listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
$listener.Start(); $porta = $listener.LocalEndpoint.Port; $listener.Stop()
$http = [Net.Http.HttpClient]::new()
$http.Timeout = [TimeSpan]::FromSeconds(30)
$baseUrl = "http://127.0.0.1:$porta"
$processo = $null
$segredoAnterior = $env:MISSAOMARTE_JWT_SEGREDO
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes); $rng.Dispose()
$env:MISSAOMARTE_JWT_SEGREDO = [Convert]::ToBase64String($bytes)
$script:tokens = @()
$senha = 'senha-ficticia-smoke-123'
function Chamar($metodo, $rota, $esperado, $corpo = $null, $token = $null) {
    $req = [Net.Http.HttpRequestMessage]::new([Net.Http.HttpMethod]::new($metodo), "$baseUrl$rota")
    if ($corpo) { $req.Content = [Net.Http.StringContent]::new(($corpo | ConvertTo-Json -Compress), [Text.Encoding]::UTF8, 'application/json') }
    if ($token) { $req.Headers.Authorization = [Net.Http.Headers.AuthenticationHeaderValue]::new('Bearer', $token) }
    try {
        $res = $http.SendAsync($req).GetAwaiter().GetResult()
        try {
            if ([int]$res.StatusCode -ne $esperado) { throw "$metodo $rota esperado $esperado, recebido $([int]$res.StatusCode)" }
            $texto = $res.Content.ReadAsStringAsync().GetAwaiter().GetResult()
            Write-Host "$metodo $rota -> $esperado"
            if ($texto) { return ($texto | ConvertFrom-Json) }
        } finally { $res.Dispose() }
    } finally { $req.Dispose() }
}
function Iniciar($indice) {
    $argumentos = @('-jar', ('"' + $jar + '"'), '--server.address=127.0.0.1', "--server.port=$porta", ('"--spring.datasource.url=jdbc:h2:file:' + ($pasta -replace '\\','/') + '/banco"'))
    $script:processo = Start-Process -FilePath $java -ArgumentList $argumentos -PassThru -WindowStyle Hidden -WorkingDirectory $raiz -RedirectStandardOutput (Join-Path $pasta "saida-$indice.log") -RedirectStandardError (Join-Path $pasta "erro-$indice.log")
    $limite = [DateTime]::UtcNow.AddSeconds($StartupTimeoutSeconds)
    do {
        if ($script:processo.HasExited) { throw "Servidor terminou antes de iniciar. Logs em $pasta" }
        try { $res=$http.GetAsync("$baseUrl/api/saude").GetAwaiter().GetResult(); $ok=$res.IsSuccessStatusCode; $res.Dispose(); if ($ok) { return } } catch { }
        Start-Sleep -Milliseconds 300
    } while ([DateTime]::UtcNow -lt $limite)
    throw "Servidor nao iniciou em $StartupTimeoutSeconds segundos. Logs em $pasta"
}
function Parar {
    if ($script:processo -and !$script:processo.HasExited) { Stop-Process -Id $script:processo.Id; $script:processo.WaitForExit() }
}
try {
    Iniciar 1
    $null = Chamar GET '/api/saude' 200
    $null = Chamar GET '/api/ranking' 401
    $credenciais = @{nome='SmokeJogador'; senha=$senha}
    $null = Chamar POST '/api/usuarios' 201 $credenciais
    $null = Chamar POST '/api/usuarios' 409 $credenciais
    $login = Chamar POST '/api/auth/login' 200 $credenciais
    $script:tokens += $login.token
    $partida = @{dificuldade='MEDIO'; resultado='VITORIA'; pontuacao=80; duracaoSegundos=45; movimentos=20}
    $null = Chamar POST '/api/partidas' 201 $partida $login.token
    $historico = Chamar GET '/api/partidas/minhas' 200 $null $login.token
    if ($historico.totalElementos -ne 1) { throw 'Historico inesperado.' }
    $ranking = @(Chamar GET '/api/ranking' 200 $null $login.token)
    if ($ranking.Count -ne 1 -or $ranking[0].pontuacao -ne 80) { throw 'Ranking inesperado.' }
    $erro = Chamar POST '/api/partidas' 400 @{resultado='VITORIA'} $login.token
    if ($erro.status -ne 400 -or !$erro.campos) { throw 'ProblemDetail inesperado.' }
    Parar
    if (!(Test-Path (Join-Path $pasta 'banco.mv.db'))) { throw 'Arquivo H2 nao encontrado.' }
    Iniciar 2
    $login = Chamar POST '/api/auth/login' 200 $credenciais
    $script:tokens += $login.token
    $historico = Chamar GET '/api/partidas/minhas' 200 $null $login.token
    if ($historico.totalElementos -ne 1) { throw 'Persistencia apos reiniciar falhou.' }
    Write-Host 'Persistencia em arquivo confirmada apos reiniciar.'
} finally {
    Parar
    $env:MISSAOMARTE_JWT_SEGREDO = $segredoAnterior
    $http.Dispose()
}
foreach ($log in Get-ChildItem $pasta -Filter '*.log') {
    $conteudo = [IO.File]::ReadAllText($log.FullName)
    foreach ($sensivel in (@($senha) + $script:tokens)) { if ($conteudo.Contains($sensivel)) { throw 'Dado sensivel encontrado no log; nao compartilhe o arquivo.' } }
}
if ($processo -and !$processo.HasExited) { throw 'Processo ainda ativo.' }
Write-Host "SMOKE OK: processos proprios encerrados; logs sem senha/token; dados isolados em $pasta"
