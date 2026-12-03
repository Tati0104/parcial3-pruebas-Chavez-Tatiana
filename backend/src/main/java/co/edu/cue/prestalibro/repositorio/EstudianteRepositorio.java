package co.edu.cue.prestalibro.repositorio;

import co.edu.cue.prestalibro.modelo.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstudianteRepositorio extends JpaRepository<Estudiante, Long> {
}
