$ErrorActionPreference = 'Stop'

$rootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendDir = Join-Path $rootDir 'backend'
$frontendDir = Join-Path $rootDir 'frontend'
$dataDir = Join-Path $backendDir 'data'
New-Item -ItemType Directory -Force -Path $dataDir | Out-Null

foreach ($tool in @('java', 'npm')) {
    if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) {
        throw "Erro: $tool precisa estar instalado e disponível no PATH."
    }
}

if (-not (Test-Path (Join-Path $frontendDir 'node_modules/.bin/vite'))) {
    Write-Host 'Instalando dependências do frontend...'
    npm --prefix $frontendDir install
    if ($LASTEXITCODE -ne 0) { throw 'npm install falhou.' }
}

if (-not $env:APP_AUTH_USERNAME) { $env:APP_AUTH_USERNAME = 'admin' }
if (-not $env:APP_AUTH_PASSWORD) { $env:APP_AUTH_PASSWORD = '123' }
if (-not $env:APP_JWT_EXPIRATION_SECONDS) { $env:APP_JWT_EXPIRATION_SECONDS = '3600' }
if (-not $env:SPRING_DATASOURCE_URL) { $env:SPRING_DATASOURCE_URL = 'jdbc:h2:file:./data/extintores-runtime' }
$env:SERVER_ADDRESS = '127.0.0.1'
if (-not $env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME = Join-Path $backendDir '.gradle-review' }
if (-not $env:APP_JWT_SECRET) {
    $random = [Security.Cryptography.RandomNumberGenerator]::Create()
    $secretBytes = New-Object byte[] 32
    $random.GetBytes($secretBytes)
    $env:APP_JWT_SECRET = [Convert]::ToBase64String($secretBytes)
    $random.Dispose()
}

$backendProcess = $null
$frontendProcess = $null
try {
    $backendProcess = Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', 'gradlew.bat bootRun --no-daemon') -WorkingDirectory $backendDir -RedirectStandardOutput (Join-Path $dataDir 'backend.log') -RedirectStandardError (Join-Path $dataDir 'backend-error.log') -WindowStyle Hidden -PassThru
    $frontendProcess = Start-Process -FilePath $env:ComSpec -ArgumentList @('/c', 'npm run dev -- --host 127.0.0.1') -WorkingDirectory $frontendDir -RedirectStandardOutput (Join-Path $dataDir 'frontend.log') -RedirectStandardError (Join-Path $dataDir 'frontend-error.log') -WindowStyle Hidden -PassThru

    Write-Host 'Previx iniciando:'
    Write-Host '  Frontend: http://127.0.0.1:5173'
    Write-Host '  Backend:  http://127.0.0.1:8080'
    Write-Host "  Login:    $env:APP_AUTH_USERNAME (senha configurada por APP_AUTH_PASSWORD; padrão local 123)"
    Write-Host "Logs:      $dataDir"
    Write-Host 'Pressione Ctrl+C para encerrar os dois serviços.'

    while ($true) {
        Start-Sleep -Seconds 2
        $backendProcess.Refresh()
        $frontendProcess.Refresh()
        if ($backendProcess.HasExited) { throw "Backend encerrou. Veja $(Join-Path $dataDir 'backend-error.log')." }
        if ($frontendProcess.HasExited) { throw "Frontend encerrou. Veja $(Join-Path $dataDir 'frontend-error.log')." }
    }
}
finally {
    foreach ($process in @($frontendProcess, $backendProcess)) {
        if ($null -ne $process -and -not $process.HasExited) {
            & taskkill.exe /PID $process.Id /T /F | Out-Null
        }
    }
}
