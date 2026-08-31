$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$sourceDir = Join-Path $projectRoot "src"
$outputDir = Join-Path $projectRoot "bin"
$libraryDir = Join-Path $projectRoot "lib"
$classPath = "$outputDir;$libraryDir\*"

New-Item -ItemType Directory -Force -Path $outputDir | Out-Null

$sources = Get-ChildItem -Path $sourceDir -Recurse -Filter "*.java" |
    ForEach-Object { $_.FullName }

& javac -encoding UTF-8 -cp $classPath -d $outputDir $sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

& java -cp $classPath server.ServerManager
exit $LASTEXITCODE
