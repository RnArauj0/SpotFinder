package com.spotfinder.backend.v1.notifications.interfaces.rest;

import com.google.firebase.FirebaseApp;
import com.spotfinder.backend.v1.notifications.application.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para probar el servicio de notificaciones Firebase
 * Útil durante desarrollo y configuración inicial
 */
@RestController
@RequestMapping("/api/v1/notifications/test")
@Tag(name = "Notifications Test", description = "Endpoints para probar Firebase Cloud Messaging")
public class NotificationTestController {

    private final NotificationService notificationService;

    public NotificationTestController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * DTO para enviar notificación de prueba
     */
    public record TestNotificationRequest(
            String deviceToken,
            String title,
            String message
    ) {}

    /**
     * Endpoint para verificar si Firebase está configurado
     * GET /api/v1/notifications/test/status
     */
    @GetMapping("/status")
    @Operation(summary = "Verificar estado de Firebase",
               description = "Verifica si Firebase está correctamente configurado y listo para enviar notificaciones")
    public ResponseEntity<Map<String, Object>> checkFirebaseStatus() {
        Map<String, Object> response = new HashMap<>();

        try {
            if (FirebaseApp.getApps().isEmpty()) {
                response.put("status", "disabled");
                response.put("configured", false);
                response.put("message", "⚠️ Firebase no está configurado");
                response.put("instructions", Map.of(
                    "step1", "Descarga el archivo JSON de Firebase Console",
                    "step2", "Ejecuta: configure-firebase.ps1 en la raíz del proyecto",
                    "step3", "Reinicia IntelliJ IDEA completamente",
                    "step4", "Vuelve a ejecutar la aplicación"
                ));
                return ResponseEntity.ok(response);
            }

            FirebaseApp app = FirebaseApp.getInstance();
            response.put("status", "active");
            response.put("configured", true);
            response.put("projectId", app.getOptions().getProjectId());
            response.put("appName", app.getName());
            response.put("message", "✅ Firebase configurado correctamente");
            response.put("ready", true);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("configured", false);
            response.put("message", "❌ Error: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Endpoint para enviar una notificación de prueba
     * POST /api/v1/notifications/test/send
     *
     * Body JSON:
     * {
     *   "deviceToken": "token_del_dispositivo",
     *   "title": "Prueba",
     *   "message": "Este es un mensaje de prueba"
     * }
     */
    @PostMapping("/send")
    @Operation(summary = "Enviar notificación de prueba",
               description = "Envía una notificación push de prueba a un dispositivo específico usando su token FCM")
    public ResponseEntity<Map<String, Object>> sendTestNotification(
            @RequestBody TestNotificationRequest request) {

        Map<String, Object> response = new HashMap<>();

        try {
            // Verificar si Firebase está configurado
            if (FirebaseApp.getApps().isEmpty()) {
                response.put("success", false);
                response.put("message", "❌ Firebase no está configurado. Configura FIREBASE_ADMIN_CONFIG primero.");
                return ResponseEntity.status(503).body(response);
            }

            // Validar request
            if (request.deviceToken() == null || request.deviceToken().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "❌ El campo 'deviceToken' es requerido");
                return ResponseEntity.badRequest().body(response);
            }

            if (request.title() == null || request.title().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "❌ El campo 'title' es requerido");
                return ResponseEntity.badRequest().body(response);
            }

            // Enviar notificación
            notificationService.sendNotification(
                request.deviceToken(),
                request.title(),
                request.message() != null ? request.message() : "Notificación de prueba desde SpotFinder"
            );

            response.put("success", true);
            response.put("message", "✅ Notificación enviada correctamente");
            response.put("sent", Map.of(
                "title", request.title(),
                "body", request.message(),
                "timestamp", java.time.Instant.now().toString()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "❌ Error al enviar notificación: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Endpoint de ayuda con instrucciones
     * GET /api/v1/notifications/test/help
     */
    @GetMapping("/help")
    @Operation(summary = "Ayuda de configuración",
               description = "Muestra instrucciones detalladas para configurar Firebase")
    public ResponseEntity<Map<String, Object>> getHelp() {
        Map<String, Object> response = new HashMap<>();

        response.put("title", "Guía de Configuración de Firebase");
        response.put("steps", Map.of(
            "1", "Ve a https://console.firebase.google.com/",
            "2", "Crea o selecciona tu proyecto",
            "3", "Ve a Configuración > Cuentas de servicio",
            "4", "Haz clic en 'Generar nueva clave privada'",
            "5", "Descarga el archivo JSON",
            "6", "Ejecuta el script configure-firebase.ps1 en la raíz del proyecto",
            "7", "Reinicia IntelliJ IDEA completamente",
            "8", "Ejecuta la aplicación"
        ));

        response.put("verification_endpoints", Map.of(
            "check_firebase_status", "/api/v1/notifications/test/status",
            "send_test_notification", "/api/v1/notifications/test/send",
            "health_check", "/api/v1/health/firebase"
        ));

        response.put("example_request", Map.of(
            "url", "POST /api/v1/notifications/test/send",
            "headers", Map.of("Content-Type", "application/json"),
            "body", Map.of(
                "deviceToken", "tu_token_fcm_del_dispositivo",
                "title", "Prueba SpotFinder",
                "message", "¡Hola! Esta es una notificación de prueba"
            )
        ));

        response.put("how_to_get_device_token", Map.of(
            "android", "Usa FirebaseMessaging.getInstance().token en tu app Android",
            "ios", "Usa messaging().getToken() en tu app iOS",
            "web", "Usa getToken() del SDK de Firebase para web"
        ));

        return ResponseEntity.ok(response);
    }
}

