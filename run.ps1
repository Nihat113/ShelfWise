param(
    [Parameter(Position = 0)]
    [string]$SaveFile
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

try {
    $env:COLUMNS = [string]$Host.UI.RawUI.WindowSize.Width
    $env:LINES = [string]$Host.UI.RawUI.WindowSize.Height
} catch {
    # Keep the Java application's centered-layout fallback dimensions.
}

New-Item -ItemType Directory -Force .\out | Out-Null
$sourceFiles = Get-ChildItem -Recurse .\src\main\java -Filter *.java |
    ForEach-Object FullName
& javac --release 17 -d .\out $sourceFiles
if ($LASTEXITCODE -ne 0) {
    throw 'Compilation failed. Check the errors above.'
}

$javaArgs = @('-cp', '.\out', 'shelfwise.Main')
if (-not [string]::IsNullOrWhiteSpace($SaveFile)) {
    $javaArgs += $SaveFile
}
& java @javaArgs
