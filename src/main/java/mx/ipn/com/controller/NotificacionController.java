package mx.ipn.com.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.CorreoPruebaRequestDTO;
import mx.ipn.com.service.EmailService;

@RestController
@RequestMapping("/api/v1/notificaciones")
@RequiredArgsConstructor
@Tag(name = "Notificaciones", description = "Envio de correos (Gmail SMTP)")
public class NotificacionController {

    private final EmailService emailService;

    @PostMapping("/test")
    @Operation(summary = "Enviar un correo de prueba",
            description = "Solo organizador. Envio sincrono para verificar la configuracion SMTP. "
                    + "503 si MAIL_USERNAME/MAIL_PASSWORD no estan definidos, 502 si Gmail rechaza el envio.")
    public ResponseEntity<Map<String, String>> enviarPrueba(@Valid @RequestBody CorreoPruebaRequestDTO dto) {
        if (!emailService.estaConfigurado()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El correo no esta configurado: defina las variables MAIL_USERNAME y MAIL_PASSWORD");
        }
        try {
            emailService.enviarPrueba(dto.destino());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "El servidor SMTP rechazo el envio: " + e.getMessage(), e);
        }
        return ResponseEntity.ok(Map.of("mensaje", "Correo de prueba enviado a " + dto.destino()));
    }
}
