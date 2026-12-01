package mx.ipn.com.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.EventoRequestDTO;
import mx.ipn.com.dto.EventoResponseDTO;
import mx.ipn.com.model.enums.Dificultad;
import mx.ipn.com.model.enums.EstadoEvento;
import mx.ipn.com.model.enums.Modalidad;
import mx.ipn.com.service.EventoService;

@RestController
@RequestMapping("/api/v1/eventos")
@RequiredArgsConstructor
@Tag(name = "Eventos", description = "Gestion de eventos estudiantiles, sus categorias e insignias")
public class EventoController {

    private final EventoService service;

    @GetMapping
    @Operation(summary = "Listar eventos con filtros opcionales",
            description = "Todos los filtros son opcionales y se combinan con AND.")
    public ResponseEntity<List<EventoResponseDTO>> listar(
            @Parameter(description = "ID de categoria") @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) Modalidad modalidad,
            @RequestParam(required = false) Dificultad dificultad,
            @RequestParam(required = false) EstadoEvento estado) {
        return ResponseEntity.ok(service.listarConFiltros(categoriaId, modalidad, dificultad, estado));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un evento por ID")
    public ResponseEntity<EventoResponseDTO> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear un evento")
    public ResponseEntity<EventoResponseDTO> crear(@Valid @RequestBody EventoRequestDTO dto) {
        EventoResponseDTO creado = service.crear(dto);
        return ResponseEntity.created(URI.create("/api/v1/eventos/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un evento")
    public ResponseEntity<EventoResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody EventoRequestDTO dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un evento",
            description = "Elimina tambien sus inscripciones, asistencias, evidencias y resenas.")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
