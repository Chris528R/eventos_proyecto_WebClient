package mx.ipn.com.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.com.model.UsuarioInsignia;
import mx.ipn.com.model.UsuarioInsigniaId;

/** Llave compuesta: (id_usuario, id_insignia). existsById(UsuarioInsigniaId) viene de JpaRepository. */
public interface UsuarioInsigniaRepository extends JpaRepository<UsuarioInsignia, UsuarioInsigniaId> {

    boolean existsByUsuarioIdAndInsigniaId(Integer idUsuario, Integer idInsignia);

    boolean existsByInsigniaId(Integer idInsignia);

    List<UsuarioInsignia> findByUsuarioId(Integer idUsuario);
}
