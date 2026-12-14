package mx.ipn.com.service.impl;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import mx.ipn.com.model.Evento;
import mx.ipn.com.model.Insignia;
import mx.ipn.com.model.Usuario;
import mx.ipn.com.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy, HH:mm", Locale.forLanguageTag("es-MX"));

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String remitente;

    public EmailServiceImpl(ObjectProvider<JavaMailSender> mailSender,
                            @Value("${spring.mail.username:}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    @Override
    public boolean estaConfigurado() {
        return StringUtils.hasText(remitente) && mailSender.getIfAvailable() != null;
    }

    @Async
    @Override
    public void enviarConfirmacionInscripcion(Usuario usuario, Evento evento) {
        String cuerpo = """
                <p>Hola <strong>%s</strong>,</p>
                <p>Tu inscripcion al evento <strong>%s</strong> quedo <strong>confirmada</strong>.</p>
                <table style="border-collapse:collapse;margin:16px 0">
                  <tr><td style="padding:4px 12px 4px 0;color:#555">Inicio</td><td>%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;color:#555">Fin</td><td>%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;color:#555">Lugar</td><td>%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;color:#555">Modalidad</td><td>%s</td></tr>
                </table>
                <p>Recuerda registrar tu asistencia para desbloquear las insignias del evento.</p>
                """.formatted(
                esc(usuario.getNombre()),
                esc(evento.getNombre()),
                esc(evento.getFechaInicio().format(FORMATO_FECHA)),
                esc(evento.getFechaFin().format(FORMATO_FECHA)),
                esc(StringUtils.hasText(evento.getLugar()) ? evento.getLugar() : "Por definir"),
                esc(evento.getModalidad().name()));
        enviarSeguro(usuario.getCorreo(), "Inscripcion confirmada: " + evento.getNombre(), cuerpo);
    }

    @Async
    @Override
    public void enviarInsigniasObtenidas(Usuario usuario, Evento evento, List<Insignia> insignias) {
        if (insignias == null || insignias.isEmpty()) {
            return;
        }
        StringBuilder lista = new StringBuilder();
        int puntos = 0;
        for (Insignia i : insignias) {
            lista.append("<li><strong>").append(esc(i.getNombre())).append("</strong> (+")
                    .append(i.getPuntos()).append(" pts)");
            if (StringUtils.hasText(i.getDescripcion())) {
                lista.append(" &mdash; ").append(esc(i.getDescripcion()));
            }
            lista.append("</li>");
            puntos += i.getPuntos();
        }
        String cuerpo = """
                <p>Felicidades <strong>%s</strong>!</p>
                <p>Por tu asistencia a <strong>%s</strong> desbloqueaste %d nueva(s) insignia(s):</p>
                <ul>%s</ul>
                <p>Total ganado: <strong>%d puntos</strong>.</p>
                """.formatted(esc(usuario.getNombre()), esc(evento.getNombre()), insignias.size(), lista, puntos);
        enviarSeguro(usuario.getCorreo(), "Nuevas insignias desbloqueadas", cuerpo);
    }

    @Async
    @Override
    public void enviarConstanciaDisponible(Usuario usuario, Evento evento, boolean actualizada) {
        String cuerpo = """
                <p>Hola <strong>%s</strong>,</p>
                <p>%s tu constancia de asistencia al evento <strong>%s</strong>.</p>
                <p>Puedes descargarla desde la plataforma, en el detalle de tu inscripcion.</p>
                """.formatted(
                esc(usuario.getNombre()),
                actualizada ? "Se actualizo" : "Ya esta disponible",
                esc(evento.getNombre()));
        enviarSeguro(usuario.getCorreo(), "Constancia de asistencia: " + evento.getNombre(), cuerpo);
    }

    @Override
    public void enviarPrueba(String destino) {
        if (!estaConfigurado()) {
            throw new IllegalStateException("El correo no esta configurado: defina MAIL_USERNAME y MAIL_PASSWORD");
        }
        try {
            enviar(destino, "Correo de prueba - School Events & Badges API",
                    "<p>Este es un correo de prueba. La configuracion SMTP funciona correctamente.</p>");
        } catch (MessagingException e) {
            throw new IllegalStateException("No se pudo construir el correo: " + e.getMessage(), e);
        }
    }

    /** Nunca propaga excepciones: un fallo de correo no debe romper el flujo de negocio. */
    private void enviarSeguro(String destino, String asunto, String cuerpo) {
        if (!estaConfigurado()) {
            log.warn("MAIL_USERNAME no configurado; se omite el correo '{}' para {}", asunto, destino);
            return;
        }
        try {
            enviar(destino, asunto, cuerpo);
            log.info("Correo '{}' enviado a {}", asunto, destino);
        } catch (Exception e) {
            log.error("No se pudo enviar el correo '{}' a {}: {}", asunto, destino, e.getMessage());
        }
    }

    private void enviar(String destino, String asunto, String cuerpo) throws MessagingException {
        JavaMailSender sender = mailSender.getObject();
        MimeMessage mensaje = sender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, false, "UTF-8");
        helper.setFrom(remitente);
        helper.setTo(destino);
        helper.setSubject(asunto);
        helper.setText(plantilla(asunto, cuerpo), true);
        sender.send(mensaje);
    }

    private static String plantilla(String titulo, String cuerpo) {
        return """
                <!DOCTYPE html>
                <html lang="es"><head><meta charset="UTF-8"></head>
                <body style="margin:0;padding:24px;background:#f4f5f7;font-family:Arial,Helvetica,sans-serif;color:#222">
                  <div style="max-width:560px;margin:0 auto;background:#fff;border-radius:8px;overflow:hidden">
                    <div style="background:#6c1d45;color:#fff;padding:16px 24px;font-size:18px">%s</div>
                    <div style="padding:24px;line-height:1.5">%s</div>
                    <div style="padding:12px 24px;font-size:12px;color:#888;border-top:1px solid #eee">
                      School Events &amp; Badges &middot; Este es un mensaje automatico, no respondas a este correo.
                    </div>
                  </div>
                </body></html>
                """.formatted(esc(titulo), cuerpo);
    }

    private static String esc(String texto) {
        return texto == null ? "" : HtmlUtils.htmlEscape(texto, "UTF-8");
    }
}
