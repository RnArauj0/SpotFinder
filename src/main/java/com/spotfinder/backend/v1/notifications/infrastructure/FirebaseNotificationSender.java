package com.spotfinder.backend.v1.notifications.infrastructure;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.spotfinder.backend.v1.notifications.domain.model.NotificationMessage;
import com.spotfinder.backend.v1.notifications.domain.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FirebaseNotificationSender implements NotificationRepository {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseNotificationSender.class);

    @Override
    public void send(NotificationMessage message) {
        // Verificar si Firebase está inicializado
        if (FirebaseApp.getApps().isEmpty()) {
            logger.warn("⚠️ Firebase no está configurado. No se puede enviar notificación.");
            logger.warn("   Configura la variable de entorno FIREBASE_ADMIN_CONFIG para habilitar notificaciones.");
            return;
        }

        // Validar datos del mensaje
        if (message.getToken() == null || message.getToken().trim().isEmpty()) {
            logger.error("❌ Error: Token de dispositivo vacío o nulo");
            return;
        }

        try {
            Message firebaseMessage = Message.builder()
                    .setToken(message.getToken())
                    .setNotification(
                            Notification.builder()
                                    .setTitle(message.getTitle())
                                    .setBody(message.getBody())
                                    .build()
                    )
                    .build();

            String response = FirebaseMessaging.getInstance().send(firebaseMessage);
            logger.info("✅ Notificación enviada exitosamente. ID: {}", response);
            logger.debug("   Título: {}", message.getTitle());
            logger.debug("   Mensaje: {}", message.getBody());

        } catch (FirebaseMessagingException e) {
            logger.error("❌ Error al enviar notificación via Firebase:");
            logger.error("   Código de error: {}", e.getErrorCode());
            logger.error("   Mensaje: {}", e.getMessage());

            // Mensajes de error específicos basados en el código
            String errorCode = e.getErrorCode() != null ? e.getErrorCode().toString() : "";

            if (errorCode.contains("INVALID_ARGUMENT") || errorCode.contains("invalid-registration-token")
                || errorCode.contains("registration-token-not-registered")) {
                logger.error("   El token del dispositivo es inválido o ya no está registrado.");
            } else if (errorCode.contains("QUOTA_EXCEEDED") || errorCode.contains("message-rate-exceeded")) {
                logger.error("   Se ha excedido el límite de mensajes por dispositivo.");
            } else if (errorCode.contains("INVALID_ARGUMENT")) {
                logger.error("   Los datos de la notificación son inválidos.");
            } else {
                logger.error("   Error desconocido al enviar notificación.");
            }

        } catch (Exception e) {
            logger.error("❌ Error inesperado al enviar notificación:", e);
        }
    }
}
