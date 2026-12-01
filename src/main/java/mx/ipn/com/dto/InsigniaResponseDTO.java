package mx.ipn.com.dto;

import mx.ipn.com.model.Insignia;

public record InsigniaResponseDTO(Integer id, String nombre, String descripcion, String icono, Integer puntos) {

    public static InsigniaResponseDTO from(Insignia i) {
        return new InsigniaResponseDTO(i.getId(), i.getNombre(), i.getDescripcion(), i.getIcono(), i.getPuntos());
    }
}
