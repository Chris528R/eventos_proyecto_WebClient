package mx.ipn.com.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.ipn.com.model.Evidencia;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Integer> {

    List<Evidencia> findByInscripcionId(Integer idInscripcion);
}
