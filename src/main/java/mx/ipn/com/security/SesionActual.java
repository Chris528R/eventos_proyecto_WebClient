package mx.ipn.com.security;

import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import mx.ipn.com.model.enums.Rol;

/** Acceso al usuario autenticado (dueno del token) de la peticion actual. */
public final class SesionActual {

    private SesionActual() {
    }

    /** Id del usuario del token; lanza 401 si no hay sesion. */
    public static Integer idUsuario() {
        return Integer.valueOf(jwt().getSubject());
    }

    public static Rol rol() {
        return Rol.valueOf(jwt().getClaimAsString(JwtService.CLAIM_ROL));
    }

    public static boolean esOrganizador() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof Jwt && rol() == Rol.ORGANIZADOR;
    }

    private static Jwt jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        throw new InsufficientAuthenticationException("Se requiere iniciar sesion");
    }
}
