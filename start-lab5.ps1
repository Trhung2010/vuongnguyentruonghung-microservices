# Script khoi dong toan bo he thong FastShip Microservices (Lab 05)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "1. Khoi dong Docker containers (MySQL, SQL Server, RabbitMQ)..." -ForegroundColor Cyan
Set-Location $root
& "C:\Program Files\Docker\Docker\resources\bin\docker.exe" compose up -d

Write-Host "2. Cho SQL Server init va RabbitMQ san sang..." -ForegroundColor Cyan
Start-Sleep -Seconds 15

$services = @(
    @{ Name = "customer-service"; Path = "$root\backend\customer-service" },
    @{ Name = "delivery-service"; Path = "$root\backend\delivery-service" },
    @{ Name = "driver-service"; Path = "$root\backend\driver-service" },
    @{ Name = "assignment-service"; Path = "$root\backend\assignment-service" },
    @{ Name = "payment-service"; Path = "$root\backend\payment-service" }
)

foreach ($svc in $services) {
    Write-Host "3. Khoi dong $($svc.Name)..." -ForegroundColor Green
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$($svc.Path)'; .\mvnw.cmd spring-boot:run"
}

Write-Host "4. Khoi dong Frontend ReactJS (http://localhost:5173)..." -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\frontend'; `$env:Path = 'C:\Program Files\nodejs;' + `$env:Path; npm.cmd run dev"

Write-Host "Hoan tat! Truy cap:" -ForegroundColor Yellow
Write-Host " - Frontend Client: http://localhost:5173/"
Write-Host " - Frontend Admin : http://localhost:5173/admin"
Write-Host " - RabbitMQ UI    : http://localhost:15672 (guest / guest)"
