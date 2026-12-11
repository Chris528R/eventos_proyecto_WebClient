package mx.ipn.com.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import mx.ipn.com.dto.ResenaRequestDTO;
import mx.ipn.com.dto.ResenaResponseDTO;
import mx.ipn.com.security.SesionActual;
import mx.ipn.com.service.ResenaService;

@RestController
@RequestMapping("/api/v1/resenas")
@RequiredArgsConstructor
@Tag(name = "Resenas", description = "Opiniones y calificaciones de eventos")
public class ResenaController {

    private final ResenaService service;

    @PostMapping
    @Operation(summary = "Publicar una resena de un evento",
            description = "Solo alumno, como autor (el idUsuario del cuerpo se ignora). "
                    + "Requiere asistencia registrada en el evento; una resena por evento (409 en ambos casos).")
    public ResponseEntity<ResenaResponseDTO> crear(@Valid @RequestBody ResenaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(SesionActual.idUsuario(), dto));
    }

    @GetMapping("/evento/{idEvento}")
    @Operation(summary = "Listar las resenas de un evento")
    public ResponseEntity<List<ResenaResponseDTO>> listarPorEvento(@PathVariable Integer idEvento) {
        return ResponseEntity.ok(service.listarPorEvento(idEvento));
    }
}
