# ========================================
# Script para Configurar Firebase en SpotFinder
# ========================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  CONFIGURACION DE FIREBASE" -ForegroundColor Cyan
Write-Host "  SpotFinder Backend" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar si existe el archivo JSON
$jsonFile = Read-Host "Ingresa la ruta completa del archivo JSON de Firebase (por ejemplo: C:\Downloads\firebase-admin.json)"

if (-not (Test-Path $jsonFile)) {
    Write-Host "❌ ERROR: El archivo no existe: $jsonFile" -ForegroundColor Red
    Write-Host ""
    Write-Host "Pasos para obtener el archivo:" -ForegroundColor Yellow
    Write-Host "1. Ve a https://console.firebase.google.com/" -ForegroundColor Yellow
    Write-Host "2. Selecciona tu proyecto" -ForegroundColor Yellow
    Write-Host "3. Ve a Configuración > Cuentas de servicio" -ForegroundColor Yellow
    Write-Host "4. Haz clic en 'Generar nueva clave privada'" -ForegroundColor Yellow
    Write-Host "5. Descarga el archivo JSON y vuelve a ejecutar este script" -ForegroundColor Yellow
    Read-Host "Presiona Enter para salir"
    exit
}

Write-Host "✅ Archivo encontrado" -ForegroundColor Green
Write-Host ""

# Leer el contenido del archivo
try {
    $fileContent = Get-Content -Path $jsonFile -Raw
    Write-Host "✅ Archivo leído correctamente" -ForegroundColor Green
} catch {
    Write-Host "❌ ERROR al leer el archivo: $_" -ForegroundColor Red
    Read-Host "Presiona Enter para salir"
    exit
}

# Convertir a Base64
try {
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($fileContent)
    $base64 = [System.Convert]::ToBase64String($bytes)
    Write-Host "✅ Archivo convertido a Base64" -ForegroundColor Green
} catch {
    Write-Host "❌ ERROR al convertir a Base64: $_" -ForegroundColor Red
    Read-Host "Presiona Enter para salir"
    exit
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  OPCIONES DE CONFIGURACION" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. Configurar variable de entorno del usuario (Recomendado)" -ForegroundColor Yellow
Write-Host "2. Guardar en archivo de texto" -ForegroundColor Yellow
Write-Host "3. Mostrar en pantalla (solo para copiar manualmente)" -ForegroundColor Yellow
Write-Host ""

$opcion = Read-Host "Selecciona una opción (1-3)"

switch ($opcion) {
    "1" {
        # Configurar variable de entorno
        try {
            [System.Environment]::SetEnvironmentVariable("FIREBASE_ADMIN_CONFIG", $base64, "User")
            Write-Host ""
            Write-Host "========================================" -ForegroundColor Green
            Write-Host "  ✅ CONFIGURACION EXITOSA" -ForegroundColor Green
            Write-Host "========================================" -ForegroundColor Green
            Write-Host ""
            Write-Host "Variable de entorno configurada:" -ForegroundColor Green
            Write-Host "  Nombre: FIREBASE_ADMIN_CONFIG" -ForegroundColor White
            Write-Host "  Alcance: Usuario actual" -ForegroundColor White
            Write-Host ""
            Write-Host "⚠️ IMPORTANTE:" -ForegroundColor Yellow
            Write-Host "1. Cierra completamente IntelliJ IDEA" -ForegroundColor Yellow
            Write-Host "2. Vuelve a abrirlo" -ForegroundColor Yellow
            Write-Host "3. Ejecuta tu aplicación" -ForegroundColor Yellow
            Write-Host ""
            Write-Host "Deberías ver este mensaje en los logs:" -ForegroundColor Cyan
            Write-Host "  '✅ Firebase inicializado correctamente desde variable de entorno.'" -ForegroundColor White
        } catch {
            Write-Host "❌ ERROR al configurar variable de entorno: $_" -ForegroundColor Red
        }
    }
    "2" {
        # Guardar en archivo
        $outputFile = Join-Path $PSScriptRoot "firebase_base64.txt"
        try {
            $base64 | Out-File -FilePath $outputFile -Encoding ASCII -NoNewline
            Write-Host ""
            Write-Host "✅ Base64 guardado en: $outputFile" -ForegroundColor Green
            Write-Host ""
            Write-Host "Para configurar manualmente:" -ForegroundColor Yellow
            Write-Host "1. Abre el archivo firebase_base64.txt" -ForegroundColor Yellow
            Write-Host "2. Copia todo el contenido" -ForegroundColor Yellow
            Write-Host "3. Ejecuta en PowerShell:" -ForegroundColor Yellow
            Write-Host "   [System.Environment]::SetEnvironmentVariable('FIREBASE_ADMIN_CONFIG', 'PEGA_AQUI_EL_BASE64', 'User')" -ForegroundColor Cyan
        } catch {
            Write-Host "❌ ERROR al guardar archivo: $_" -ForegroundColor Red
        }
    }
    "3" {
        # Mostrar en pantalla
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host "  BASE64 (Copia el contenido completo)" -ForegroundColor Cyan
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host ""
        Write-Host $base64 -ForegroundColor White
        Write-Host ""
        Write-Host "Para configurar, ejecuta en PowerShell:" -ForegroundColor Yellow
        Write-Host "[System.Environment]::SetEnvironmentVariable('FIREBASE_ADMIN_CONFIG', 'PEGA_AQUI_EL_BASE64', 'User')" -ForegroundColor Cyan
    }
    default {
        Write-Host "❌ Opción inválida" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  VERIFICACION" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Después de reiniciar IntelliJ IDEA, verifica con:" -ForegroundColor Yellow
Write-Host "  http://localhost:8080/api/v1/health/firebase" -ForegroundColor Cyan
Write-Host ""

Read-Host "Presiona Enter para salir"

