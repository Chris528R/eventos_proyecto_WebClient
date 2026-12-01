package mx.ipn.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.com.model.Insignia;

public interface InsigniaRepository extends JpaRepository<Insignia, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Integer id);
}
