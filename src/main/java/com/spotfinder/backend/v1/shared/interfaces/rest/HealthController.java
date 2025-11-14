package com.spotfinder.backend.v1.shared.interfaces.rest;

import com.google.firebase.FirebaseApp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @Autowired
    private DataSource dataSource;

    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "✅ SpotFinder Backend está funcionando correctamente");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/database")
    public ResponseEntity<Map<String, Object>> checkDatabase() {
        Map<String, Object> response = new HashMap<>();

        try (Connection connection = dataSource.getConnection()) {
            response.put("status", "connected");
            response.put("database", connection.getMetaData().getDatabaseProductName());
            response.put("version", connection.getMetaData().getDatabaseProductVersion());
            response.put("url", connection.getMetaData().getURL());
            response.put("message", "✅ Base de datos conectada correctamente");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "❌ Error de conexión: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/firebase")
    public ResponseEntity<Map<String, Object>> checkFirebase() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<FirebaseApp> apps = FirebaseApp.getApps();

            if (apps.isEmpty()) {
                response.put("status", "disabled");
                response.put("message", "⚠️ Firebase no está inicializado");
                response.put("configured", false);
                response.put("hint", "Configura la variable de entorno FIREBASE_ADMIN_CONFIG para habilitar notificaciones push");
                return ResponseEntity.ok(response);
            }

            FirebaseApp app = apps.get(0);
            response.put("status", "active");
            response.put("configured", true);
            response.put("projectId", app.getOptions().getProjectId());
            response.put("appName", app.getName());
            response.put("message", "✅ Firebase configurado correctamente");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("configured", false);
            response.put("message", "❌ Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}

