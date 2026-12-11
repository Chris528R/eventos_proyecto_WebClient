package mx.ipn.com.security;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.repository.EvidenciaRepository;
import mx.ipn.com.repository.InscripcionRepository;

/**
 * Reglas "solo lo suyo" para @PreAuthorize, p. ej.:
 * {@code @PreAuthorize("hasRole('ORGANIZADOR') or @acceso.esDuenoInscripcion(#id)")}.
 * Si el recurso no existe se lanza 404 (no 403).
 */
@Component("acceso")
@Transactional(readOnly = true)
public class AccesoGuard {

    private final InscripcionRepository inscripcionRepository;
    private final EvidenciaRepository evidenciaRepository;

    public AccesoGuard(InscripcionRepository inscripcionRepository, EvidenciaRepository evidenciaRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.evidenciaRepository = evidenciaRepository;
    }

    public boolean esUsuarioActual(Integer idUsuario) {
        return idUsuario != null && idUsuario.equals(SesionActual.idUsuario());
    }

    public boolean esDuenoInscripcion(Integer idInscripcion) {
        if (idInscripcion == null) {
            return false;
        }
        Integer dueno = inscripcionRepository.findIdUsuarioById(idInscripcion)
                .orElseThrow(() -> new ResourceNotFoundException("Inscripcion", idInscripcion));
        return dueno.equals(SesionActual.idUsuario());
    }

    public boolean esDuenoEvidencia(Integer idEvidencia) {
        if (idEvidencia == null) {
            return false;
        }
        Integer dueno = evidenciaRepository.findIdUsuarioById(idEvidencia)
                .orElseThrow(() -> new ResourceNotFoundException("Evidencia", idEvidencia));
        return dueno.equals(SesionActual.idUsuario());
    }
}
