<#
.SYNOPSIS
    Run the packaged Ice-Cream-Wars game on Windows.

.EXAMPLE
    .\run.ps1
#>
$ErrorActionPreference = "Stop"
$ProjectRoot = $PSScriptRoot
Set-Location $ProjectRoot

$JarPath = Join-Path $ProjectRoot "Ice-Cream-Wars.jar"

if (-not (Test-Path $JarPath)) {
    Write-Host "Ice-Cream-Wars.jar not found. Building it first..."
    & (Join-Path $ProjectRoot "build.ps1")
}

& java -jar $JarPath @args
exit $LASTEXITCODE
