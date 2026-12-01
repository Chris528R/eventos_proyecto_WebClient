package mx.ipn.com.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mx.ipn.com.dto.InsigniaRequestDTO;
import mx.ipn.com.dto.InsigniaResponseDTO;
import mx.ipn.com.exception.BusinessRuleException;
import mx.ipn.com.exception.ResourceNotFoundException;
import mx.ipn.com.model.Insignia;
import mx.ipn.com.repository.InsigniaRepository;
import mx.ipn.com.repository.UsuarioInsigniaRepository;
import mx.ipn.com.service.InsigniaService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InsigniaServiceImpl implements InsigniaService {

    private final InsigniaRepository insigniaRepository;
    private final UsuarioInsigniaRepository usuarioInsigniaRepository;

    @Override
    public List<InsigniaResponseDTO> listar() {
        return insigniaRepository.findAll().stream().map(InsigniaResponseDTO::from).toList();
    }

    @Override
    public InsigniaResponseDTO obtenerPorId(Integer id) {
        return InsigniaResponseDTO.from(buscar(id));
    }

    @Override
    @Transactional
    public InsigniaResponseDTO crear(InsigniaRequestDTO dto) {
        String nombre = dto.nombre().trim();
        if (insigniaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BusinessRuleException("Ya existe una insignia con el nombre '" + nombre + "'");
        }
        Insignia insignia = new Insignia();
        aplicar(insignia, dto, nombre);
        return InsigniaResponseDTO.from(insigniaRepository.save(insignia));
    }

    @Override
    @Transactional
    public InsigniaResponseDTO actualizar(Integer id, InsigniaRequestDTO dto) {
        Insignia insignia = buscar(id);
        String nombre = dto.nombre().trim();
        if (insigniaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new BusinessRuleException("Ya existe una insignia con el nombre '" + nombre + "'");
        }
        aplicar(insignia, dto, nombre);
        return InsigniaResponseDTO.from(insignia);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Insignia insignia = buscar(id);
        if (!insignia.getEventos().isEmpty()) {
            throw new BusinessRuleException("No se puede eliminar la insignia porque la otorgan "
                    + insignia.getEventos().size() + " evento(s)");
        }
        if (usuarioInsigniaRepository.existsByInsigniaId(id)) {
            throw new BusinessRuleException("No se puede eliminar la insignia porque ya fue otorgada a usuarios");
        }
        insigniaRepository.delete(insignia);
    }

    private void aplicar(Insignia insignia, InsigniaRequestDTO dto, String nombre) {
        insignia.setNombre(nombre);
        insignia.setDescripcion(dto.descripcion());
        insignia.setIcono(dto.icono());
        insignia.setPuntos(dto.puntos());
    }

    private Insignia buscar(Integer id) {
        return insigniaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insignia", id));
    }
}
