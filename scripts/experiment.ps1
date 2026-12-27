# Repeats the experiment from the paper. Run scripts/test.ps1 first.
$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot)
try {
    $junit = (Get-ChildItem lib -Include junit*.jar, org.apiguardian*.jar, org.opentest4j*.jar -Recurse).FullName -join ';'
    $classpath = "out/main;out/test;$junit"
    foreach ($step in 'accuracy', 'risk', 'speed') {
        java '-Djava.awt.headless=true' -cp $classpath impact.evaluation.Experiment $step library samples/library/src/main/java samples/library/src/test/java results
        if ($LASTEXITCODE -ne 0) { throw "Experiment failed: $step on library" }
        java '-Djava.awt.headless=true' -cp $classpath impact.evaluation.Experiment $step tool src/main/java src/test/java results
        if ($LASTEXITCODE -ne 0) { throw "Experiment failed: $step on tool" }
    }
} finally { Pop-Location }
