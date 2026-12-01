package mx.ipn.com.dto;

import mx.ipn.com.model.Categoria;

public record CategoriaResponseDTO(Integer id, String nombre, String descripcion) {

    public static CategoriaResponseDTO from(Categoria c) {
        return new CategoriaResponseDTO(c.getId(), c.getNombre(), c.getDescripcion());
    }
}
