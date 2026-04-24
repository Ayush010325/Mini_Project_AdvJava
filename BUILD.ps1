# Smart Timetable System - Build Script
# This script compiles all Java source files into WEB-INF/classes

Write-Host "=================================" -ForegroundColor Cyan
Write-Host "🛠️ COMPILING PROJECT..." -ForegroundColor Green
Write-Host "=================================" -ForegroundColor Cyan

$tomcatLib = "C:\apache-tomcat-9.0.117\lib\servlet-api.jar"
$projectLib = "WEB-INF/lib/mysql-connector-j-9.6.0.jar"
$outDir = "WEB-INF/classes"

if (!(Test-Path $outDir)) {
    New-Item -ItemType Directory -Path $outDir
}

Write-Host "Compiling source files from src to $outDir..." -ForegroundColor Yellow

$javaFiles = Get-ChildItem -Path src -Filter *.java -Recurse
$total = $javaFiles.Count
$count = 0

foreach ($file in $javaFiles) {
    $count++
    Write-Host "[$count/$total] Compiling $($file.Name)..." -ForegroundColor Gray
    javac -d $outDir -cp "$tomcatLib;$projectLib;src" $file.FullName
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ Error compiling $($file.Name)" -ForegroundColor Red
        exit $LASTEXITCODE
    }
}

Write-Host ""
Write-Host "✅ Compilation Successful!" -ForegroundColor Green
Write-Host "All classes saved to $outDir" -ForegroundColor Green
