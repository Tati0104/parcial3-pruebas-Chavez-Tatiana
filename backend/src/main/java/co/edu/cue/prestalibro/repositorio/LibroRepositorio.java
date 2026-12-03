package co.edu.cue.prestalibro.repositorio;

import co.edu.cue.prestalibro.modelo.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepositorio extends JpaRepository<Libro, Long> {
}
