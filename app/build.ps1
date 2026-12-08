[CmdletBinding()]
param(
    [string]$Jdk = "$env:USERPROFILE\.jdks\openjdk-21.0.2",
    [string]$Sdk = "$env:LOCALAPPDATA\Android\Sdk",
    [ValidatePattern('^[a-zA-Z0-9][a-zA-Z0-9_.-]*\.apk$')]
    [string]$ApkName = 'AndroidMediaRouter-debug.apk'
)

$ErrorActionPreference = 'Stop'
$Jdk = (Resolve-Path -LiteralPath $Jdk).Path
$Sdk = (Resolve-Path -LiteralPath $Sdk).Path
$tools = Join-Path $Sdk 'build-tools\35.0.0'
$androidJar = Join-Path $Sdk 'platforms\android-35\android.jar'
$lambdaStubs = Join-Path $tools 'core-lambda-stubs.jar'
$javac = Join-Path $Jdk 'bin\javac.exe'
$jar = Join-Path $Jdk 'bin\jar.exe'
$keytool = Join-Path $Jdk 'bin\keytool.exe'
$d8 = Join-Path $tools 'd8.bat'
$aapt2 = Join-Path $tools 'aapt2.exe'
$zipalign = Join-Path $tools 'zipalign.exe'
$apksigner = Join-Path $tools 'apksigner.bat'

function Invoke-BuildTool([string]$Executable, [string[]]$Arguments) {
    & $Executable @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$Executable exited with code $LASTEXITCODE"
    }
}

foreach ($required in @($javac, $jar, $keytool, $d8, $aapt2, $zipalign, $apksigner, $androidJar, $lambdaStubs)) {
    if (!(Test-Path -LiteralPath $required -PathType Leaf)) {
        throw "Missing JDK or SDK component: $required"
    }
}

$output = Join-Path $PSScriptRoot 'build'
New-Item -ItemType Directory -Force -Path $output | Out-Null
$work = Join-Path $output ([guid]::NewGuid().ToString())
$classes = Join-Path $work 'classes'
New-Item -ItemType Directory -Path $classes | Out-Null
$manifest = Join-Path $PSScriptRoot 'AndroidManifest.xml'
$keystore = Join-Path $output 'debug.jks'
$unsigned = Join-Path $work 'unsigned.apk'
$aligned = Join-Path $work 'aligned.apk'
$signed = Join-Path $work 'signed.apk'
$apk = Join-Path $output $ApkName
$classArchive = Join-Path $work 'classes.jar'
$previousJavaHome = $env:JAVA_HOME

try {
    $env:JAVA_HOME = $Jdk
    $sources = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src') -Filter '*.java' -File -Recurse |
        Sort-Object FullName | ForEach-Object FullName)
    if ($sources.Count -eq 0) {
        throw 'No Java sources found'
    }
    Invoke-BuildTool $javac (@('-encoding', 'UTF-8', '-g', '-source', '8', '-target', '8',
        '-Xlint:-options', '-bootclasspath', "$androidJar;$lambdaStubs", '-d', $classes) + $sources)
    Invoke-BuildTool $jar @('--create', '--file', $classArchive, '-C', $classes, '.')
    Invoke-BuildTool $d8 @('--debug', '--lib', $androidJar, '--min-api', '35', '--output', $work, $classArchive)
    $compiledResources = Join-Path $work 'resources.zip'
    Invoke-BuildTool $aapt2 @('compile', '--dir', (Join-Path $PSScriptRoot 'res'), '-o', $compiledResources)
    Invoke-BuildTool $aapt2 @('link', '-I', $androidJar, '--manifest', $manifest,
        '-A', (Join-Path $PSScriptRoot 'assets'), '-o', $unsigned, $compiledResources)
    Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::Open($unsigned, [System.IO.Compression.ZipArchiveMode]::Update)
    try {
        foreach ($dex in Get-ChildItem -LiteralPath $work -Filter 'classes*.dex' -File) {
            [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $dex.FullName, $dex.Name) | Out-Null
        }
        if ($null -eq $archive.GetEntry('classes.dex')) {
            throw 'D8 output classes.dex is missing'
        }
    } finally {
        $archive.Dispose()
    }
    Invoke-BuildTool $zipalign @('4', $unsigned, $aligned)
    if (!(Test-Path -LiteralPath $keystore)) {
        Invoke-BuildTool $keytool @('-genkeypair', '-keystore', $keystore, '-storetype', 'JKS',
            '-storepass', 'android', '-keypass', 'android', '-alias', 'androiddebugkey',
            '-keyalg', 'RSA', '-keysize', '2048', '-validity', '10000', '-dname', 'CN=Android Debug')
    }
    Invoke-BuildTool $apksigner @('sign', '--ks', $keystore, '--ks-key-alias', 'androiddebugkey',
        '--ks-pass', 'pass:android', '--key-pass', 'pass:android', '--v4-signing-enabled', 'false',
        '--out', $signed, $aligned)
    Invoke-BuildTool $apksigner @('verify', '--verbose', '--print-certs', $signed)
    Invoke-BuildTool $zipalign @('-c', '4', $signed)
    Copy-Item -LiteralPath $signed -Destination $apk -Force
    Get-FileHash -LiteralPath $apk -Algorithm SHA256
} finally {
    $env:JAVA_HOME = $previousJavaHome
    $resolvedWork = Get-Item -LiteralPath $work
    if ($resolvedWork.Parent.FullName -eq $output -and
        !($resolvedWork.Attributes -band [IO.FileAttributes]::ReparsePoint)) {
        Remove-Item -LiteralPath $resolvedWork.FullName -Recurse -Force
    }
}
