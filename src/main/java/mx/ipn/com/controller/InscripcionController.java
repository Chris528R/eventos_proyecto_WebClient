package mx.ipn.com.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.InscripcionRequestDTO;
import mx.ipn.com.dto.InscripcionResponseDTO;
import mx.ipn.com.model.enums.EstadoInscripcion;
import mx.ipn.com.security.SesionActual;
import mx.ipn.com.service.InscripcionService;

@RestController
@RequestMapping("/api/v1/inscripciones")
@RequiredArgsConstructor
@Tag(name = "Inscripciones", description = "Inscripcion de alumnos a eventos")
public class InscripcionController {

    private static final String ORGANIZADOR_O_DUENO = "hasRole('ORGANIZADOR') or @acceso.esDuenoInscripcion(#id)";

    private final InscripcionService service;

    @PostMapping
    @Operation(summary = "Inscribir un usuario a un evento",
            description = "Alumno: siempre se inscribe a si mismo (el idUsuario del cuerpo se ignora). "
                    + "Organizador: debe indicar idUsuario. "
                    + "409 si el usuario ya esta inscrito, si no hay cupo o si el evento esta cerrado.")
    public ResponseEntity<InscripcionResponseDTO> inscribir(@Valid @RequestBody InscripcionRequestDTO dto) {
        Integer idUsuario;
        if (SesionActual.esOrganizador()) {
            if (dto.idUsuario() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El idUsuario es obligatorio");
            }
            idUsuario = dto.idUsuario();
        } else {
            idUsuario = SesionActual.idUsuario();
        }
        InscripcionResponseDTO creada = service.inscribir(idUsuario, dto.idEvento());
        return ResponseEntity.created(URI.create("/api/v1/inscripciones/" + creada.id())).body(creada);
    }

    @GetMapping("/{id}")
    @PreAuthorize(ORGANIZADOR_O_DUENO)
    @Operation(summary = "Obtener una inscripcion por ID", description = "Alumno: solo las suyas.")
    public ResponseEntity<InscripcionResponseDTO> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize(ORGANIZADOR_O_DUENO)
    @Operation(summary = "Cancelar una inscripcion", description = "Libera el lugar en el evento. Alumno: solo las suyas.")
    public ResponseEntity<InscripcionResponseDTO> cancelar(@PathVariable Integer id) {
        return ResponseEntity.ok(service.cancelar(id));
    }

    @GetMapping("/usuario/{idUsuario}")
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esUsuarioActual(#idUsuario)")
    @Operation(summary = "Historial de inscripciones de un alumno", description = "Alumno: solo el suyo.")
    public ResponseEntity<List<InscripcionResponseDTO>> historial(@PathVariable Integer idUsuario) {
        return ResponseEntity.ok(service.historialPorUsuario(idUsuario));
    }

    @GetMapping("/evento/{idEvento}")
    @Operation(summary = "Inscritos de un evento (pase de lista)",
            description = "Solo organizador. Ordenados por apellido y nombre. "
                    + "Filtro opcional por estado (p. ej. CONFIRMADA). 404 si el evento no existe.")
    public ResponseEntity<List<InscripcionResponseDTO>> listarPorEvento(
            @PathVariable Integer idEvento,
            @Parameter(description = "Filtrar por estado de la inscripcion")
            @RequestParam(required = false) EstadoInscripcion estado) {
        return ResponseEntity.ok(service.listarPorEvento(idEvento, estado));
    }
}
