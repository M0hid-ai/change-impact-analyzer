# Plays a guided demo of about one minute in the real window. Needs only a JDK (17 or newer).
# Optional: a folder for pictures of each step.
param([string]$Pictures)
$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot)
try {
    New-Item -ItemType Directory -Force out/demo-classes | Out-Null
    $sources = @(Get-ChildItem -Recurse src/main/java -Filter *.java | Resolve-Path -Relative) + 'tools/Demo.java'
    javac -nowarn --release 17 -encoding UTF-8 -d out/demo-classes $sources
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }
    $arguments = @('-cp', 'out/demo-classes', 'Demo')
    if ($Pictures) { $arguments += $Pictures }
    java $arguments
    if ($LASTEXITCODE -ne 0) { throw 'The demo stopped early.' }
} finally { Pop-Location }
