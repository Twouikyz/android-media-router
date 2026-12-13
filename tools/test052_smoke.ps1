[CmdletBinding()]
param(
    [Parameter(Mandatory)]
    [ValidatePattern('^emulator-[0-9]+$')]
    [string]$Serial
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$adb = 'C:\Android\platform-tools\adb.exe'
$application = Join-Path $root 'app\build\test052_reference.apk'
$work = Join-Path $root 'app\build\test052_smoke'

function Invoke-EmulatorAdb {
    & $adb -s $Serial @args
    if ($LASTEXITCODE -ne 0) { throw "ADB failed ($LASTEXITCODE)" }
}

$api = (Invoke-EmulatorAdb shell getprop ro.build.version.sdk).Trim()
$boot = (Invoke-EmulatorAdb shell getprop sys.boot_completed).Trim()
$virtual = (Invoke-EmulatorAdb shell getprop ro.kernel.qemu).Trim()
$name = Invoke-EmulatorAdb emu avd name
if ($api -ne '35' -or $boot -ne '1' -or $virtual -ne '1' -or $name -notcontains 'MediaRouteur_API35') {
    throw 'Expected the fully booted MediaRouteur_API35 emulator'
}

New-Item -ItemType Directory -Force -Path "$work\src", "$work\res\values", "$work\assets" | Out-Null
@'
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.androidmediarouter.smoke">
    <uses-sdk android:minSdkVersion="35" android:targetSdkVersion="35" />
    <application android:debuggable="true" />
    <instrumentation android:name=".Smoke" android:targetPackage="com.androidmediarouter.app" />
</manifest>
'@ | Set-Content -Encoding Ascii "$work\AndroidManifest.xml"
'<resources><string name="smoke_name">Environment smoke</string></resources>' |
    Set-Content -Encoding Ascii "$work\res\values\strings.xml"
@'
package com.androidmediarouter.smoke;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;

public final class Smoke extends Instrumentation {
    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            Context target = getTargetContext();
            if (Build.VERSION.SDK_INT != 35 || !"com.androidmediarouter.app".equals(target.getPackageName())
                    || target.getPackageManager().getPackageInfo(target.getPackageName(), 0).getLongVersionCode() != 6) {
                throw new IllegalStateException("Unexpected API, target package or version");
            }
            result.putString("result", "V15_SMOKE_PASS");
            finish(Activity.RESULT_OK, result);
        } catch (Exception error) {
            result.putString("result", error.toString());
            finish(Activity.RESULT_CANCELED, result);
        }
    }
}
'@ | Set-Content -Encoding Ascii "$work\src\Smoke.java"

$build = Get-Content -Raw (Join-Path $root 'app\build.ps1')
$build.Replace("`$keystore = Join-Path `$output 'debug.jks'",
    "`$keystore = (Resolve-Path (Join-Path `$PSScriptRoot '..\debug.jks')).Path") |
    Set-Content -Encoding UTF8 "$work\build.ps1"
& powershell.exe -NoProfile -File "$work\build.ps1" -ApkName test052_instrumentation.apk
if ($LASTEXITCODE -ne 0) { throw 'Instrumentation APK build failed' }

Invoke-EmulatorAdb install -r $application
Invoke-EmulatorAdb install -r "$work\build\test052_instrumentation.apk"
$result = Invoke-EmulatorAdb shell am instrument -w -r com.androidmediarouter.smoke/.Smoke
$result
if ($result -notcontains 'INSTRUMENTATION_RESULT: result=V15_SMOKE_PASS' -or
    $result -notcontains 'INSTRUMENTATION_CODE: -1') {
    throw 'Instrumentation did not confirm success'
}
