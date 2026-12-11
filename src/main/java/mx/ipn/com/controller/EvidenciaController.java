package mx.ipn.com.controller;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.EvidenciaResponseDTO;
import mx.ipn.com.dto.EvidenciaUploadRequestDTO;
import mx.ipn.com.service.EvidenciaService;
import mx.ipn.com.service.EvidenciaService.ArchivoEvidencia;

@RestController
@RequestMapping("/api/v1/evidencias")
@RequiredArgsConstructor
@Tag(name = "Evidencias", description = "Archivos de evidencia de participacion almacenados en la base de datos")
public class EvidenciaController {

    /**
     * Tipos que el navegador puede mostrar "inline" sin riesgo. Cualquier otro (HTML, SVG, JS...)
     * se fuerza como descarga para evitar que un archivo subido ejecute scripts en el origen de la API.
     */
    private static final Set<String> TIPOS_INLINE = Set.of(
            "application/pdf", "image/png", "image/jpeg", "image/gif", "image/webp",
            "video/mp4", "video/webm", "text/plain");

    private final EvidenciaService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoInscripcion(#form.idInscripcion())")
    @Operation(summary = "Subir una evidencia (archivo) para una inscripcion",
            description = "Maximo 10MB. La inscripcion debe existir y no estar CANCELADA.")
    public ResponseEntity<EvidenciaResponseDTO> subir(@Valid @ModelAttribute EvidenciaUploadRequestDTO form) {
        EvidenciaResponseDTO creada = service.subir(form.idInscripcion(), form.tipo(), form.descripcion(), form.archivo());
        return ResponseEntity.created(URI.create("/api/v1/evidencias/" + creada.id() + "/archivo")).body(creada);
    }

    @GetMapping("/inscripcion/{idInscripcion}")
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoInscripcion(#idInscripcion)")
    @Operation(summary = "Listar las evidencias de una inscripcion (solo metadatos)")
    public ResponseEntity<List<EvidenciaResponseDTO>> listar(@PathVariable Integer idInscripcion) {
        return ResponseEntity.ok(service.listarPorInscripcion(idInscripcion));
    }

    @GetMapping("/{id}/archivo")
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoEvidencia(#id)")
    @Operation(summary = "Descargar o visualizar el archivo de una evidencia",
            description = "PDF, imagenes y video se muestran inline; el resto se descarga. "
                    + "Use descargar=true para forzar la descarga.")
    public ResponseEntity<byte[]> descargar(
            @PathVariable Integer id,
            @Parameter(description = "Forzar descarga (attachment)") @RequestParam(defaultValue = "false") boolean descargar) {
        ArchivoEvidencia archivo = service.obtenerArchivo(id);

        MediaType tipo = parsearTipo(archivo.tipoContenido());
        String base = tipo.getType() + "/" + tipo.getSubtype();
        boolean inline = !descargar && TIPOS_INLINE.contains(base.toLowerCase());
        ContentDisposition disposicion = (inline ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(archivo.nombreArchivo(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(inline ? tipo : tipoSeguro(tipo))
                .contentLength(archivo.contenido().length)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(archivo.contenido());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoEvidencia(#id)")
    @Operation(summary = "Eliminar una evidencia")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private static MediaType parsearTipo(String tipoContenido) {
        try {
            return tipoContenido != null ? MediaType.parseMediaType(tipoContenido) : MediaType.APPLICATION_OCTET_STREAM;
        } catch (IllegalArgumentException e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    /** En descargas, los tipos activos (HTML, SVG, XML...) se sirven como binario generico. */
    private static MediaType tipoSeguro(MediaType tipo) {
        String sub = tipo.getSubtype().toLowerCase();
        boolean activo = sub.contains("html") || sub.contains("svg") || sub.contains("xml") || sub.contains("javascript");
        return activo ? MediaType.APPLICATION_OCTET_STREAM : tipo;
    }
}
