package mx.ipn.com.dto;

import java.util.List;

/** Perfil: insignias ganadas (mas reciente primero) y la suma de sus puntos. */
public record UsuarioInsigniasResponseDTO(
        Integer idUsuario,
        int puntosTotales,
        List<InsigniaObtenidaDTO> insignias
) {
}
