package mx.ipn.com.service.impl;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.ConstanciaResponseDTO;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Asistencia;
import mx.ipn.com.model.ConstanciaAsistencia;
import mx.ipn.com.model.Evento;
import mx.ipn.com.model.Inscripcion;
import mx.ipn.com.model.Usuario;
import mx.ipn.com.repository.AsistenciaRepository;
import mx.ipn.com.repository.ConstanciaAsistenciaRepository;
import mx.ipn.com.service.ConstanciaService;
import mx.ipn.com.service.EmailService;
import mx.ipn.com.service.pdf.ConstanciaPdfGenerator;
import mx.ipn.com.service.pdf.DatosConstancia;
import mx.ipn.com.util.AfterCommit;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConstanciaServiceImpl implements ConstanciaService {

    /** Firma de un PDF; la especificacion permite basura antes de ella dentro del primer KB. */
    private static final byte[] FIRMA_PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final int MARGEN_FIRMA = 1024;
    /** Zona para la fecha de emision de la constancia (el contenedor corre en UTC). */
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");

    private final ConstanciaAsistenciaRepository constanciaRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final EmailService emailService;
    private final ConstanciaPdfGenerator generador;

    @Override
    @Transactional
    public ResultadoSubida subir(Integer idInscripcion, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El archivo de la constancia es obligatorio y no puede estar vacio");
        }
        byte[] contenido = leerBytes(archivo);
        if (!esPdf(contenido)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La constancia debe ser un archivo PDF");
        }

        Asistencia asistencia = asistenciaRepository.findById(idInscripcion)
                .orElseThrow(() -> sinAsistencia(idInscripcion));

        ConstanciaAsistencia constancia = constanciaRepository.findById(idInscripcion).orElse(null);
        boolean creada = constancia == null;
        if (creada) {
            constancia = new ConstanciaAsistencia();
            constancia.setAsistencia(asistencia);
        }
        constancia.setNombreArchivo(nombrePdf(archivo.getOriginalFilename(), idInscripcion));
        constancia.setContenido(contenido);
        constancia.setTamanoBytes((long) contenido.length);
        constancia = constanciaRepository.saveAndFlush(constancia);

        Inscripcion inscripcion = asistencia.getInscripcion();
        // Se des-proxifican porque el correo se arma en otro hilo, fuera de la sesion de Hibernate
        Usuario usuario = (Usuario) Hibernate.unproxy(inscripcion.getUsuario());
        Evento evento = (Evento) Hibernate.unproxy(inscripcion.getEvento());
        AfterCommit.run(() -> emailService.enviarConstanciaDisponible(usuario, evento, !creada));

        ConstanciaResponseDTO dto = new ConstanciaResponseDTO(constancia.getIdInscripcion(),
                constancia.getNombreArchivo(), constancia.getTamanoBytes(), constancia.getFechaSubida());
        return new ResultadoSubida(dto, creada);
    }

    @Override
    public ConstanciaResponseDTO obtenerMetadatos(Integer idInscripcion) {
        return constanciaRepository.findMetadatos(idInscripcion).orElseGet(() -> {
            if (!asistenciaRepository.existsById(idInscripcion)) {
                throw sinAsistencia(idInscripcion);
            }
            return ConstanciaResponseDTO.predeterminada(idInscripcion, nombrePredeterminado(idInscripcion));
        });
    }

    @Override
    public ArchivoConstancia obtenerArchivo(Integer idInscripcion) {
        return constanciaRepository.findById(idInscripcion)
                .map(c -> new ArchivoConstancia(c.getNombreArchivo(), c.getContenido()))
                .orElseGet(() -> generarPredeterminada(idInscripcion));
    }

    @Override
    public ArchivoConstancia generarPredeterminada(Integer idInscripcion) {
        Asistencia asistencia = asistenciaRepository.findById(idInscripcion)
                .orElseThrow(() -> sinAsistencia(idInscripcion));
        Inscripcion inscripcion = asistencia.getInscripcion();
        Usuario usuario = inscripcion.getUsuario();
        Evento evento = inscripcion.getEvento();

        DatosConstancia datos = new DatosConstancia(
                (usuario.getNombre() + " " + usuario.getApellido()).trim(),
                evento.getNombre(),
                evento.getFechaInicio(),
                evento.getFechaFin(),
                evento.getLugar(),
                evento.getModalidad(),
                asistencia.getMetodoVerificacion(),
                asistencia.getFechaRegistro(),
                "BA-%d-%06d".formatted(evento.getFechaInicio().getYear(), idInscripcion),
                LocalDate.now(ZONA));
        return new ArchivoConstancia(nombrePredeterminado(idInscripcion), generador.generar(datos));
    }

    @Override
    @Transactional
    public void eliminar(Integer idInscripcion) {
        if (constanciaRepository.eliminarPorId(idInscripcion) == 0) {
            throw new ResourceNotFoundException("La inscripcion con id " + idInscripcion
                    + " no tiene una constancia subida (se entrega la predeterminada)");
        }
    }

    private static ResourceNotFoundException sinAsistencia(Integer idInscripcion) {
        return new ResourceNotFoundException("No hay asistencia registrada para la inscripcion con id "
                + idInscripcion + "; la constancia existe solo despues de registrar la asistencia");
    }

    private static String nombrePredeterminado(Integer idInscripcion) {
        return "constancia-asistencia-" + idInscripcion + ".pdf";
    }

    static boolean esPdf(byte[] datos) {
        int limite = Math.min(datos.length - FIRMA_PDF.length, MARGEN_FIRMA);
        for (int i = 0; i <= limite; i++) {
            boolean coincide = true;
            for (int j = 0; j < FIRMA_PDF.length; j++) {
                if (datos[i + j] != FIRMA_PDF[j]) {
                    coincide = false;
                    break;
                }
            }
            if (coincide) {
                return true;
            }
        }
        return false;
    }

    /** Quita rutas del nombre original, lo limita a 255 caracteres y garantiza la extension .pdf. */
    private static String nombrePdf(String original, Integer idInscripcion) {
        String nombre = null;
        if (StringUtils.hasText(original)) {
            nombre = StringUtils.getFilename(StringUtils.cleanPath(original.replace('\\', '/')));
        }
        if (!StringUtils.hasText(nombre)) {
            nombre = "constancia-asistencia-" + idInscripcion;
        }
        if (!nombre.toLowerCase().endsWith(".pdf")) {
            nombre = nombre + ".pdf";
        }
        return nombre.length() > 255 ? nombre.substring(nombre.length() - 255) : nombre;
    }

    private static byte[] leerBytes(MultipartFile archivo) {
        try {
            return archivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo subido", e);
        }
    }
}
