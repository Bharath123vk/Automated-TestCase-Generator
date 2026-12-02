# Script to start the Vite + React frontend dashboard
Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "Starting Frontend Dashboard (React + Vite + Tailwind CSS)" -ForegroundColor Cyan
Write-Host "URL: http://localhost:5173" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Cyan

Set-Location -Path "frontend"
npm run dev
