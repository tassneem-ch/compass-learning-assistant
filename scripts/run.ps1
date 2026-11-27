# Build if needed, then run the Compass console app.
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$out  = Join-Path $root 'out'

if (-not (Test-Path $out)) {
    & (Join-Path $PSScriptRoot 'build.ps1')
}

& java -cp $out com.compass.App
