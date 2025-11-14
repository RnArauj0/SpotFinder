# 🔥 GUÍA COMPLETA: PRUEBAS DE FIREBASE

## 🎯 Objetivo
Verificar que Firebase Cloud Messaging (FCM) está correctamente configurado y puede enviar notificaciones push.

---

## ✅ PREREQUISITOS

Antes de probar, asegúrate de:
1. ✅ Firebase está configurado (variable de entorno `FIREBASE_ADMIN_CONFIG`)
2. ✅ IntelliJ IDEA fue reiniciado después de configurar Firebase
3. ✅ El backend está ejecutándose sin errores
4. ✅ Ves el mensaje: `✅ Firebase inicializado correctamente`

---

## 🧪 MÉTODO 1: VERIFICAR ESTADO DE FIREBASE (Sin token)

### Opción A: Desde el navegador

Simplemente abre tu navegador y ve a:
```
http://localhost:8080/api/v1/notifications/test/status
```

### Opción B: Desde PowerShell/CMD

```powershell
curl http://localhost:8080/api/v1/notifications/test/status
```

### Respuesta esperada si está configurado:

```json
{
  "status": "active",
  "configured": true,
  "projectId": "spotfinder-notification",
  "appName": "[DEFAULT]",
  "message": "✅ Firebase configurado correctamente",
  "ready": true
}
```

### Respuesta si NO está configurado:

```json
{
  "status": "disabled",
  "configured": false,
  "message": "⚠️ Firebase no está configurado",
  "instructions": {
    "step1": "Descarga el archivo JSON de Firebase Console",
    "step2": "Ejecuta: configure-firebase.ps1 en la raíz del proyecto",
    "step3": "Reinicia IntelliJ IDEA completamente",
    "step4": "Vuelve a ejecutar la aplicación"
  }
}
```

---

## 🧪 MÉTODO 2: ENVIAR NOTIFICACIÓN DE PRUEBA (Requiere token)

### ⚠️ IMPORTANTE: Necesitas un token FCM

Para enviar una notificación real, necesitas el **token FCM** de un dispositivo (móvil, web, etc.).

### ¿Cómo obtener un token FCM?

#### Opción 1: App móvil Android/iOS
Tu app móvil debe obtener el token usando el SDK de Firebase:

**Android (Kotlin):**
```kotlin
FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
    if (task.isSuccessful) {
        val token = task.result
        println("FCM Token: $token")
        // Envía este token a tu backend
    }
}
```

**iOS (Swift):**
```swift
Messaging.messaging().token { token, error in
    if let token = token {
        print("FCM Token: \(token)")
        // Envía este token a tu backend
    }
}
```

#### Opción 2: Firebase Console (Prueba sin app)
1. Ve a Firebase Console
2. Ve a **Cloud Messaging**
3. Haz clic en **"Enviar tu primer mensaje"**
4. En lugar de enviar desde la consola, puedes usar el **token de prueba** que te proporciona

#### Opción 3: Token simulado (solo para verificar que el endpoint funciona)
Usa un token falso para ver si el endpoint responde correctamente (no enviará notificación real):
```
fakeToken123456789abcdefghijklmnopqrstuvwxyz
```

---

### 🚀 Enviar notificación desde PowerShell/CMD

```powershell
curl -X POST http://localhost:8080/api/v1/notifications/test/send `
  -H "Content-Type: application/json" `
  -d '{
    "deviceToken": "TU_TOKEN_FCM_AQUI",
    "title": "Prueba SpotFinder",
    "message": "¡Hola! Esta es una notificación de prueba desde el backend"
  }'
```

### 🚀 Enviar notificación desde Postman

1. **Método:** POST
2. **URL:** `http://localhost:8080/api/v1/notifications/test/send`
3. **Headers:**
   ```
   Content-Type: application/json
   ```
4. **Body (raw JSON):**
   ```json
   {
     "deviceToken": "TU_TOKEN_FCM_AQUI",
     "title": "Prueba SpotFinder",
     "message": "¡Hola! Esta es una notificación de prueba"
   }
   ```

### Respuesta esperada (éxito):

```json
{
  "success": true,
  "message": "✅ Notificación enviada correctamente",
  "sent": {
    "title": "Prueba SpotFinder",
    "body": "¡Hola! Esta es una notificación de prueba",
    "timestamp": "2025-11-11T05:50:00.123Z"
  }
}
```

### Respuesta si hay error:

```json
{
  "success": false,
  "message": "❌ Error al enviar notificación: Invalid registration token",
  "error": "FirebaseMessagingException"
}
```

**Errores comunes:**
- `Invalid registration token` - Token inválido o expirado
- `Registration token not registered` - Token ya no está registrado (app desinstalada)
- `Firebase not configured` - Firebase no está inicializado

---

## 🧪 MÉTODO 3: USAR SWAGGER UI (Interfaz Visual)

### Paso 1: Abre Swagger UI
```
http://localhost:8080/swagger-ui.html
```

### Paso 2: Busca la sección "Notifications Test"

### Paso 3: Prueba el endpoint de estado
1. Expande **GET** `/api/v1/notifications/test/status`
2. Haz clic en **"Try it out"**
3. Haz clic en **"Execute"**
4. Verás la respuesta abajo

### Paso 4: Prueba enviar notificación
1. Expande **POST** `/api/v1/notifications/test/send`
2. Haz clic en **"Try it out"**
3. Edita el JSON con tu token:
   ```json
   {
     "deviceToken": "tu_token_fcm_real",
     "title": "Prueba desde Swagger",
     "message": "Funciona!"
   }
   ```
4. Haz clic en **"Execute"**
5. Revisa la respuesta

---

## 🧪 MÉTODO 4: PRUEBA COMPLETA CON APP MÓVIL

### Flujo completo:

#### 1. Registra el token FCM en el backend

**Endpoint:** `POST /api/v1/notifications/tokens`

**Request:**
```json
{
  "token": "token_fcm_de_tu_app",
  "userId": 1,
  "deviceType": "ANDROID"
}
```

#### 2. Crea una reserva de prueba

**Endpoint:** `POST /api/v1/reservations`

**Request:**
```json
{
  "driverId": 1,
  "parkingId": 1,
  "parkingSpotId": "uuid-del-spot",
  "startTime": "2025-11-11T10:00:00",
  "endTime": "2025-11-11T12:00:00"
}
```

#### 3. Verifica que llegue la notificación

El backend **automáticamente** enviará una notificación al propietario del parking.

---

## 📊 TABLA DE ENDPOINTS DE PRUEBA

| Endpoint | Método | Requiere Token | Descripción |
|----------|--------|----------------|-------------|
| `/api/v1/notifications/test/status` | GET | ❌ No | Verifica si Firebase está configurado |
| `/api/v1/notifications/test/send` | POST | ✅ Sí | Envía notificación de prueba |
| `/api/v1/notifications/test/help` | GET | ❌ No | Muestra ayuda de configuración |

---

## 🔍 VERIFICAR LOGS EN EL BACKEND

Cuando envíes una notificación, busca estos logs en la consola de IntelliJ:

### Si la notificación se envió correctamente:
```
✅ Notificación enviada exitosamente. ID: projects/spotfinder/messages/0:1699999999999999%123456
   Título: Prueba SpotFinder
   Mensaje: ¡Hola! Esta es una notificación de prueba
```

### Si hay un error:
```
❌ Error al enviar notificación via Firebase:
   Código de error: invalid-argument
   Mensaje: The registration token is not a valid FCM registration token
   El token del dispositivo es inválido o ya no está registrado.
```

---

## ⚠️ PROBLEMAS COMUNES Y SOLUCIONES

### 1. Firebase no está configurado
**Error:** `Firebase no está configurado`

**Solución:**
1. Verifica que la variable de entorno existe:
   ```powershell
   [System.Environment]::GetEnvironmentVariable("FIREBASE_ADMIN_CONFIG", "User")
   ```
2. Si está vacía, ejecuta: `.\setup-firebase-env.ps1`
3. **Reinicia IntelliJ IDEA completamente**
4. Ejecuta la aplicación nuevamente

---

### 2. Token inválido
**Error:** `Invalid registration token`

**Solución:**
- Verifica que el token es correcto (sin espacios)
- El token debe ser de tu app móvil/web que use Firebase
- Los tokens expiran, obtén uno nuevo de tu app

---

### 3. App no recibe la notificación
**Posibles causas:**

✅ **Backend dice que envió correctamente:**
- Verifica que la app tenga permisos de notificaciones
- Verifica que la app esté en foreground/background (algunas requieren configuración especial)
- Revisa los logs de la app móvil

✅ **Firebase Console:**
- Ve a Firebase Console > Cloud Messaging
- Verifica el historial de mensajes

---

## 🎯 PRUEBA RÁPIDA (5 MINUTOS)

### Sin app móvil (solo verificar configuración):

```bash
# 1. Verifica estado
curl http://localhost:8080/api/v1/notifications/test/status

# 2. Verifica respuesta
# Debe decir: "configured": true
```

### Con app móvil:

```bash
# 1. Obtén token de tu app móvil
# (imprime en logs de la app)

# 2. Envía notificación de prueba
curl -X POST http://localhost:8080/api/v1/notifications/test/send \
  -H "Content-Type: application/json" \
  -d '{
    "deviceToken": "token_de_tu_app",
    "title": "Test",
    "message": "Funciona!"
  }'

# 3. Verifica en tu móvil
# Debe aparecer la notificación
```

---

## ✅ CHECKLIST DE VERIFICACIÓN

### Backend:
- [ ] Aplicación inicia sin errores
- [ ] Log dice: `✅ Firebase inicializado correctamente`
- [ ] Endpoint `/api/v1/notifications/test/status` devuelve `"configured": true`

### Notificación de prueba:
- [ ] Endpoint `/api/v1/notifications/test/send` devuelve `"success": true`
- [ ] Logs muestran: `✅ Notificación enviada exitosamente`
- [ ] Dispositivo móvil/web recibe la notificación

### Integración completa:
- [ ] Al crear reserva, se envía notificación al propietario
- [ ] Al actualizar reserva, se envía notificación
- [ ] Los tokens FCM se guardan en la base de datos

---

## 📚 RECURSOS ADICIONALES

### Firebase Console:
```
https://console.firebase.google.com/
```

### Documentación Firebase Cloud Messaging:
```
https://firebase.google.com/docs/cloud-messaging
```

### Test de tokens:
```
https://fcm.googleapis.com/fcm/send
```

---

## 🎉 CONCLUSIÓN

Si el endpoint `/api/v1/notifications/test/status` dice **"configured": true**, entonces Firebase está correctamente configurado.

Para probar envío real de notificaciones, necesitas:
1. Una app móvil/web con Firebase SDK
2. El token FCM de esa app
3. Enviar notificación al endpoint `/api/v1/notifications/test/send`

**¡Firebase está listo para usar en producción!** 🚀

