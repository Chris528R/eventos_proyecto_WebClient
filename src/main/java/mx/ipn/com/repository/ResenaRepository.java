package mx.ipn.com.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.com.model.Resena;
import mx.ipn.com.model.ResenaId;

public interface ResenaRepository extends JpaRepository<Resena, ResenaId> {

    boolean existsByUsuarioIdAndEventoId(Integer idUsuario, Integer idEvento);

    List<Resena> findByEventoId(Integer idEvento);
}
