# Compile the app and the tests, then run the JUnit console launcher.
$ErrorActionPreference = 'Stop'

$root    = Split-Path -Parent $PSScriptRoot
$mainSrc = Join-Path $root 'src\main\java'
$testSrc = Join-Path $root 'src\test\java'
$mainOut = Join-Path $root 'out'
$testOut = Join-Path $root 'out-test'
$jar     = Join-Path $root 'lib\junit-platform-console-standalone-1.11.4.jar'

if (-not (Test-Path $jar)) {
    throw "JUnit console jar not found at $jar"
}

if (Test-Path $mainOut) { Remove-Item -Path $mainOut -Recurse -Force }
if (Test-Path $testOut) { Remove-Item -Path $testOut -Recurse -Force }
New-Item -ItemType Directory -Path $mainOut | Out-Null
New-Item -ItemType Directory -Path $testOut | Out-Null

$mainFiles = @(Get-ChildItem -Path $mainSrc -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 -d $mainOut @mainFiles
if ($LASTEXITCODE -ne 0) { throw "main compile failed with exit code $LASTEXITCODE" }

$testFiles = @(Get-ChildItem -Path $testSrc -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 -cp "$mainOut;$jar" -d $testOut @testFiles
if ($LASTEXITCODE -ne 0) { throw "test compile failed with exit code $LASTEXITCODE" }

& java -jar $jar execute --class-path "$mainOut;$testOut" --scan-classpath $testOut --details tree --disable-ansi-colors
if ($LASTEXITCODE -ne 0) { throw "tests failed with exit code $LASTEXITCODE" }
