# 🎯 COMANDOS LISTOS PARA COPIAR Y PEGAR

## VERIFICAR ESTADO DE FIREBASE

### Opción 1: Navegador
```
http://localhost:8080/api/v1/notifications/test/status
```

### Opción 2: PowerShell
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/test/status" | ConvertTo-Json -Depth 10
```

### Opción 3: CMD (usando curl)
```cmd
curl http://localhost:8080/api/v1/notifications/test/status
```

### Opción 4: Script automatizado
```powershell
.\test-firebase.ps1 -StatusOnly
```

---

## ENVIAR NOTIFICACIÓN DE PRUEBA

### PowerShell (con tu token)
```powershell
$body = @{
    deviceToken = "TU_TOKEN_AQUI"
    title = "Prueba SpotFinder"
    message = "Hola! Esta es una notificación de prueba"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/test/send" -Method POST -Body $body -ContentType "application/json" | ConvertTo-Json -Depth 10
```

### CMD (usando curl)
```cmd
curl -X POST http://localhost:8080/api/v1/notifications/test/send ^
  -H "Content-Type: application/json" ^
  -d "{\"deviceToken\":\"TU_TOKEN_AQUI\",\"title\":\"Prueba\",\"message\":\"Hola\"}"
```

### Script automatizado
```powershell
.\test-firebase.ps1 -Token "TU_TOKEN_AQUI"
```

---

## OBTENER AYUDA DE CONFIGURACIÓN

### Navegador
```
http://localhost:8080/api/v1/notifications/test/help
```

### PowerShell
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/test/help" | ConvertTo-Json -Depth 10
```

---

## VERIFICAR VARIABLE DE ENTORNO (Windows)

### PowerShell
```powershell
[System.Environment]::GetEnvironmentVariable("FIREBASE_ADMIN_CONFIG", "User")
```

Si está configurada, verás una cadena larga en Base64.

---

## ABRIR DOCUMENTACIÓN SWAGGER

### Navegador
```
http://localhost:8080/swagger-ui.html
```

---

## VERIFICAR SI EL BACKEND ESTÁ CORRIENDO

### PowerShell
```powershell
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/test/status"
    Write-Host "✅ Backend está corriendo" -ForegroundColor Green
} catch {
    Write-Host "❌ Backend NO está corriendo" -ForegroundColor Red
}
```

---

## REGISTRAR TOKEN FCM EN EL BACKEND

### PowerShell (simular registro desde app móvil)
```powershell
$token = @{
    token = "tu_token_fcm_del_dispositivo"
    userId = 1
    deviceType = "ANDROID"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/tokens" -Method POST -Body $token -ContentType "application/json" -Headers @{Authorization="Bearer TU_JWT_TOKEN"}
```

---

## LISTAR TODOS LOS TOKENS FCM DE UN USUARIO

### PowerShell
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/tokens/user/1" -Headers @{Authorization="Bearer TU_JWT_TOKEN"} | ConvertTo-Json -Depth 10
```

---

## EJEMPLOS DE TOKENS FCM PARA TESTING

### Token simulado (no enviará notificación real):
```
fakeToken123456789abcdefghijklmnopqrstuvwxyz
```

### Token real Android (ejemplo de formato):
```
eF4tCxJpRJ2:APA91bGt9F-Rk7XzjH3KsV8LmN2QqP5wR9tYuIoPzX4cVbNmQwEr...
```

### Token real iOS (ejemplo de formato):
```
d7f3a8b9c5e1f2d4a6b8c0e2f4d6b8a0c2e4f6d8b0a2c4e6f8d0b2a4c6e8f0d2...
```

### Token real Web (ejemplo de formato):
```
BJjWH7vG3Pz8kY2nL4qX9mV6sT1rF5dC8pK3hN9bQ7wE2xZ0oA4yI6uR8tL1gH...
```

---

## COMANDOS DE DIAGNÓSTICO

### Verificar puerto 8080 está en uso (PowerShell)
```powershell
Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
```

### Ver procesos Java corriendo
```powershell
Get-Process -Name java -ErrorAction SilentlyContinue
```

### Ver logs del backend (si guardaste en archivo)
```powershell
Get-Content -Path app.out -Tail 50
```

---

## FLUJO COMPLETO DE PRUEBA

### 1. Verificar backend
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/test/status"
```

### 2. Si Firebase está configurado, enviar notificación
```powershell
.\test-firebase.ps1 -Token "tu_token"
```

### 3. Verificar logs del backend
Revisa la consola de IntelliJ IDEA para ver:
```
✅ Notificación enviada exitosamente. ID: ...
```

---

## REINICIAR EL BACKEND

### Desde IntelliJ IDEA
```
1. Presiona Ctrl+F2 (Stop)
2. Espera a que termine
3. Presiona Shift+F10 (Run)
```

### Desde terminal (si lo ejecutaste con Maven)
```cmd
# Detener: Ctrl+C
# Iniciar:
mvnw.cmd spring-boot:run
```

---

## LIMPIAR Y RECOMPILAR

### PowerShell
```powershell
.\mvnw.cmd clean install -DskipTests
```

---

## TIPS ÚTILES

### Ver todas las variables de entorno
```powershell
[System.Environment]::GetEnvironmentVariables("User")
```

### Buscar Firebase en variables
```powershell
[System.Environment]::GetEnvironmentVariables("User") | Where-Object { $_ -match "FIREBASE" }
```

### Formatear JSON bonito
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/test/status" | ConvertTo-Json -Depth 10
```

---

## ✅ COMANDO MÁS RÁPIDO (1 LÍNEA)

Para verificar Firebase:
```powershell
(Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/test/status").message
```

Debería mostrar:
```
✅ Firebase configurado correctamente
```

---

## 🎯 COMANDO PARA COMPARTIR RESULTADOS

Guardar estado en archivo:
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/notifications/test/status" | ConvertTo-Json -Depth 10 | Out-File firebase-status.json
```

---

¡Copia y pega cualquiera de estos comandos para probar Firebase! 🚀

