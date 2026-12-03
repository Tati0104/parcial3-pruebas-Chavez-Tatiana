package co.edu.cue.prestalibro.repositorio;

import co.edu.cue.prestalibro.modelo.Prestamo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepositorio extends JpaRepository<Prestamo, Long> {

    long countByEstudianteIdAndFechaDevolucionIsNull(Long estudianteId);

    List<Prestamo> findByFechaDevolucionIsNullOrderByIdAsc();
}
