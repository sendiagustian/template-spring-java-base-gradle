<#
.SYNOPSIS
    Runs the app for one profile in the current terminal: loads env/<profile>.env, keeps compiling classes in the
    background (devtools restarts the app on every change), and runs bootRun in the foreground.

.EXAMPLE
    .\run.ps1 local
    .\run.ps1 staging
    .\run.ps1 local -NoWatch      # bootRun only, without continuous compilation
    . .\run.ps1 local -EnvOnly    # dot-sourced: only loads env/local.env into this terminal (e.g. before gradlew test)

.NOTES
    Ctrl+C stops both the app and the background compiler.
#>
param(
    [Parameter(Mandatory = $true, Position = 0)]
    [ValidateSet('local', 'staging', 'prod')]
    [string]$SpringProfile,

    [switch]$NoWatch,

    [switch]$EnvOnly
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$gradlew = Join-Path $root 'gradlew.bat'
$envFile = Join-Path $root "env/$SpringProfile.env"

if (-not (Test-Path $envFile)) {
    throw "Missing env/$SpringProfile.env. Copy env/example.env to env/$SpringProfile.env and fill in the values."
}

foreach ($raw in Get-Content $envFile) {
    $line = $raw.Trim()
    if ($line -eq '' -or $line.StartsWith('#')) {
        continue
    }
    $separator = $line.IndexOf('=')
    if ($separator -lt 1) {
        throw "Invalid line in env/${SpringProfile}.env (expected KEY=VALUE): $line"
    }
    $name = $line.Substring(0, $separator).Trim()
    $value = $line.Substring($separator + 1).Trim().Trim('"')
    [Environment]::SetEnvironmentVariable($name, $value, 'Process')
}
Write-Host "Loaded env/$SpringProfile.env" -ForegroundColor DarkGray

if ($EnvOnly) {
    return
}

Push-Location $root
$compiler = $null
try {
    # compile once up front, so the watcher and bootRun start from up-to-date classes instead of racing
    & $gradlew classes --console=plain -q
    if ($LASTEXITCODE -ne 0) {
        throw "Compilation failed"
    }

    if (-not $NoWatch) {
        $compiler = Start-Process -FilePath $gradlew -ArgumentList 'classes', '--continuous', '--console=plain', '-q' `
            -NoNewWindow -PassThru
    }

    & $gradlew bootRun "--args=--spring.profiles.active=$SpringProfile" --console=plain
}
finally {
    if ($null -ne $compiler -and -not $compiler.HasExited) {
        # /T also stops the Gradle client JVM started by gradlew.bat
        taskkill /PID $compiler.Id /T /F | Out-Null
    }
    Pop-Location
}
