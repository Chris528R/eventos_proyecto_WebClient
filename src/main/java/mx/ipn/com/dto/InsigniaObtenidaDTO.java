package mx.ipn.com.dto;

import java.time.LocalDate;

import mx.ipn.com.model.UsuarioInsignia;

public record InsigniaObtenidaDTO(
        Integer id,
        String nombre,
        String descripcion,
        String icono,
        Integer puntos,
        LocalDate fechaObtencion
) {

    public static InsigniaObtenidaDTO from(UsuarioInsignia ui) {
        var i = ui.getInsignia();
        return new InsigniaObtenidaDTO(i.getId(), i.getNombre(), i.getDescripcion(), i.getIcono(), i.getPuntos(),
                ui.getFechaObtencion());
    }
}
