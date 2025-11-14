# Script para configurar Firebase - SpotFinder
$jsonPath = "C:\Users\file_\Downloads\spotfinder-notification-firebase-adminsdk-fbsvc-c7480c322a.json"

Write-Host "Configurando Firebase..." -ForegroundColor Cyan

# Leer el archivo JSON
$fileContent = Get-Content -Path $jsonPath -Raw

# Convertir a Base64
$bytes = [System.Text.Encoding]::UTF8.GetBytes($fileContent)
$base64 = [System.Convert]::ToBase64String($bytes)

# Configurar la variable de entorno
[System.Environment]::SetEnvironmentVariable("FIREBASE_ADMIN_CONFIG", $base64, "User")

Write-Host "✅ Variable de entorno FIREBASE_ADMIN_CONFIG configurada correctamente" -ForegroundColor Green
Write-Host ""
Write-Host "IMPORTANTE: Debes reiniciar IntelliJ IDEA completamente para que tome la variable." -ForegroundColor Yellow
Write-Host ""
Write-Host "Presiona Enter para continuar..."
Read-Host

