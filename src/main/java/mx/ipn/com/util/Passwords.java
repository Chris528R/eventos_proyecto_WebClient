package mx.ipn.com.util;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Passwords {

    /** BCrypt solo usa los primeros 72 bytes y Spring Security rechaza contrasenas mas largas. */
    private static final int MAX_BYTES = 72;

    private Passwords() {
    }

    public static void validarLongitud(String password) {
        if (password != null && password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contrasena no debe exceder " + MAX_BYTES + " bytes");
        }
    }
}
