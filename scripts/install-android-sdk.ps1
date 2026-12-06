# Installs the documented Android SDK packages on a Windows runner.
#
# The windows-latest image ships the Android SDK (ANDROID_HOME, cmdline-tools, accepted licenses)
# but not always the compile SDK this multi-module build needs, because the build configures the
# Android modules even when only a native task runs. sdkmanager.bat is resolved directly instead of
# relying on PATH, so a missing tool fails with a clear message, and its output is kept in
# .ci-diagnostics for triage.
Set-StrictMode -Version Latest

$sdkRoot = if ($env:ANDROID_SDK_ROOT) {
    $env:ANDROID_SDK_ROOT
} elseif ($env:ANDROID_HOME) {
    $env:ANDROID_HOME
} else {
    throw 'No Android SDK root: neither ANDROID_SDK_ROOT nor ANDROID_HOME is set.'
}

$cmdlineTools = Join-Path $sdkRoot 'cmdline-tools'
$sdkManager = Get-ChildItem -Path $cmdlineTools -Filter 'sdkmanager.bat' -Recurse -ErrorAction SilentlyContinue |
    Select-Object -First 1
if (-not $sdkManager) {
    throw "sdkmanager.bat was not found under $cmdlineTools."
}

$logDirectory = '.ci-diagnostics'
New-Item -ItemType Directory -Force -Path $logDirectory | Out-Null
$logFile = Join-Path $logDirectory 'android-sdk.txt'

$answers = ('y' + [Environment]::NewLine) * 20
$answers | & $sdkManager.FullName --licenses | Tee-Object -FilePath $logFile
if ($LASTEXITCODE -ne 0) {
    throw "sdkmanager --licenses failed with exit code $LASTEXITCODE."
}

& $sdkManager.FullName 'platform-tools' 'platforms;android-37.1' 'build-tools;36.0.0' |
    Tee-Object -FilePath $logFile -Append
if ($LASTEXITCODE -ne 0) {
    throw "sdkmanager failed with exit code $LASTEXITCODE."
}

$platform = Join-Path $sdkRoot 'platforms\android-37.1'
if (-not (Test-Path $platform)) {
    throw "platforms;android-37.1 is missing from $sdkRoot."
}

if ($env:GITHUB_ENV) {
    foreach ($name in 'ANDROID_HOME', 'ANDROID_SDK_ROOT') {
        if (-not [Environment]::GetEnvironmentVariable($name)) {
            [System.IO.File]::AppendAllText($env:GITHUB_ENV, "$name=$sdkRoot`n")
        }
    }
}
