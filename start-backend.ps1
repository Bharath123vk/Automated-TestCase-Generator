# Script to start the Spring Boot backend
param(
    [string]$DbPassword = ""
)

if ($DbPassword -ne "") {
    $env:SPRING_DATASOURCE_PASSWORD = $DbPassword
}

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "Starting Hybrid Static Analysis AI Test Generator Backend" -ForegroundColor Cyan
Write-Host "Connecting to PostgreSQL at localhost:5432/hybrid_test_gen" -ForegroundColor Yellow
Write-Host "==========================================================" -ForegroundColor Cyan

Set-Location -Path "backend"
mvn spring-boot:run
