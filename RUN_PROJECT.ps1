# Smart Timetable System - Project Runner
# This script sets up and runs the entire project

Write-Host "=================================" -ForegroundColor Cyan
Write-Host "🎓 SMART TIMETABLE SYSTEM" -ForegroundColor Green
Write-Host "Project Runner Script" -ForegroundColor Green
Write-Host "=================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Check Java Installation
Write-Host "✓ Step 1: Checking Java Installation..." -ForegroundColor Yellow
$javaVersion = java -version 2>&1
if ($javaVersion -match "23") {
    Write-Host "✅ Java 23 found" -ForegroundColor Green
} else {
    Write-Host "❌ Java not found or wrong version" -ForegroundColor Red
    exit
}

Write-Host ""
Write-Host "✓ Step 2: Checking MySQL..." -ForegroundColor Yellow
Write-Host "⚠️  Please ensure MySQL is running (Service: MySQL80)" -ForegroundColor Yellow
Write-Host "    Command: net start MySQL80 (if not running)" -ForegroundColor Gray
Write-Host ""

# Step 2: Check Tomcat
Write-Host "✓ Step 3: Checking Apache Tomcat..." -ForegroundColor Yellow
$tomcatPath = "C:\apache-tomcat-9.0.117"
if (Test-Path $tomcatPath) {
    Write-Host "✅ Tomcat 9.0.117 found at $tomcatPath" -ForegroundColor Green
} else {
    Write-Host "❌ Tomcat not found" -ForegroundColor Red
    exit
}

Write-Host ""
Write-Host "✓ Step 4: Checking Project Files..." -ForegroundColor Yellow
$projectPath = "c:\apache-tomcat-9.0.117\webapps\SmartTimeTable"
if (Test-Path $projectPath) {
    Write-Host "✅ SmartTimeTable project found" -ForegroundColor Green
} else {
    Write-Host "❌ Project not found" -ForegroundColor Red
    exit
}

Write-Host ""
Write-Host "=================================" -ForegroundColor Cyan
Write-Host "📋 PROJECT SETUP SUMMARY" -ForegroundColor Cyan
Write-Host "=================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "✅ Java 23 - READY" -ForegroundColor Green
Write-Host "✅ Tomcat 9.0.117 - READY" -ForegroundColor Green
Write-Host "⚠️  MySQL 8.0 - PLEASE START" -ForegroundColor Yellow
Write-Host "✅ Project Files - READY" -ForegroundColor Green
Write-Host ""

Write-Host "=================================" -ForegroundColor Cyan
Write-Host "🚀 STARTING TOMCAT SERVER" -ForegroundColor Cyan
Write-Host "=================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Navigating to: $tomcatPath\bin" -ForegroundColor Cyan
Write-Host ""

# Navigate to Tomcat bin directory
Set-Location "$tomcatPath\bin"

Write-Host "Starting Apache Tomcat 9.0.117..." -ForegroundColor Green
Write-Host ""

# Check if catalina.bat exists
if (Test-Path "catalina.bat") {
    Write-Host "Executing: catalina.bat run" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "=================================" -ForegroundColor Green
    Write-Host "🟢 TOMCAT STARTING..." -ForegroundColor Green
    Write-Host "=================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Wait for: 'Server startup in XXXX ms'" -ForegroundColor Yellow
    Write-Host ""
    
    # Run Tomcat in foreground
    & .\catalina.bat run
} else {
    Write-Host "❌ catalina.bat not found" -ForegroundColor Red
    exit
}
