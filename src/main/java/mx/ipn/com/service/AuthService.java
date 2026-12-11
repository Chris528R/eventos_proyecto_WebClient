package mx.ipn.com.service;

import mx.ipn.com.dto.AuthResponseDTO;
import mx.ipn.com.dto.LoginRequestDTO;
import mx.ipn.com.dto.RegistroRequestDTO;
import mx.ipn.com.dto.UsuarioResponseDTO;

public interface AuthService {

    /** Crea una cuenta de ALUMNO y devuelve su sesion iniciada. */
    AuthResponseDTO registrar(RegistroRequestDTO dto);

    AuthResponseDTO login(LoginRequestDTO dto);

    UsuarioResponseDTO usuarioActual(Integer idUsuario);
}
