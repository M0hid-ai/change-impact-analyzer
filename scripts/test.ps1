# Builds the tool, runs all JUnit tests and writes coverage to out/coverage.csv.
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
& "$PSScriptRoot/build.ps1"
Push-Location $root
try {
    $junit = (Get-ChildItem lib -Include junit*.jar, org.apiguardian*.jar, org.opentest4j*.jar -Recurse).FullName -join ';'
    $jacoco = (Get-ChildItem lib -Include org.jacoco*.jar, org.objectweb*.jar -Recurse).FullName -join ';'
    foreach ($folder in 'out/test', 'out/tools', 'out/sample') {
        if (Test-Path $folder) { Remove-Item -Recurse -Force $folder }
        New-Item -ItemType Directory -Force $folder | Out-Null
    }
    javac --release 17 -encoding UTF-8 -d out/test -cp "out/main;$junit" (Get-ChildItem -Recurse src/test/java -Filter *.java | Resolve-Path -Relative)
    if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed.' }
    javac --release 17 -encoding UTF-8 -d out/sample -cp $junit (Get-ChildItem -Recurse samples/library -Filter *.java | Resolve-Path -Relative)
    if ($LASTEXITCODE -ne 0) { throw 'Sample compilation failed.' }
    javac -encoding UTF-8 -d out/tools -cp $jacoco tools/CoverageSummary.java
    if ($LASTEXITCODE -ne 0) { throw 'Coverage tool compilation failed.' }

    Write-Output '--- Tool tests'
    java "-javaagent:lib/jacocoagent.jar=destfile=out/jacoco.exec,append=false,includes=impact.*" -cp "out/main;out/test;$junit" impact.evaluation.TestMain out/test
    if ($LASTEXITCODE -ne 0) { throw 'Tool tests failed.' }
    Write-Output '--- Sample project tests'
    java -cp "out/sample;out/test;out/main;$junit" impact.evaluation.TestMain out/sample
    if ($LASTEXITCODE -ne 0) { throw 'Sample tests failed.' }
    Write-Output '--- Coverage'
    java -cp "out/tools;$jacoco" CoverageSummary out/jacoco.exec out/main out/coverage.csv
} finally { Pop-Location }
