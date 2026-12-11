package mx.ipn.com.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mx.ipn.com.model.Resena;
import mx.ipn.com.model.ResenaId;

public interface ResenaRepository extends JpaRepository<Resena, ResenaId> {

    boolean existsByUsuarioIdAndEventoId(Integer idUsuario, Integer idEvento);

    List<Resena> findByEventoId(Integer idEvento);

    /** Promedio y total de resenas de varios eventos en una sola consulta. */
    @Query("""
            select r.evento.id as idEvento, avg(r.calificacion) as promedio, count(r) as total
            from Resena r
            where r.evento.id in :ids
            group by r.evento.id
            """)
    List<ResumenResenas> resumenPorEventos(@Param("ids") Collection<Integer> ids);

    interface ResumenResenas {
        Integer getIdEvento();

        Double getPromedio();

        Long getTotal();
    }
}
