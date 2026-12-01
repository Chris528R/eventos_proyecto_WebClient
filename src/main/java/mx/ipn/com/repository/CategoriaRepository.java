package mx.ipn.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.com.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Integer id);
}
