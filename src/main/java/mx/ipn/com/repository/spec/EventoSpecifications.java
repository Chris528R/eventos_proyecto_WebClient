package mx.ipn.com.repository.spec;

import jakarta.persistence.criteria.Join;

import org.springframework.data.jpa.domain.Specification;

import mx.ipn.com.model.Categoria;
import mx.ipn.com.model.Evento;
import mx.ipn.com.model.enums.Dificultad;
import mx.ipn.com.model.enums.EstadoEvento;
import mx.ipn.com.model.enums.Modalidad;

public final class EventoSpecifications {

    private EventoSpecifications() {
    }

    public static Specification<Evento> conCategoria(Integer categoriaId) {
        return (root, query, cb) -> {
            if (categoriaId == null) {
                return null;
            }
            query.distinct(true);
            Join<Evento, Categoria> categorias = root.join("categorias");
            return cb.equal(categorias.get("id"), categoriaId);
        };
    }

    public static Specification<Evento> conModalidad(Modalidad modalidad) {
        return (root, query, cb) -> modalidad == null ? null : cb.equal(root.get("modalidad"), modalidad);
    }

    public static Specification<Evento> conDificultad(Dificultad dificultad) {
        return (root, query, cb) -> dificultad == null ? null : cb.equal(root.get("dificultad"), dificultad);
    }

    public static Specification<Evento> conEstado(EstadoEvento estado) {
        return (root, query, cb) -> estado == null ? null : cb.equal(root.get("estado"), estado);
    }
}
