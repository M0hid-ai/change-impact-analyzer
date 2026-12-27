# Compiles the tool and packs a runnable jar. Needs only a JDK (17 or newer).
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
Push-Location $root
try {
    if (Test-Path out/main) { Remove-Item -Recurse -Force out/main }
    New-Item -ItemType Directory -Force out/main, dist | Out-Null
    $sources = Get-ChildItem -Recurse src/main/java -Filter *.java | Resolve-Path -Relative
    javac --release 17 -encoding UTF-8 -d out/main $sources
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }
    # The jar command is often missing from PATH on Windows, so run it through java.
    java -m jdk.jartool/sun.tools.jar.Main --create --file dist/change-impact-analyzer.jar --main-class impact.Main -C out/main .
    if ($LASTEXITCODE -ne 0) { throw 'Packaging failed.' }
    Write-Output 'Built dist/change-impact-analyzer.jar'
} finally { Pop-Location }
