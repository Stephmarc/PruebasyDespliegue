package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.repository.EstudianteRepository;

import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    public List<Estudiante> listar() {
        return estudianteRepository.findAll();
    }

    /** RN-02: registrar estudiante; el estado inicial siempre es ACTIVO. */
    public Estudiante registrar(Estudiante estudiante) {
        ValidadorReglas.validarEstudiante(estudiante);
        String dni = estudiante.getDni().trim();
        if (estudianteRepository.existsByDni(dni)) {
            throw new ReglaNegocioException("Ya existe un estudiante con el DNI " + dni);
        }
        estudiante.setId(null);
        estudiante.setDni(dni);
        estudiante.setNombre(estudiante.getNombre().trim());
        estudiante.setEstado(Estudiante.ACTIVO);
        return estudianteRepository.save(estudiante);
    }
}
