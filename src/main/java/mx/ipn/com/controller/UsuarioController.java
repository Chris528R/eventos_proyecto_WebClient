package mx.ipn.com.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
import mx.ipn.com.dto.UsuarioInsigniasResponseDTO;
import mx.ipn.com.dto.UsuarioRequestDTO;
import mx.ipn.com.dto.UsuarioResponseDTO;
import mx.ipn.com.security.SesionActual;
import mx.ipn.com.service.UsuarioService;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestion de usuarios (alumnos y organizadores)")
public class UsuarioController {

    private static final String ORGANIZADOR_O_EL_MISMO = "hasRole('ORGANIZADOR') or @acceso.esUsuarioActual(#id)";

    private final UsuarioService service;

    @GetMapping
    @Operation(summary = "Listar usuarios", description = "Solo organizador.")
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize(ORGANIZADOR_O_EL_MISMO)
    @Operation(summary = "Obtener un usuario por ID", description = "Alumno: solo su propio usuario.")
    public ResponseEntity<UsuarioResponseDTO> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear un usuario",
            description = "Solo organizador. password obligatoria; rol opcional (ALUMNO por defecto).")
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioRequestDTO dto) {
        UsuarioResponseDTO creado = service.crear(dto);
        return ResponseEntity.created(URI.create("/api/v1/usuarios/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize(ORGANIZADOR_O_EL_MISMO)
    @Operation(summary = "Actualizar un usuario",
            description = "Alumno: solo su propio usuario. password opcional (si viene, se cambia). "
                    + "rol solo lo puede cambiar un organizador; para un alumno se ignora.")
    public ResponseEntity<UsuarioResponseDTO> actualizar(@PathVariable Integer id,
                                                         @Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.ok(service.actualizar(id, dto, SesionActual.esOrganizador()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un usuario", description = "Solo organizador.")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/insignias")
    @PreAuthorize(ORGANIZADOR_O_EL_MISMO)
    @Operation(summary = "Insignias ganadas por un usuario y sus puntos totales",
            description = "De la mas reciente a la mas antigua. Alumno: solo las suyas.")
    public ResponseEntity<UsuarioInsigniasResponseDTO> insignias(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerInsignias(id));
    }
}
