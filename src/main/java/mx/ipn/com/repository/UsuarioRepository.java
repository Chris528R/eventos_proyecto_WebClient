package mx.ipn.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.com.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Integer id);

    // NOTA: la entidad Usuario no tiene el atributo "matricula";
    // agregar existsByMatricula cuando se agregue ese campo.
}
