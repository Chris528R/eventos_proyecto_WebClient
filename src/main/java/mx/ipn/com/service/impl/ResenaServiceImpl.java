package mx.ipn.com.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.ResenaRequestDTO;
import mx.ipn.com.dto.ResenaResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Evento;
import mx.ipn.com.model.Resena;
import mx.ipn.com.model.ResenaId;
import mx.ipn.com.model.Usuario;
import mx.ipn.com.repository.AsistenciaRepository;
import mx.ipn.com.repository.EventoRepository;
import mx.ipn.com.repository.ResenaRepository;
import mx.ipn.com.repository.UsuarioRepository;
import mx.ipn.com.service.ResenaService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResenaServiceImpl implements ResenaService {

    private final ResenaRepository resenaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EventoRepository eventoRepository;
    private final AsistenciaRepository asistenciaRepository;

    @Override
    @Transactional
    public ResenaResponseDTO crear(Integer idUsuario, ResenaRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", idUsuario));
        Evento evento = eventoRepository.findById(dto.idEvento())
                .orElseThrow(() -> new ResourceNotFoundException("Evento", dto.idEvento()));

        if (resenaRepository.existsByUsuarioIdAndEventoId(usuario.getId(), evento.getId())) {
            throw new BusinessRuleException("El usuario ya publico una resena para este evento");
        }
        if (!asistenciaRepository.existsByInscripcionUsuarioIdAndInscripcionEventoId(usuario.getId(), evento.getId())) {
            throw new BusinessRuleException("Solo puedes reseñar eventos a los que asististe");
        }

        Resena resena = new Resena();
        resena.setId(new ResenaId(usuario.getId(), evento.getId()));
        resena.setUsuario(usuario);
        resena.setEvento(evento);
        resena.setCalificacion(dto.calificacion());
        resena.setComentario(dto.comentario());
        return ResenaResponseDTO.from(resenaRepository.save(resena));
    }

    @Override
    public List<ResenaResponseDTO> listarPorEvento(Integer idEvento) {
        if (!eventoRepository.existsById(idEvento)) {
            throw new ResourceNotFoundException("Evento", idEvento);
        }
        return resenaRepository.findByEventoId(idEvento).stream().map(ResenaResponseDTO::from).toList();
    }
}
