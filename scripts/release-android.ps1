# Builds the Google Play upload file (Exsy-<version>.aab) signed with YOUR upload key.
# Run from the project folder:   powershell -ExecutionPolicy Bypass -File scripts\release-android.ps1
# Add -Apk to also make a signed APK you can install on a phone directly.
param([switch]$Apk)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Set-Location $root

# 1. The upload key must exist – a bundle signed with the debug key is rejected by Google Play
$props = Join-Path $root 'android\keystore.properties'
if (-not (Test-Path $props)) {
  Write-Host "No android\keystore.properties – create your upload key first (docs\LAUNCH.md, step 4)." -ForegroundColor Red
  exit 1
}
$store = (Get-Content $props | Where-Object { $_ -match '^storeFile=' }) -replace '^storeFile=', ''
if (-not (Test-Path $store)) { Write-Host "Key file not found: $store" -ForegroundColor Red; exit 1 }

# 2. Java from Android Studio, if JAVA_HOME is not set
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = 'G:\AndroidStudio\jbr' }

# 3. Copy the web app into www/ and into the Android project
$version = (Get-Content package.json -Raw | ConvertFrom-Json).version
Write-Host "Building Exsy $version ..." -ForegroundColor Cyan
npm run android:sync
if ($LASTEXITCODE -ne 0) { exit 1 }

# 4. Build the signed bundle (and APK if asked)
Push-Location android
$tasks = @('bundleRelease'); if ($Apk) { $tasks += 'assembleRelease' }
.\gradlew.bat @tasks
$ok = $LASTEXITCODE
Pop-Location
if ($ok -ne 0) { Write-Host 'Build failed.' -ForegroundColor Red; exit 1 }

# 5. Put the results in apk\ with the version in the name
New-Item -ItemType Directory -Force apk | Out-Null
Copy-Item android\app\build\outputs\bundle\release\app-release.aab "apk\Exsy-$version.aab" -Force
if ($Apk) { Copy-Item android\app\build\outputs\apk\release\app-release.apk "apk\Exsy-$version.apk" -Force }
Write-Host "Done: apk\Exsy-$version.aab  (upload this file in Play Console)" -ForegroundColor Green
