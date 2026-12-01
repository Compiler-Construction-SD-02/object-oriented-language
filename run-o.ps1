param([string]$Source = (Join-Path $PSScriptRoot 'examples/demo_box_office.o91'))
$ErrorActionPreference = 'Stop'
$file = (Resolve-Path -LiteralPath $Source).Path
$classes = Join-Path $PSScriptRoot 'target/classes'
if (!(Test-Path "$classes/com/innopolis/olang/Main.class")) {
    Push-Location $PSScriptRoot
    try {
        & mvn compile
        if ($LASTEXITCODE) { exit $LASTEXITCODE }
    } finally { Pop-Location }
}
$run = Join-Path $PSScriptRoot ("target/runs/" + [guid]::NewGuid())
New-Item $run -ItemType Directory -Force | Out-Null
Push-Location $run
try {
    & java -cp $classes com.innopolis.olang.Main --jasmin $file
    if ($LASTEXITCODE) { exit $LASTEXITCODE }
    foreach ($assembly in Get-ChildItem out -Filter *.j) {
        & java -jar "$PSScriptRoot/jasmin.jar" -d out $assembly.FullName
        if ($LASTEXITCODE -or !(Test-Path "out/$($assembly.BaseName).class")) {
            throw "Assembly failed for $($assembly.Name)"
        }
    }
    Write-Host "Generated files: $run/out"
    & java -Xverify:all -cp "out;$classes" Main
    exit $LASTEXITCODE
} finally { Pop-Location }
