package mx.ipn.com.service.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.InsigniaObtenidaDTO;
import mx.ipn.com.dto.UsuarioInsigniasResponseDTO;
import mx.ipn.com.dto.UsuarioRequestDTO;
import mx.ipn.com.dto.UsuarioResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Usuario;
import mx.ipn.com.model.enums.Rol;
import mx.ipn.com.repository.UsuarioInsigniaRepository;
import mx.ipn.com.repository.UsuarioRepository;
import mx.ipn.com.service.UsuarioService;
import mx.ipn.com.util.Passwords;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioInsigniaRepository usuarioInsigniaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UsuarioResponseDTO> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponseDTO::from).toList();
    }

    @Override
    public UsuarioResponseDTO obtenerPorId(Integer id) {
        return UsuarioResponseDTO.from(buscar(id));
    }

    @Override
    @Transactional
    public UsuarioResponseDTO crear(UsuarioRequestDTO dto) {
        if (dto.password() == null || dto.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contrasena es obligatoria al crear un usuario");
        }
        String correo = normalizarCorreo(dto.correo());
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new BusinessRuleException("Ya existe un usuario con el correo '" + correo + "'");
        }
        Usuario usuario = new Usuario();
        aplicar(usuario, dto, correo);
        usuario.setRol(dto.rol() != null ? dto.rol() : Rol.ALUMNO);
        return UsuarioResponseDTO.from(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponseDTO actualizar(Integer id, UsuarioRequestDTO dto, boolean permitirCambioRol) {
        Usuario usuario = buscar(id);
        String correo = normalizarCorreo(dto.correo());
        if (usuarioRepository.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new BusinessRuleException("Ya existe un usuario con el correo '" + correo + "'");
        }
        aplicar(usuario, dto, correo);
        if (permitirCambioRol && dto.rol() != null) {
            usuario.setRol(dto.rol());
        }
        return UsuarioResponseDTO.from(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        // Las inscripciones, resenas e insignias del usuario se eliminan en cascada (mapeo de la entidad)
        usuarioRepository.delete(buscar(id));
    }

    @Override
    public UsuarioInsigniasResponseDTO obtenerInsignias(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new ResourceNotFoundException("Usuario", idUsuario);
        }
        List<InsigniaObtenidaDTO> insignias = usuarioInsigniaRepository
                .findByUsuarioIdOrderByFechaObtencionDescInsigniaIdDesc(idUsuario).stream()
                .map(InsigniaObtenidaDTO::from)
                .toList();
        int puntos = insignias.stream().mapToInt(InsigniaObtenidaDTO::puntos).sum();
        return new UsuarioInsigniasResponseDTO(idUsuario, puntos, insignias);
    }

    /** Copia nombre, apellido y correo; la contrasena solo si viene en la peticion. */
    private void aplicar(Usuario usuario, UsuarioRequestDTO dto, String correo) {
        usuario.setNombre(dto.nombre().trim());
        usuario.setApellido(dto.apellido().trim());
        usuario.setCorreo(correo);
        if (dto.password() != null && !dto.password().isBlank()) {
            Passwords.validarLongitud(dto.password());
            usuario.setPassword(passwordEncoder.encode(dto.password()));
        }
    }

    private static String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private Usuario buscar(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
    }
}
