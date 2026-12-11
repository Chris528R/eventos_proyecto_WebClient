package mx.ipn.com.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.AsistenciaRequestDTO;
import mx.ipn.com.dto.AsistenciaResponseDTO;
import mx.ipn.com.service.AsistenciaService;

@RestController
@RequestMapping("/api/v1/asistencias")
@RequiredArgsConstructor
@Tag(name = "Asistencias", description = "Bitacora de asistencia y otorgamiento de insignias")
public class AsistenciaController {

    private final AsistenciaService service;

    @PostMapping
    @Operation(summary = "Registrar la asistencia de una inscripcion",
            description = "Solo organizador. Requiere una inscripcion CONFIRMADA sin asistencia previa. "
                    + "Otorga automaticamente las insignias del evento que el usuario aun no tenga.")
    public ResponseEntity<AsistenciaResponseDTO> registrar(@Valid @RequestBody AsistenciaRequestDTO dto) {
        AsistenciaResponseDTO creada = service.registrar(dto);
        return ResponseEntity.created(URI.create("/api/v1/asistencias/" + creada.idInscripcion())).body(creada);
    }

    @GetMapping("/{idInscripcion}")
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoInscripcion(#idInscripcion)")
    @Operation(summary = "Consultar la asistencia de una inscripcion", description = "Alumno: solo las suyas.")
    public ResponseEntity<AsistenciaResponseDTO> obtener(@PathVariable Integer idInscripcion) {
        return ResponseEntity.ok(service.obtenerPorInscripcion(idInscripcion));
    }
}
