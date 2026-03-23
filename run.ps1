$ErrorActionPreference = "Stop"

$MavenVersion = "3.9.12"
$MavenUrl = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MavenVersion/apache-maven-$MavenVersion-bin.zip"
$ToolsDir = Join-Path $PSScriptRoot ".tools"
$MavenDir = Join-Path $ToolsDir "apache-maven-$MavenVersion"
$MavenBin = Join-Path $MavenDir "bin"
$MvnCmd = Join-Path $MavenBin "mvn.cmd"

# Create tools directory
if (!(Test-Path $ToolsDir)) {
    New-Item -ItemType Directory -Path $ToolsDir | Out-Null
}

# Download and Install Maven if missing
if (!(Test-Path $MvnCmd)) {
    Write-Host "Maven not found. Downloading Maven $MavenVersion..." -ForegroundColor Cyan
    $ZipPath = Join-Path $ToolsDir "maven.zip"
    
    try {
        Invoke-WebRequest -Uri $MavenUrl -OutFile $ZipPath
    } catch {
        Write-Error "Failed to download Maven. check your internet connection."
        exit 1
    }

    Write-Host "Extracting Maven..." -ForegroundColor Cyan
    Expand-Archive -Path $ZipPath -DestinationPath $ToolsDir -Force
    Remove-Item $ZipPath
} else {
    Write-Host "Maven found at $MavenDir" -ForegroundColor Green
}

# Add Maven to PATH for this session
$env:Path = "$MavenBin;$env:Path"

# verification
& $MvnCmd -version

# Run the project
Write-Host "Building and Running ShadowDesk..." -ForegroundColor Cyan
& $MvnCmd clean javafx:run
