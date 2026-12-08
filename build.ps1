<#
.SYNOPSIS
    Build Ice-Cream-Wars.jar using only the JDK on Windows.

.DESCRIPTION
    Compiles every .java file under src/ and packages the classes plus the res/
    folder into a self-contained Ice-Cream-Wars.jar.

.EXAMPLE
    .\build.ps1

.EXAMPLE
    $env:JAVA_RELEASE = "25"; .\build.ps1
#>
[CmdletBinding()]
param(
    [string]$JavaRelease = ""
)

$ErrorActionPreference = "Stop"
$ProjectRoot = $PSScriptRoot
Set-Location $ProjectRoot

if (-not $JavaRelease) {
    if ($env:JAVA_RELEASE) {
        $JavaRelease = $env:JAVA_RELEASE
    } else {
        $JavaRelease = "25"
    }
}

$BuildDir = Join-Path $ProjectRoot "build"
$ClassesDir = Join-Path $BuildDir "classes"
$JarName = "Ice-Cream-Wars.jar"
$JarPath = Join-Path $ProjectRoot $JarName

foreach ($tool in @("javac", "jar")) {
    if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) {
        throw "'$tool' was not found on PATH. Install JDK 25 or newer first."
    }
}

Write-Host "==> Cleaning old build output"
if (Test-Path $BuildDir) {
    Remove-Item -Recurse -Force $BuildDir
}
New-Item -ItemType Directory -Force -Path $ClassesDir | Out-Null

$sources = @(
    Get-ChildItem -Path (Join-Path $ProjectRoot "src") -Recurse -Filter *.java -File |
        ForEach-Object { $_.FullName }
)

if ($sources.Count -eq 0) {
    throw "No Java sources found under src/."
}

Write-Host "==> Compiling Java sources (release $JavaRelease)"
$javacArgs = @("--release", $JavaRelease, "-encoding", "UTF-8", "-d", $ClassesDir) + $sources
& javac @javacArgs
if ($LASTEXITCODE -ne 0) {
    throw "javac failed with exit code $LASTEXITCODE."
}

Write-Host "==> Packaging $JarName (classes + res/)"
& jar --create --file $JarPath --main-class code.Game -C $ClassesDir . -C $ProjectRoot res
if ($LASTEXITCODE -ne 0) {
    throw "jar failed with exit code $LASTEXITCODE."
}

Write-Host "==> Done: $JarPath"
Write-Host "    Run it with: .\run.ps1"
