package mx.ipn.com.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.CategoriaRequestDTO;
import mx.ipn.com.dto.CategoriaResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Categoria;
import mx.ipn.com.repository.CategoriaRepository;
import mx.ipn.com.service.CategoriaService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Override
    public List<CategoriaResponseDTO> listar() {
        return categoriaRepository.findAll().stream().map(CategoriaResponseDTO::from).toList();
    }

    @Override
    public CategoriaResponseDTO obtenerPorId(Integer id) {
        return CategoriaResponseDTO.from(buscar(id));
    }

    @Override
    @Transactional
    public CategoriaResponseDTO crear(CategoriaRequestDTO dto) {
        String nombre = dto.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BusinessRuleException("Ya existe una categoria con el nombre '" + nombre + "'");
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(dto.descripcion());
        return CategoriaResponseDTO.from(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaResponseDTO actualizar(Integer id, CategoriaRequestDTO dto) {
        Categoria categoria = buscar(id);
        String nombre = dto.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new BusinessRuleException("Ya existe una categoria con el nombre '" + nombre + "'");
        }
        categoria.setNombre(nombre);
        categoria.setDescripcion(dto.descripcion());
        return CategoriaResponseDTO.from(categoria);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Categoria categoria = buscar(id);
        if (!categoria.getEventos().isEmpty()) {
            throw new BusinessRuleException("No se puede eliminar la categoria porque esta asignada a "
                    + categoria.getEventos().size() + " evento(s)");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscar(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }
}
