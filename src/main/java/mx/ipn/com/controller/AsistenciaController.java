package mx.ipn.com.controller;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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
import mx.ipn.com.dto.AsistenciaRequestDTO;
import mx.ipn.com.dto.AsistenciaResponseDTO;
import mx.ipn.com.dto.ConstanciaResponseDTO;
import mx.ipn.com.dto.ConstanciaUploadRequestDTO;
import mx.ipn.com.service.AsistenciaService;
import mx.ipn.com.service.ConstanciaService;
import mx.ipn.com.service.ConstanciaService.ArchivoConstancia;
import mx.ipn.com.service.ConstanciaService.ResultadoSubida;

@RestController
@RequestMapping("/api/v1/asistencias")
@RequiredArgsConstructor
@Tag(name = "Asistencias", description = "Bitacora de asistencia y otorgamiento de insignias")
public class AsistenciaController {

    private final AsistenciaService service;
    private final ConstanciaService constanciaService;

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

    // ---------- Constancia de asistencia (PDF) ----------

    @PutMapping(value = "/{idInscripcion}/constancia", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ORGANIZADOR')")
    @Operation(summary = "Subir la constancia de asistencia (PDF)",
            description = "Solo organizador. La asistencia debe estar registrada. Solo PDF, maximo 10MB. "
                    + "Si ya habia una constancia, se reemplaza (200); si es nueva, responde 201. "
                    + "Se avisa al alumno por correo.")
    public ResponseEntity<ConstanciaResponseDTO> subirConstancia(
            @PathVariable Integer idInscripcion,
            @Valid @ModelAttribute ConstanciaUploadRequestDTO form) {
        ResultadoSubida resultado = constanciaService.subir(idInscripcion, form.archivo());
        ConstanciaResponseDTO dto = resultado.constancia();
        if (resultado.creada()) {
            return ResponseEntity.created(URI.create(dto.url())).body(dto);
        }
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{idInscripcion}/constancia")
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoInscripcion(#idInscripcion)")
    @Operation(summary = "Consultar la constancia de asistencia (metadatos)",
            description = "Alumno: solo las suyas. Si el organizador no subio un PDF, se informa la constancia "
                    + "predeterminada (generada=true). 404 si no hay asistencia registrada.")
    public ResponseEntity<ConstanciaResponseDTO> obtenerConstancia(@PathVariable Integer idInscripcion) {
        return ResponseEntity.ok(constanciaService.obtenerMetadatos(idInscripcion));
    }

    @GetMapping("/{idInscripcion}/constancia/archivo")
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoInscripcion(#idInscripcion)")
    @Operation(summary = "Ver o descargar el PDF de la constancia de asistencia",
            description = "Alumno: solo las suyas. Entrega el PDF subido por el organizador o, si no hay, "
                    + "la constancia predeterminada que genera el backend. Use descargar=true para forzar la descarga.")
    public ResponseEntity<byte[]> descargarConstancia(
            @PathVariable Integer idInscripcion,
            @Parameter(description = "Forzar descarga (attachment)") @RequestParam(defaultValue = "false") boolean descargar) {
        return pdf(constanciaService.obtenerArchivo(idInscripcion), descargar);
    }

    @GetMapping("/{idInscripcion}/constancia/predeterminada")
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoInscripcion(#idInscripcion)")
    @Operation(summary = "Vista previa de la constancia predeterminada (PDF generado por el backend)",
            description = "Siempre genera la constancia predeterminada, aunque el organizador haya subido otra.")
    public ResponseEntity<byte[]> constanciaPredeterminada(
            @PathVariable Integer idInscripcion,
            @Parameter(description = "Forzar descarga (attachment)") @RequestParam(defaultValue = "false") boolean descargar) {
        return pdf(constanciaService.generarPredeterminada(idInscripcion), descargar);
    }

    private static ResponseEntity<byte[]> pdf(ArchivoConstancia archivo, boolean descargar) {
        ContentDisposition disposicion = (descargar ? ContentDisposition.attachment() : ContentDisposition.inline())
                .filename(archivo.nombreArchivo(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(archivo.contenido().length)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(archivo.contenido());
    }

    @DeleteMapping("/{idInscripcion}/constancia")
    @PreAuthorize("hasRole('ORGANIZADOR')")
    @Operation(summary = "Eliminar la constancia subida",
            description = "Solo organizador. Despues se vuelve a entregar la constancia predeterminada.")
    public ResponseEntity<Void> eliminarConstancia(@PathVariable Integer idInscripcion) {
        constanciaService.eliminar(idInscripcion);
        return ResponseEntity.noContent().build();
    }
}
