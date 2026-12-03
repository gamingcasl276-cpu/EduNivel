
package bo.edu.edunivel.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import bo.edu.edunivel.model.Estudiante;
import bo.edu.edunivel.model.OrientacionVocacional;

public interface OrientacionVocacionalRepository
        extends JpaRepository<OrientacionVocacional, Long> {

    List<OrientacionVocacional>
        findByEstudianteOrderByFechaRegistroDesc(Estudiante estudiante);
}
