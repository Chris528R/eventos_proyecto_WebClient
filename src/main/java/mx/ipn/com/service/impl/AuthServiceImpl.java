package mx.ipn.com.service.impl;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.ipn.com.dto.AuthResponseDTO;
import mx.ipn.com.dto.LoginRequestDTO;
import mx.ipn.com.dto.RegistroRequestDTO;
import mx.ipn.com.dto.UsuarioResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.model.Usuario;
import mx.ipn.com.model.enums.Rol;
import mx.ipn.com.repository.UsuarioRepository;
import mx.ipn.com.security.JwtService;
import mx.ipn.com.service.AuthService;
import mx.ipn.com.util.Passwords;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    /** Mismo mensaje si el correo no existe o la contrasena no coincide: no revela que correos estan registrados. */
    static final String CREDENCIALES_INVALIDAS = "Correo o contraseña incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    /** Hash de referencia para igualar el tiempo de respuesta cuando el correo no existe. */
    private final String hashFicticio;

    public AuthServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashFicticio = passwordEncoder.encode("contrasena-ficticia-para-igualar-tiempos");
    }

    @Override
    @Transactional
    public AuthResponseDTO registrar(RegistroRequestDTO dto) {
        String correo = dto.correo().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new BusinessRuleException("Ya existe una cuenta con el correo '" + correo + "'");
        }
        Passwords.validarLongitud(dto.password());

        Usuario usuario = new Usuario();
        usuario.setNombre(dto.nombre().trim());
        usuario.setApellido(dto.apellido().trim());
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(dto.password()));
        usuario.setRol(Rol.ALUMNO); // el registro publico siempre crea alumnos
        usuario = usuarioRepository.save(usuario);
        return respuesta(usuario);
    }

    @Override
    public AuthResponseDTO login(LoginRequestDTO dto) {
        Optional<Usuario> encontrado = usuarioRepository.findByCorreoIgnoreCase(dto.correo().trim());
        String hash = encontrado.map(Usuario::getPassword).orElse(null);
        // Se compara siempre (aunque el usuario no exista o no tenga contrasena) para no filtrar
        // por tiempo de respuesta que correos existen.
        boolean coincide = passwordEncoder.matches(dto.password(), hash != null ? hash : hashFicticio);
        if (!coincide || hash == null) {
            throw new BadCredentialsException(CREDENCIALES_INVALIDAS);
        }
        return respuesta(encontrado.get());
    }

    @Override
    public UsuarioResponseDTO usuarioActual(Integer idUsuario) {
        // Token valido pero el usuario ya fue eliminado: la sesion deja de ser valida (401)
        return usuarioRepository.findById(idUsuario)
                .map(UsuarioResponseDTO::from)
                .orElseThrow(() -> new BadCredentialsException("La sesion ya no es valida; inicia sesion de nuevo"));
    }

    private AuthResponseDTO respuesta(Usuario usuario) {
        return AuthResponseDTO.bearer(jwtService.generarToken(usuario), jwtService.getExpiracionSegundos(),
                UsuarioResponseDTO.from(usuario));
    }
}
