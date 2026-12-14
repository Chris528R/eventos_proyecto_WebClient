package mx.ipn.com.service;

import java.util.List;

import mx.ipn.com.model.Evento;
import mx.ipn.com.model.Insignia;
import mx.ipn.com.model.Usuario;

public interface EmailService {

    /** Asincrono: nunca lanza excepcion al llamador. */
    void enviarConfirmacionInscripcion(Usuario usuario, Evento evento);

    /** Asincrono: nunca lanza excepcion al llamador. */
    void enviarInsigniasObtenidas(Usuario usuario, Evento evento, List<Insignia> insignias);

    /** Asincrono: avisa al alumno que su constancia de asistencia ya se puede descargar. */
    void enviarConstanciaDisponible(Usuario usuario, Evento evento, boolean actualizada);

    /** Sincrono, para el endpoint de prueba: lanza excepcion si el correo no se pudo enviar. */
    void enviarPrueba(String destino);

    boolean estaConfigurado();
}
