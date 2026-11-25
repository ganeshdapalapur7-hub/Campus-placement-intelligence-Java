$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $projectRoot
if (-not $env:SPRING_PROFILES_ACTIVE) {
    $env:SPRING_PROFILES_ACTIVE = 'local'
}

if ([string]::IsNullOrWhiteSpace($env:APP_JWT_SECRET)) {
    if ($env:SPRING_PROFILES_ACTIVE -ne 'local') {
        throw "APP_JWT_SECRET must be set for the '$($env:SPRING_PROFILES_ACTIVE)' profile. No default JWT secret is permitted."
    }

    $secretBytes = New-Object byte[] 48
    $random = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $random.GetBytes($secretBytes)
    }
    finally {
        $random.Dispose()
    }
    $env:APP_JWT_SECRET = [Convert]::ToBase64String($secretBytes)
    Write-Host 'Generated a process-local JWT secret for the local profile; it will not be written to disk.' -ForegroundColor DarkGray
}

$javaOutput = & $env:ComSpec /c "java -version 2>&1"
$javaLine = ($javaOutput | Select-Object -First 1).ToString()
if ($javaLine -notmatch '"(?<version>\d+)') {
    throw "Could not determine Java version from: $javaLine. Run java -version and verify JDK 21."
}
$javaMajor = [int]$Matches.version
if ($javaMajor -lt 21) {
    throw "JDK 21 or newer is required. Detected Java $javaMajor. Install JDK 21 and reopen this terminal."
}

$mavenCommand = Get-Command mvn -ErrorAction SilentlyContinue
if ($mavenCommand) {
    Write-Host "Using installed Maven: $($mavenCommand.Source)" -ForegroundColor Green
    & mvn spring-boot:run
    exit $LASTEXITCODE
}

$version = '3.10.1'
$toolsDir = Join-Path $projectRoot '.tools'
$mavenHome = Join-Path $toolsDir "apache-maven-$version"
$mavenCmd = Join-Path $mavenHome 'bin\mvn.cmd'

if (-not (Test-Path $mavenCmd)) {
    New-Item -ItemType Directory -Path $toolsDir -Force | Out-Null
    $archive = Join-Path $toolsDir "apache-maven-$version-bin.zip"
    $uri = "https://dlcdn.apache.org/maven/maven-3/$version/binaries/apache-maven-$version-bin.zip"
    Write-Host "Maven is not installed. Downloading Apache Maven $version into .tools ..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri $uri -OutFile $archive
    Expand-Archive -LiteralPath $archive -DestinationPath $toolsDir -Force
    Remove-Item $archive -Force
}

if (-not (Test-Path $mavenCmd)) {
    throw "Maven bootstrap did not create $mavenCmd. Download Maven manually from https://maven.apache.org/download.cgi."
}
Write-Host "Using project-local Apache Maven $version." -ForegroundColor Green
& $mavenCmd spring-boot:run
exit $LASTEXITCODE
