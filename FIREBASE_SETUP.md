# 🔥 Configuración de Firebase para Notificaciones Push

## 🎯 Objetivo
Configurar Firebase Cloud Messaging (FCM) en el backend de SpotFinder para enviar notificaciones push a dispositivos móviles.

---

## 📋 PASOS RÁPIDOS

### 1️⃣ Crear proyecto en Firebase

1. Accede a: **https://console.firebase.google.com/**
2. Haz clic en **"Agregar proyecto"**
3. Nombra tu proyecto: `spotfinder-app`
4. Espera a que se complete la creación

### 2️⃣ Obtener credenciales Admin SDK

1. En Firebase Console, haz clic en el **ícono de engranaje ⚙️** (Configuración del proyecto)
2. Ve a la pestaña **"Cuentas de servicio"**
3. Busca la sección **"Firebase Admin SDK"**
4. Haz clic en **"Generar nueva clave privada"**
5. Confirma y descarga el archivo JSON

```
⚠️ IMPORTANTE: Guarda este archivo en un lugar seguro
   Nunca lo subas a GitHub o lo compartas públicamente
```

### 3️⃣ Configurar en el backend

#### Opción A: Usar el script automatizado (Recomendado) ✨

```powershell
# En PowerShell, ejecuta desde la raíz del proyecto:
.\configure-firebase.ps1
```

El script te pedirá la ruta del archivo JSON y configurará automáticamente la variable de entorno.

#### Opción B: Manual

1. Convierte el JSON a Base64:
   ```powershell
   $fileContent = Get-Content -Path "ruta\al\archivo.json" -Raw
   $bytes = [System.Text.Encoding]::UTF8.GetBytes($fileContent)
   $base64 = [System.Convert]::ToBase64String($bytes)
   [System.Environment]::SetEnvironmentVariable("FIREBASE_ADMIN_CONFIG", $base64, "User")
   ```

2. Reinicia IntelliJ IDEA completamente

### 4️⃣ Verificar configuración

1. Ejecuta tu aplicación Spring Boot
2. Revisa los logs, deberías ver:
   ```
   ✅ Firebase inicializado correctamente desde variable de entorno.
   ```

3. Verifica con la API:
   ```
   GET http://localhost:8080/api/v1/health/firebase
   ```

   Respuesta esperada:
   ```json
   {
     "status": "active",
     "configured": true,
     "projectId": "spotfinder-app",
     "message": "✅ Firebase configurado correctamente"
   }
   ```

---

## 🧪 PROBAR NOTIFICACIONES

### 1. Verificar estado de Firebase

```bash
GET http://localhost:8080/api/v1/notifications/test/status
```

### 2. Enviar notificación de prueba

```bash
POST http://localhost:8080/api/v1/notifications/test/send
Content-Type: application/json

{
  "deviceToken": "TU_TOKEN_FCM",
  "title": "Prueba SpotFinder",
  "message": "¡Hola! Esta es una notificación de prueba"
}
```

### 3. Obtener instrucciones detalladas

```bash
GET http://localhost:8080/api/v1/notifications/test/help
```

---

## 📱 OBTENER TOKEN DEL DISPOSITIVO

### Para Android (Kotlin/Java)
```kotlin
FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
    if (task.isSuccessful) {
        val token = task.result
        println("FCM Token: $token")
    }
}
```

### Para iOS (Swift)
```swift
Messaging.messaging().token { token, error in
  if let token = token {
    print("FCM Token: \(token)")
  }
}
```

### Para Flutter
```dart
final fcmToken = await FirebaseMessaging.instance.getToken();
print('FCM Token: $fcmToken');
```

### Para Web
```javascript
import { getToken } from "firebase/messaging";

const token = await getToken(messaging);
console.log('FCM Token:', token);
```

---

## 🔍 ENDPOINTS DISPONIBLES

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/api/v1/health` | GET | Estado general del backend |
| `/api/v1/health/database` | GET | Estado de la base de datos |
| `/api/v1/health/firebase` | GET | Estado de Firebase |
| `/api/v1/notifications/test/status` | GET | Estado detallado de FCM |
| `/api/v1/notifications/test/send` | POST | Enviar notificación de prueba |
| `/api/v1/notifications/test/help` | GET | Ayuda de configuración |

---

## ❌ PROBLEMAS COMUNES

### Problema: Variable de entorno no encontrada

**Síntoma:**
```
⚠️ Firebase no configurado: Variable FIREBASE_ADMIN_CONFIG no encontrada.
```

**Solución:**
1. Verifica que configuraste la variable: `echo %FIREBASE_ADMIN_CONFIG%` en CMD
2. Reinicia IntelliJ IDEA **completamente**
3. Vuelve a ejecutar la aplicación

---

### Problema: Error de decodificación Base64

**Síntoma:**
```
❌ Error al inicializar Firebase: IllegalArgumentException
```

**Solución:**
1. Verifica que el Base64 no tenga espacios ni saltos de línea
2. Regenera el Base64 usando el script `configure-firebase.ps1`

---

### Problema: Token de dispositivo inválido

**Síntoma:**
```
invalid-registration-token
```

**Solución:**
1. Verifica que el token del dispositivo sea correcto
2. Asegúrate de que la app móvil esté configurada con el mismo proyecto de Firebase
3. Los tokens pueden expirar, genera uno nuevo

---

### Problema: Límite de mensajes excedido

**Síntoma:**
```
message-rate-exceeded
```

**Solución:**
- Firebase tiene límites de tasa para mensajes
- Espera unos minutos antes de enviar más notificaciones
- En producción, implementa una cola de mensajes

---

## 🔐 SEGURIDAD

### ✅ Hacer (DO)

- ✅ Usar variables de entorno para credenciales
- ✅ Agregar `*firebase*.json` a `.gitignore`
- ✅ Rotar las claves periódicamente
- ✅ Usar servicios de secretos en producción (AWS Secrets Manager, Azure Key Vault)
- ✅ Validar tokens de dispositivo antes de enviar

### ❌ No Hacer (DON'T)

- ❌ Guardar JSON de credenciales en el código
- ❌ Commitear archivos de credenciales al repositorio
- ❌ Compartir claves privadas públicamente
- ❌ Usar la misma clave en múltiples ambientes
- ❌ Exponer endpoints sin autenticación en producción

---

## 📊 ESTRUCTURA DEL PROYECTO

```
notifications/
├── application/
│   └── service/
│       └── NotificationService.java         # Servicio de negocio
├── domain/
│   ├── model/
│   │   └── NotificationMessage.java         # Modelo de dominio
│   └── repository/
│       └── NotificationRepository.java      # Interface del repositorio
├── infrastructure/
│   └── FirebaseNotificationSender.java      # Implementación con Firebase
└── interfaces/
    └── rest/
        ├── NotificationController.java      # API principal
        └── NotificationTestController.java  # API de pruebas
```

---

## 🚀 SIGUIENTES PASOS

1. **Configurar app móvil**: Agrega Firebase a tu aplicación Android/iOS
2. **Implementar registro de tokens**: Guarda los tokens de dispositivos en la BD
3. **Crear notificaciones automáticas**: 
   - Reserva confirmada
   - Espacio disponible
   - Pago procesado
   - Recordatorios
4. **Notificaciones segmentadas**: Enviar a grupos de usuarios
5. **Análisis**: Tracking de entrega y apertura de notificaciones

---

## 📚 RECURSOS ADICIONALES

- [Documentación oficial de Firebase Cloud Messaging](https://firebase.google.com/docs/cloud-messaging)
- [Admin SDK para Java](https://firebase.google.com/docs/admin/setup)
- [Best practices FCM](https://firebase.google.com/docs/cloud-messaging/best-practices)
- [Límites y cuotas](https://firebase.google.com/docs/cloud-messaging/concept-options#throttling)

---

## 📞 SOPORTE

Si tienes problemas:

1. Verifica los logs de la aplicación
2. Prueba los endpoints de health check
3. Revisa la consola de Firebase para errores
4. Consulta la documentación oficial

---

**Última actualización**: 2025-11-10

¡Listo! Tu backend ahora puede enviar notificaciones push a dispositivos móviles. 🎉

