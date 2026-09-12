$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
function Escape-Property([string]$text) {
    $builder = New-Object System.Text.StringBuilder
    foreach ($character in $text.ToCharArray()) {
        $number = [int]$character
        if ($number -lt 33 -or $number -gt 126 -or '\:=#!'.Contains([string]$character)) {
            [void]$builder.Append(('\u{0:x4}' -f $number))
        } else { [void]$builder.Append($character) }
    }
    return $builder.ToString()
}
try {
    Write-Host 'StarLift: проверка Java, тесты, сборка и запуск.'
    if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Java не найдена. Установите JDK 21 или используйте уже установленную JDK 25.' }
    if (-not (Test-Path 'application-local.properties')) {
        Write-Host 'Сначала выполните db_init.sql в pgAdmin: база speakers_db, пользователь postgres.'
        Write-Host 'Пароль ниже — пароль пользователя БАЗЫ ДАННЫХ speakers_user, не пароль сайта.'
        $secretPassword = Read-Host 'Пароль speakers_user' -AsSecureString
        $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secretPassword)
        try { $dbPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer) }
        finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }
        if ([string]::IsNullOrWhiteSpace($dbPassword)) { throw 'Пароль базы не должен быть пустым.' }
        $bytes = New-Object byte[] 48
        $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
        try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
        $jwtKey = [Convert]::ToBase64String($bytes)
        $lines = @(
            'spring.datasource.url=jdbc:postgresql://localhost:5432/speakers_db',
            'spring.datasource.username=speakers_user',
            ('spring.datasource.password=' + (Escape-Property $dbPassword)),
            ('app.jwt.secret=' + $jwtKey)
        )
        [IO.File]::WriteAllLines((Join-Path $PSScriptRoot 'application-local.properties'), $lines, [Text.Encoding]::ASCII)
        $dbPassword = $null
        Write-Host 'Локальные настройки созданы. Не отправляйте application-local.properties другим людям.'
    }
    Write-Host 'Проверка и сборка. При первом запуске Maven скачает зависимости — это может занять несколько минут.'
    & .\mvnw.cmd clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Сборка или тесты не прошли. Скопируйте последние строки с ERROR и отправьте их для проверки.' }
    Write-Host 'Запуск. Это окно нужно оставить открытым. Остановка: Ctrl+C.'
    & java -jar '.\target\recruit-speakers-0.0.1-SNAPSHOT.jar'
    if ($LASTEXITCODE -ne 0) { throw 'Приложение завершилось с ошибкой. Проверьте сообщения выше.' }
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}
