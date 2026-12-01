package mx.ipn.com.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.InscripcionRequestDTO;
import mx.ipn.com.dto.InscripcionResponseDTO;
import mx.ipn.com.service.InscripcionService;

@RestController
@RequestMapping("/api/v1/inscripciones")
@RequiredArgsConstructor
@Tag(name = "Inscripciones", description = "Inscripcion de alumnos a eventos")
public class InscripcionController {

    private final InscripcionService service;

    @PostMapping
    @Operation(summary = "Inscribir un usuario a un evento",
            description = "409 si el usuario ya esta inscrito, si no hay cupo o si el evento esta cerrado.")
    public ResponseEntity<InscripcionResponseDTO> inscribir(@Valid @RequestBody InscripcionRequestDTO dto) {
        InscripcionResponseDTO creada = service.inscribir(dto);
        return ResponseEntity.created(URI.create("/api/v1/inscripciones/" + creada.id())).body(creada);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una inscripcion por ID")
    public ResponseEntity<InscripcionResponseDTO> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar una inscripcion", description = "Libera el lugar en el evento.")
    public ResponseEntity<InscripcionResponseDTO> cancelar(@PathVariable Integer id) {
        return ResponseEntity.ok(service.cancelar(id));
    }

    @GetMapping("/usuario/{idUsuario}")
    @Operation(summary = "Historial de inscripciones de un alumno")
    public ResponseEntity<List<InscripcionResponseDTO>> historial(@PathVariable Integer idUsuario) {
        return ResponseEntity.ok(service.historialPorUsuario(idUsuario));
    }
}
