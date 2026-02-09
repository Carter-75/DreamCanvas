# DreamCanvas - PowerShell Build and Release Script
# This script builds AAB/APK files, increments version, manages backups, and pushes to Git

param(
    [switch]$Force,
    [switch]$SkipGit,
    [string]$AndroidSdkPath = ""
)

# Set execution policy for this session
Set-ExecutionPolicy -ExecutionPolicy Bypass -Scope Process -Force

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "   DreamCanvas - Build and Release" -ForegroundColor Cyan  
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Confirmation prompt (unless -Force is used)
if (-not $Force) {
    Write-Host "This script will:" -ForegroundColor Yellow
    Write-Host "- Clean and rebuild the project" -ForegroundColor Yellow
    Write-Host "- Increment version code and name" -ForegroundColor Yellow
    Write-Host "- Generate signed Release AAB and APK" -ForegroundColor Yellow
    Write-Host "- Backup previous builds" -ForegroundColor Yellow
    Write-Host "- Commit and push changes to Git (unless -SkipGit)" -ForegroundColor Yellow
    Write-Host ""
    $confirm = Read-Host "Do you want to continue? (Y/N)"
    if ($confirm -ne "Y" -and $confirm -ne "y") {
        Write-Host "Build cancelled by user." -ForegroundColor Red
        exit 0
    }
}

Write-Host ""
Write-Host "Starting build process..." -ForegroundColor Green
Write-Host ""

# Set variables
$RootDir = (Resolve-Path (Join-Path $PSScriptRoot ".." )).Path
$BuildOutputDir = Join-Path $RootDir "builds"
$BackupDir = Join-Path $BuildOutputDir "backup"
$AppDir = Join-Path $RootDir "app"
$AabSource = Join-Path $AppDir "build\outputs\bundle\release\app-release.aab"
$ApkSource = Join-Path $AppDir "build\outputs\apk\release\app-release.apk"
$LocalPropertiesFile = Join-Path $RootDir "local.properties"

# Create timestamp for logs/backup
$timestamp = Get-Date -Format "yyyy-MM-dd_HH-mm-ss"

Write-Host "[INFO] Build started at $timestamp" -ForegroundColor Cyan
Write-Host "[INFO] Root directory: $RootDir" -ForegroundColor Cyan
Write-Host ""

# Function to Write colored output
function Write-Status {
    param(
        [string]$Message,
        [string]$Type = "INFO"
    )
    
    $color = switch ($Type) {
        "SUCCESS" { "Green" }
        "ERROR" { "Red" }
        "WARNING" { "Yellow" }
        "INFO" { "Cyan" }
        default { "White" }
    }
    
    Write-Host "[$Type] $Message" -ForegroundColor $color
}

# Check if builds directory exists and backup if needed
if (Test-Path $BuildOutputDir) {
    Write-Status "Previous builds found, creating backup..." "INFO"
    
    # Create backup directory if it doesn't exist
    if (-not (Test-Path $BackupDir)) {
        New-Item -Path $BackupDir -ItemType Directory -Force | Out-Null
        Write-Status "Created backup directory: $BackupDir" "INFO"
    }
    
    # Backup existing AAB file
    $existingAab = Join-Path $BuildOutputDir "app-release.aab"
    if (Test-Path $existingAab) {
        Write-Status "Backing up previous AAB file..." "INFO"
        $backupAab = Join-Path $BackupDir "app-release-backup.aab"
        Copy-Item $existingAab $backupAab -Force
        Write-Status "AAB backup created" "SUCCESS"
    }
    
    # Backup existing APK file
    $existingApk = Join-Path $BuildOutputDir "app-release.apk"
    if (Test-Path $existingApk) {
        Write-Status "Backing up previous APK file..." "INFO"
        $backupApk = Join-Path $BackupDir "app-release-backup.apk"
        Copy-Item $existingApk $backupApk -Force
        Write-Status "APK backup created" "SUCCESS"
    }
}
else {
    Write-Status "No previous builds found, creating fresh builds directory..." "INFO"
    New-Item -Path $BuildOutputDir -ItemType Directory -Force | Out-Null
    Write-Status "Created builds directory: $BuildOutputDir" "SUCCESS"
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "        STEP 1: CLEANING PROJECT" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

# Clean build directories
Write-Status "Cleaning build directories..." "INFO"

$paths = @(
    "$AppDir\build",
    "$RootDir\build"
)

foreach ($path in $paths) {
    if (Test-Path $path) {
        Remove-Item $path -Recurse -Force -ErrorAction SilentlyContinue
        Write-Status "Cleared $path" "INFO"
    }
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "        STEP 2: ANDROID SDK CHECK" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

# Check if local.properties exists
if (-not (Test-Path $LocalPropertiesFile)) {
    Write-Status "local.properties file not found!" "WARNING"
    Write-Status "Please ensure Android SDK path is set." "ERROR"
    # Logic to find SDK can be added here similar to Doomlings script if needed
}
else {
    Write-Status "local.properties file found" "SUCCESS"
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "        STEP 3: VERSION MANAGEMENT" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

Write-Status "Automatically incrementing version numbers..." "INFO"

# Function to increment version number with smart semantic versioning
function Update-Version {
    param(
        [string]$CurrentVersion
    )
    
    if ($CurrentVersion -match '^(\d+)\.(\d+)$') {
        # Convert "1.0" -> "1.0.0" for logic consistency if needed, or just handle 2 parts
        $major = [int]$matches[1]
        $minor = [int]$matches[2]
        $patch = 0
        
        $minor++
        
        return "$major.$minor"
    }
    elseif ($CurrentVersion -match '^(\d+)\.(\d+)\.(\d+)$') {
        $major = [int]$matches[1]
        $minor = [int]$matches[2]  
        $patch = [int]$matches[3]
        
        $patch++
        return "$major.$minor.$patch"
    }
    else {
        Write-Status "Invalid version format: $CurrentVersion, defaulting to 1.1" "WARNING"
        return "1.1"
    }
}

# Update app/build.gradle.kts version
$BuildGradlePath = Join-Path $AppDir "build.gradle.kts"
if (Test-Path $BuildGradlePath) {
    Write-Status "Updating version in build.gradle.kts..." "INFO"
    
    $gradleContent = Get-Content $BuildGradlePath -Raw
    
    # Extract current versionCode and versionName
    if ($gradleContent -match 'versionCode\s*=\s*(\d+)') {
        $currentVersionCode = [int]$matches[1]
        $newVersionCode = $currentVersionCode + 1
        $gradleContent = $gradleContent -replace 'versionCode\s*=\s*\d+', "versionCode = $newVersionCode"
        Write-Status "Updated versionCode: $currentVersionCode -> $newVersionCode" "SUCCESS"
    }
    else {
        Write-Status "Could not find versionCode pattern in build.gradle.kts" "WARNING"
    }
    
    if ($gradleContent -match 'versionName\s*=\s*"([^"]+)"') {
        $currentVersionName = $matches[1]
        $newVersionName = Update-Version $currentVersionName
        $gradleContent = $gradleContent -replace 'versionName\s*=\s*"[^"]+"', "versionName = `"$newVersionName`""
        Write-Status "Updated versionName: $currentVersionName -> $newVersionName" "SUCCESS"
    }
    else {
        Write-Status "Could not find versionName pattern in build.gradle.kts" "WARNING"
    }
    
    # Write back to file
    Set-Content -Path $BuildGradlePath -Value $gradleContent -NoNewline
}
else {
    Write-Status "build.gradle.kts not found at $BuildGradlePath" "ERROR"
    exit 1
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "        STEP 4: BUILDING ANDROID FILES" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

# Navigate to Root directory
Push-Location $RootDir
Write-Status "Current directory: $RootDir" "INFO"

# Clean Android project
Write-Status "Cleaning Gradle project..." "INFO"
& .\gradlew clean
if ($LASTEXITCODE -ne 0) {
    Write-Status "Gradle clean had issues, continuing..." "WARNING"
}

# Build Release AAB
Write-Status "Building Release AAB..." "INFO"
& .\gradlew bundleRelease
if ($LASTEXITCODE -ne 0) {
    Write-Status "AAB build failed" "ERROR"
    Pop-Location
    Read-Host "Press Enter to exit"
    exit 1
}
Write-Status "AAB build completed" "SUCCESS"

# Build Release APK
Write-Status "Building Release APK..." "INFO"
& .\gradlew assembleRelease
$apkFailed = $LASTEXITCODE -ne 0
if ($apkFailed) {
    Write-Status "APK build failed, continuing with AAB only..." "WARNING"
}
else {
    Write-Status "APK build completed" "SUCCESS"
}

# Navigate back
Pop-Location

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "        STEP 5: COPYING BUILD FILES" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

# Copy AAB file
if (Test-Path $AabSource) {
    Write-Status "Copying AAB file to builds directory..." "INFO"
    $aabDest = Join-Path $BuildOutputDir "app-release.aab"
    Copy-Item $AabSource $aabDest -Force
    Write-Status "AAB file copied successfully" "SUCCESS"
}
else {
    Write-Status "AAB file not found at: $AabSource" "ERROR"
}

# Copy APK file (if build succeeded)
if (-not $apkFailed) {
    if (Test-Path $ApkSource) {
        Write-Status "Copying APK file to builds directory..." "INFO"
        $apkDest = Join-Path $BuildOutputDir "app-release.apk"
        Copy-Item $ApkSource $apkDest -Force
        Write-Status "APK file copied successfully" "SUCCESS"
    }
    else {
        Write-Status "APK file not found, only AAB will be available" "WARNING"
    }
}
else {
    Write-Status "APK build failed, only AAB available" "INFO"
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "        STEP 6: CREATING BUILD INFO" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

# Create build info file
$buildInfoFile = Join-Path $BuildOutputDir "build-info.txt"
    
# Re-read gradle content to get new version if needed, or use $newVersionName variable
    
$buildInfo = @"
Build Information
==================
Build Date: $timestamp
Version Code: $newVersionCode
Version Name: $newVersionName

Files Generated:
- app-release.aab (Android App Bundle)
$(if (-not $apkFailed) { "- app-release.apk (Android Package)" } else { "- APK build failed, only AAB available" })
"@

Set-Content -Path $buildInfoFile -Value $buildInfo -Encoding UTF8
Write-Status "Build info created: $buildInfoFile" "SUCCESS"

# Git operations (if not skipped)
if (-not $SkipGit) {
    Write-Host ""
    Write-Host "================================================" -ForegroundColor Cyan
    Write-Host "        STEP 7: GIT OPERATIONS" -ForegroundColor Cyan
    Write-Host "================================================" -ForegroundColor Cyan

    # Configure Git user (if not already configured)
    Write-Status "Configuring Git user..." "INFO"
    & git config user.name "Carter" 2>$null
    & git config user.email "ph75nix@proton.me" 2>$null
   
    # Add all changes
    Write-Status "Adding files to Git..." "INFO"
    & git add .
    if ($LASTEXITCODE -ne 0) {
        Write-Status "Git add failed" "ERROR"
        Read-Host "Press Enter to exit"
        exit 1
    }
    Write-Status "Files added to Git" "SUCCESS"

    # Commit changes
    Write-Status "Committing changes..." "INFO"
    $commitMessage = "build: Release $newVersionName ($newVersionCode) - $timestamp"
    
    & git commit -m $commitMessage
    if ($LASTEXITCODE -ne 0) {
        Write-Status "No changes to commit or commit failed" "INFO"
    }

    # Push changes
    Write-Status "Pushing to remote repository..." "INFO"
    & git push origin main
    if ($LASTEXITCODE -ne 0) {
        Write-Status "Git push failed - you may need to authenticate manually" "WARNING"
        Write-Status "You can run 'git push origin main' manually later" "INFO"
    }
    else {
        Write-Status "Changes pushed to remote repository" "SUCCESS"
    }
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "               BUILD SUMMARY" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Status "Build completed successfully!" "SUCCESS"
Write-Host ""
Write-Host "Build Output Location: " -NoNewline -ForegroundColor White
Write-Host $BuildOutputDir -ForegroundColor Yellow
Write-Host ""
Write-Host "Files Generated:" -ForegroundColor White

$aabPath = Join-Path $BuildOutputDir "app-release.aab"
$apkPath = Join-Path $BuildOutputDir "app-release.apk"

if (Test-Path $aabPath) {
    Write-Host "  ✓ app-release.aab (Android App Bundle)" -ForegroundColor Green
}
else {
    Write-Host "  ✗ app-release.aab (FAILED)" -ForegroundColor Red
}

if (Test-Path $apkPath) {
    Write-Host "  ✓ app-release.apk (Android Package)" -ForegroundColor Green
}
else {
    Write-Host "  ✗ app-release.apk (Not generated)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Build completed at: $(Get-Date)" -ForegroundColor Cyan
