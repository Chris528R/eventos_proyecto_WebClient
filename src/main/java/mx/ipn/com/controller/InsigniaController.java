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
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.InsigniaRequestDTO;
import mx.ipn.com.dto.InsigniaResponseDTO;
import mx.ipn.com.service.InsigniaService;

@RestController
@RequestMapping("/api/v1/insignias")
@RequiredArgsConstructor
@Tag(name = "Insignias", description = "Catalogo de insignias (gamificacion)")
public class InsigniaController {

    private final InsigniaService service;

    @GetMapping
    @Operation(summary = "Listar insignias")
    public ResponseEntity<List<InsigniaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una insignia por ID")
    public ResponseEntity<InsigniaResponseDTO> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear una insignia")
    public ResponseEntity<InsigniaResponseDTO> crear(@Valid @RequestBody InsigniaRequestDTO dto) {
        InsigniaResponseDTO creado = service.crear(dto);
        return ResponseEntity.created(URI.create("/api/v1/insignias/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una insignia")
    public ResponseEntity<InsigniaResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody InsigniaRequestDTO dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una insignia")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
