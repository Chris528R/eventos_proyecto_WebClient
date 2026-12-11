package mx.ipn.com.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.AuthResponseDTO;
import mx.ipn.com.dto.LoginRequestDTO;
import mx.ipn.com.dto.RegistroRequestDTO;
import mx.ipn.com.dto.UsuarioResponseDTO;
import mx.ipn.com.security.SesionActual;
import mx.ipn.com.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Registro, inicio de sesion (JWT) y sesion actual")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    @SecurityRequirements // publico: sin candado en Swagger
    @Operation(summary = "Registrar una cuenta de alumno",
            description = "Crea un ALUMNO y devuelve la sesion iniciada (mismo cuerpo que el login). "
                    + "409 si el correo ya esta registrado.")
    public ResponseEntity<AuthResponseDTO> registrar(@Valid @RequestBody RegistroRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(dto));
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Iniciar sesion",
            description = "Devuelve el token JWT, su vigencia en segundos y los datos del usuario con su rol. "
                    + "401 con el mismo mensaje si el correo no existe o la contrasena no coincide.")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @GetMapping("/me")
    @Operation(summary = "Usuario de la sesion actual",
            description = "Devuelve el usuario dueno del token. 401 sin token o con token vencido.")
    public ResponseEntity<UsuarioResponseDTO> me() {
        return ResponseEntity.ok(authService.usuarioActual(SesionActual.idUsuario()));
    }
}
