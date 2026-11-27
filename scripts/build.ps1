# Compile every Java source under src/main/java into out/.
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$src  = Join-Path $root 'src\main\java'
$out  = Join-Path $root 'out'

if (-not (Test-Path $src)) { throw "Source folder not found: $src" }

if (Test-Path $out) { Remove-Item -Path $out -Recurse -Force }
New-Item -ItemType Directory -Path $out | Out-Null

$files = @(Get-ChildItem -Path $src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
if ($files.Count -eq 0) { throw "No Java sources found under $src" }

& javac -encoding UTF-8 -d $out @files
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }

Write-Host "Build OK -> $out ($($files.Count) source files)"
