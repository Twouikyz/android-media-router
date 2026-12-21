param([Parameter(Mandatory)][string]$Serial, [switch]$Refusals, [switch]$Cold,
      [string]$EnvironmentFile = 'api35.psd1')

$ErrorActionPreference = 'Stop'
$c = Import-PowerShellDataFile "$PSScriptRoot/environments/$EnvironmentFile"
$root = (Resolve-Path "$PSScriptRoot/../..").Path
$adb = 'C:\Android\platform-tools\adb.exe'
$env:ANDROID_ADB_SERVER_PORT = '5041'
$tools = "$env:ANDROID_HOME/build-tools/35.0.0"
$app = 'com.androidmediarouter.app'
$sim = 'com.spotify.music'
$driver = 'com.androidmediarouter.testdriver'
$packages = [ordered]@{$sim=$c.Simulator; $app=$c.Product; $driver=$c.Driver}

function Assert-Target($id,$virtual,$name,$api,$boot) {
    if ($id -cnotmatch '^emulator-[0-9]+$' -or $id -cne $c.Serial -or
        $virtual -cne '1' -or $name -cne $c.Avd -or $api -cne $c.Api -or $boot -cne '1') {
        throw 'Unauthorized target'
    }
}
function Assert-Identity([string]$expected,[string]$actual) {
    if ($expected -notmatch '^[A-F0-9]{64}$' -or $expected -cne $actual) { throw 'Unknown APK' }
}
function Assert-Inventory($lines, [bool]$running) {
    $rows = @($lines | Where-Object { $_ -match '\S' })
    if ($rows[0] -cne 'List of devices attached' -or
        $rows.Count -ne (1 + [int]$running) -or
        ($running -and $rows[1] -cnotmatch "^$Serial\s+device$")) { throw 'Unsafe inventory' }
}
function Wait-Capture($reader,$file,$pattern) {
    $clock = [Diagnostics.Stopwatch]::StartNew()
    do {
        if ($reader.HasExited -or $clock.Elapsed.TotalSeconds -gt 10) { throw "Capture incomplete: $pattern" }
        if (Select-String -Path $file -Pattern $pattern -Quiet) { return }
        Start-Sleep -Milliseconds 100
    } while ($true)
}

function Assert-ColdTrace($lines,$scenario,$simPid,$count) {
    $activity = @($lines -cmatch 'am_proc_(start|died): .*com\.spotify\.music[,\]]')
    $ipc = @($lines -cmatch "N3IPC\s*: $scenario ")
    if ($activity.Count -ne 2 -or
        $activity[0] -cnotmatch "am_proc_start: \[0,$simPid,\d+,com\.spotify\.music," -or
        $activity[1] -cnotmatch "am_proc_died: \[0,$simPid,com\.spotify\.music," -or
        $ipc.Count -ne $count -or $count -lt 2 -or
        ($lines -match 'unexpected EOF|chatty\s*:|dropped \d+ lines')) { throw 'Incomplete trace' }
    $phases = @($lines -cmatch "N3Phase\s*: $scenario stimulus|am_proc_(start|died): .*com\.spotify\.music[,\]]|N3IPC\s*: $scenario ")
    if ($phases.Count -ne $count+3 -or $phases[0] -notmatch 'stimulus$' -or
        $phases[1] -cne $activity[0] -or $phases[-1] -cne $activity[1]) { throw 'Incomplete trace' }
    for ($i=1; $i -le $count; $i++) {
        if ($ipc[$i-1] -cnotmatch "N3IPC\s*: $scenario $i read (\d+) (\d+)$" -or
            [long]$Matches[2] -lt [long]$Matches[1]) { throw 'Incomplete trace' }
    }
}

function Invoke-Cold($scenario) {
    $id = [guid]::NewGuid().ToString()
    $file = "$root/app/build/$scenario-$id.log"
    $copy = $null
    $reader = New-Object Diagnostics.Process
    $reader.StartInfo.FileName = $adb
    $reader.StartInfo.Arguments = "-P 5041 -s $Serial logcat -b events -b main -v monotonic -T 1 N3Phase:I N3IPC:I am_proc_start:I am_proc_died:I *:S"
    $reader.StartInfo.UseShellExecute = $false
    $reader.StartInfo.CreateNoWindow = $true
    $reader.StartInfo.RedirectStandardOutput = $true
    $sink = [IO.FileStream]::new($file,'CreateNew','Write','ReadWrite',1)
    try {
        if (!$reader.Start()) { throw 'Capture start' }
        $copy = $reader.StandardOutput.BaseStream.CopyToAsync($sink)
        Invoke-Target shell log -t N3Phase $id
        Wait-Capture $reader $file $id
        $dirs = @(Invoke-Target shell run-as $app ls -a .)
        if ($dirs -cnotcontains '.') { throw 'Cache inaccessible' }
        if ($dirs -ccontains 'no_backup') {
            $files = @(Invoke-Target shell run-as $app ls -a no_backup)
            if ($files -cnotcontains '.' -or $files -ccontains 'spotify-track.bin') { throw 'Cache not verified empty' }
        }
        "$scenario boot=$(Invoke-Target shell cat /proc/sys/kernel/random/boot_id) profile=$scratch cache=absent capture=$file"
        $result = Invoke-Target shell am instrument -w -r -e scenario $scenario "$driver/.Probe"
        $result
        Assert-Result $result
        $simPid = Invoke-Target shell pidof $sim
        if ("$simPid" -notmatch '^\d+$' -or !($result -cmatch "^$scenario stream=$simPid/") -or
            ($result -join " " ) -cnotmatch ' exchanges=(\d+) ') { throw 'Missing process or IPC identity' }
        $count = [int]$Matches[1]
        Confirm-Target
        Invoke-Target shell am $c.Reset $sim
        Wait-Capture $reader $file "am_proc_died: \[0,$simPid,com\.spotify\.music,"
        $after = Invoke-Target shell ps -A
        if (!$after -or ($after -match 'com\.spotify\.music')) { throw 'Stop not confirmed' }
        Invoke-Target shell log -t N3Phase "end-$id"
        Wait-Capture $reader $file "end-$id"
        Assert-ColdTrace (Get-Content $file) $scenario $simPid $count
    } finally {
        try {
            if ($copy) {
                if (!$reader.HasExited) { $reader.Kill() }
                $reader.WaitForExit()
                $copy.Wait()
            }
        } finally { $sink.Dispose(); $reader.Dispose() }
        Get-FileHash $file
    }
}

function Assert-Result($lines) {
    if (@($lines -cmatch '^N3_PASS$').Count -ne 1 -or
        @($lines -cmatch '^INSTRUMENTATION_CODE:').Count -ne 1 -or
        !($lines -cmatch '^INSTRUMENTATION_CODE: -1$') -or
        ($lines -match 'INSTRUMENTATION_FAILED|INSTRUMENTATION_ABORTED')) { throw 'Probe failed' }
}
Assert-Target $Serial 1 $c.Avd $c.Api 1
if ($Refusals) {
    $header = 'List of devices attached'
    $active = "$Serial device"
    Assert-Inventory @($header) $false
    Assert-Inventory @($header,$active) $true
    Assert-Result @('N3_PASS','INSTRUMENTATION_CODE: -1')
    $sample = @('N3Phase: SC-01 stimulus','am_proc_start: [0,42,10123,com.spotify.music,activity]',
        'N3IPC: SC-01 1 read 10 12','N3IPC: SC-01 2 read 20 24','am_proc_died: [0,42,com.spotify.music,0]')
    Assert-ColdTrace $sample SC-01 42 2
    'VALID controls'
    foreach ($case in @(
        { Assert-ColdTrace $sample[0..3] SC-01 42 2 },
        { Assert-ColdTrace $sample SC-01 41 2 },
        { Assert-ColdTrace $sample[0,1,3,2,4] SC-01 42 2 },
        { Assert-ColdTrace $sample[0,1,2,4] SC-01 42 2 },
        { Assert-Target phone 1 $c.Avd $c.Api 1 },
        { Assert-Target $Serial 0 $c.Avd $c.Api 1 },
        { Assert-Target $Serial 1 other $c.Api 1 },
        { Assert-Target $Serial 1 $c.Avd 34 1 },
        { Assert-Target $Serial 1 $c.Avd $c.Api 0 },
        { Assert-Identity ('A'*64) ('B'*64) },
        { Assert-Target emulator-5558 1 $c.Avd $c.Api 1 },
        { Assert-Inventory @($header,'phone device') $false },
        { Assert-Inventory @($header,$active,'phone offline') $true },
        { Assert-Inventory @($header,"$Serial offline") $true },
        { Assert-Result @('INSTRUMENTATION_CODE: -1') },
        { Assert-Result @('N3_PASS','INSTRUMENTATION_CODE: 0') },
        { Assert-Result @('N3_PASS','N3_PASS','INSTRUMENTATION_CODE: -1') }
    )) {
        try { & $case } catch {
            if ($_.Exception.Message -notin 'Unauthorized target','Unknown APK','Unsafe inventory','Probe failed','Incomplete trace') { throw }
            "REFUSED $case"
            continue
        }
        throw "Unsafe acceptance $case"
    }
    return
}
if ($c.Avd -cne 'MediaRouteur_API35' -or $c.Reset -cne 'force-stop' -or
    $c.Options -match 'wipe|writable') { throw 'Unexpected profile' }
function Invoke-Target {
    $out = & $adb -s $Serial @args
    if ($LASTEXITCODE) { throw "ADB $args : $out" }
    $out
}
function Confirm-Target {
    $devices = & $adb devices
    if ($LASTEXITCODE) { throw 'ADB inventory' }
    Assert-Inventory $devices $true
    $name = @(Invoke-Target emu avd name | Where-Object { $_ })
    if ($name.Count -ne 2 -or $name[1] -cne 'OK') { throw "Ambiguous AVD $name" }
    Assert-Target $Serial (Invoke-Target shell getprop ro.kernel.qemu) $name[0] `
        (Invoke-Target shell getprop ro.build.version.sdk) (Invoke-Target shell getprop sys.boot_completed)
    if ((Invoke-Target shell getprop ro.build.version.release) -cne $c.Release -or
        (Invoke-Target shell getprop ro.product.cpu.abi) -cne 'x86_64' -or
        (Invoke-Target shell am get-current-user) -ne '0') { throw 'Wrong system' }
}
function Get-InstalledHash($pkg) {
    $paths = @(Invoke-Target shell pm path $pkg)
    if ($paths.Count -ne 1 -or $paths[0] -cnotmatch '^package:(/data/app/[\w./=~-]+/base.apk)$') {
        throw "Unexpected paths $paths"
    }
    $line = Invoke-Target shell sha256sum $Matches[1]
    ($line -split ' ')[0].ToUpperInvariant()
}
$env:ANDROID_AVD_HOME = "$root/$($c.Home)"
$cfg = Get-Content "$env:ANDROID_AVD_HOME/$($c.Avd).avd/config.ini"
$source = Get-Content "$env:ANDROID_HOME/$($c.Image)/source.properties"
if ($cfg -cnotcontains "hw.device.name=$($c.Profile)" -or
    $cfg -cnotcontains "image.sysdir.1=$($c.Image)\" -or
    $source -cnotcontains "Pkg.Revision=$($c.Revision)") { throw 'AVD config mismatch' }
$timer = [Diagnostics.Stopwatch]::StartNew()
function Invoke-Profile($scenario) {
    $process = $null
    $timer.Restart()
    try {
        $devices = & $adb devices
        Assert-Inventory $devices $false
        if ($LASTEXITCODE -or
            ([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners().Port -contains [int]$Serial.Split('-')[1])) {
            throw 'Port already in use'
        }
        $port = $Serial.Split('-')[1]
        # Clone only the T-052 hardware definition. Never copy or wipe existing user data.
        $scratch = Join-Path "$root/app/build" ([guid]::NewGuid().ToString())
        $profile = Join-Path $scratch "$($c.Avd).avd"
        New-Item -ItemType Directory -Path $profile -Force | Out-Null
        Copy-Item "$env:ANDROID_AVD_HOME/$($c.Avd).avd/config.ini" $profile
        @('avd.ini.encoding=UTF-8',"path=$profile","target=android-$($c.Api)") |
            Set-Content "$scratch/$($c.Avd).ini" -Encoding ASCII
        $env:ANDROID_AVD_HOME = $scratch
        $process = Start-Process "$env:ANDROID_HOME/emulator/emulator.exe" -WindowStyle Hidden -PassThru `
            -ArgumentList "-avd $($c.Avd) -port $port $($c.Options)"
        do {
            if ($process.HasExited -or $timer.Elapsed.TotalSeconds -gt 180) { throw 'Boot failed' }
            Start-Sleep -Seconds 1
            $boot = ''
            if ((& $adb devices) -match "^$Serial\s+device$") {
                $boot = & $adb -s $Serial shell getprop sys.boot_completed
            }
        } until ($boot -eq '1')
        Confirm-Target
        "$($c.Name) $Serial $($c.Avd) $(Invoke-Target shell getprop ro.build.fingerprint)"
        Show-Time boot
        $inventory = @(Invoke-Target shell pm list packages -u)
        if ($inventory -cnotcontains 'package:android' -or ($inventory -notmatch '^package:[\w.]+$')) {
            throw 'Incomplete inventory'
        }
        foreach ($pkg in $packages.Keys) {
            if ($inventory -ccontains "package:$pkg") {
                Assert-Identity $hashes[$pkg] (Get-InstalledHash $pkg)
            }
        }
        foreach ($pkg in $packages.Keys) {
            Confirm-Target
            if ($inventory -cnotcontains "package:$pkg") {
                Invoke-Target install -R $packages[$pkg]
            }
            Assert-Identity $hashes[$pkg] (Get-InstalledHash $pkg)
            "verified $pkg $($hashes[$pkg])"
        }
        $listener = "$app/$app.infra.SessionAccessService"
        Invoke-Target shell am start -W -n "$app/.exposition.MainActivity"
        Invoke-Target shell cmd notification allow_listener $listener 0
        Invoke-Target shell appops set $app SYSTEM_ALERT_WINDOW allow
        $deadline = (Get-Date).AddSeconds(30)
        do {
            Start-Sleep -Milliseconds 500
            $access = Invoke-Target shell dumpsys notification | Select-String 'com.androidmediarouter.app/.*SessionAccessService'
        } until ($access -or (Get-Date) -gt $deadline)
        $overlay = Invoke-Target shell appops get $app SYSTEM_ALERT_WINDOW
        "$access $overlay"
        if (!$access -or "$overlay" -notmatch 'SYSTEM_ALERT_WINDOW: allow') {
            throw 'Prerequisites'
        }
        Show-Time preparation
        # Each case owns a fresh disposable AVD.
        Confirm-Target
        Assert-Identity $hashes[$sim] (Get-InstalledHash $sim)
        Invoke-Target shell am $c.Reset $sim
        Invoke-Target shell am start -W -n "$app/.exposition.MainActivity"
        do {
            if ($timer.Elapsed.TotalSeconds -gt 40) { throw 'Setup timeout' }
            Invoke-Target shell uiautomator dump /sdcard/n3.xml
            [xml]$ui = Invoke-Target shell cat /sdcard/n3.xml
            $button = $ui.SelectSingleNode("//node[@package='$app' and @enabled='true' and @class='android.widget.Button' and (@text='TERMINER LA CONFIGURATION' or @text='Terminer la configuration')]")
            if (!$button) { $ui.SelectNodes("//node[@package='$app']").text }
        } until ($button)
        if ($button.bounds -notmatch '^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$') { throw 'Button bounds' }
        Invoke-Target shell input tap ([int](([int]$Matches[1]+[int]$Matches[3])/2)) ([int](([int]$Matches[2]+[int]$Matches[4])/2))
        Invoke-Target shell input keyevent HOME
        $deadline = (Get-Date).AddSeconds(10)
        do {
            $front = Invoke-Target shell dumpsys activity activities | Select-String 'mResumedActivity:|topResumedActivity='
        } until ("$front" -match 'nexuslauncher' -or (Get-Date) -gt $deadline)
        if ("$front" -notmatch 'nexuslauncher') { throw 'HOME not confirmed' }
        "$front"
        $running = Invoke-Target shell ps -A
        if (!$running -or ($running -match 'com\.spotify\.music')) { throw 'Simulator running' }
        Show-Time "reset no simulator process"
        if ($Cold) {
            Invoke-Cold $scenario
            return
        }
        $result = Invoke-Target shell am instrument -w -r "$driver/.Probe"
        $result
        Show-Time scenarios
        Invoke-Target logcat -d MediaRouter:I AndroidRuntime:E '*:S' | Select-Object -Last 40
        Show-Time evidence
        Assert-Result $result
    } finally {
        if ($process -and $process.HasExited) { throw 'Unexpected emulator exit' }
        if ($process) {
            Confirm-Target
            Invoke-Target emu kill
            if (!$process.WaitForExit(20000)) { throw 'Emulator shutdown timeout' }
            if ([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners().Port -contains [int]$port) {
                throw 'Emulator port still in use'
            }
            if ((Get-Item $scratch).Parent.FullName -eq "$root\app\build" -and
                (Split-Path $scratch -Leaf) -match '^[a-f0-9-]{36}$') {
                Remove-Item -LiteralPath $scratch -Recurse -Force
                "cleaned $scratch port=$port"
            }
        }
    }
}

function Show-Time($phase) {
    "$phase ms=$($timer.ElapsedMilliseconds)"
    $timer.Restart()
}
Push-Location $root
try {
    & powershell.exe -NoProfile -File app/build.ps1 -ApkName (Split-Path $c.Product -Leaf)
    if ($LASTEXITCODE) { throw 'Production build' }
    & tests/gradlew.bat -p tests --console=plain :n3:driver:assembleDebug :n3:simulator:assembleDebug
    if ($LASTEXITCODE) { throw 'Gradle' }
    Show-Time build
    $hashes = @{}
    foreach ($pkg in $packages.Keys) {
        $apk = $packages[$pkg]
        $badging = & "$tools/aapt.exe" dump badging $apk
        if ($LASTEXITCODE -or !$badging[0].StartsWith("package: name='$pkg' ")) { throw "Package $pkg" }
        & "$tools/apksigner.bat" verify --print-certs $apk
        if ($LASTEXITCODE) { throw "Signature $pkg" }
        $hashes[$pkg] = (Get-FileHash $apk).Hash
    }
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [IO.Compression.ZipFile]::OpenRead((Resolve-Path $c.Product).Path)
    try {
        $entries = @($archive.Entries | Where-Object FullName -Like '*.dex')
        if ($entries.Count -ne 1) { throw 'Unexpected DEX count' }
        $buffer = New-Object IO.MemoryStream
        $entries[0].Open().CopyTo($buffer)
        $dex = [Text.Encoding]::ASCII.GetString($buffer.ToArray())
        if ($dex -notmatch 'Lcom/androidmediarouter/app/' -or
            $dex -match 'L(com/spotify/|com/androidmediarouter/testdriver/|org/junit/)') {
            throw 'Production DEX'
        }
        'Production DEX OK'
    } finally { $archive.Dispose() }
    Show-Time verification
    $homeAvd = $env:ANDROID_AVD_HOME
    $cases = if ($Cold) { 'SC-01','SC-02' } else { 'Witness' }
    foreach ($scenario in $cases) {
        $env:ANDROID_AVD_HOME = $homeAvd
        Invoke-Profile $scenario
    }
} finally {
    if ($homeAvd) { $env:ANDROID_AVD_HOME = $homeAvd }
    Pop-Location
}
