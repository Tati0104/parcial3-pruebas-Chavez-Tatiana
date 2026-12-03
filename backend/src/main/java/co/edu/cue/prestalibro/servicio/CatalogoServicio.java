package co.edu.cue.prestalibro.servicio;

import co.edu.cue.prestalibro.modelo.Estudiante;
import co.edu.cue.prestalibro.modelo.Libro;
import co.edu.cue.prestalibro.repositorio.EstudianteRepositorio;
import co.edu.cue.prestalibro.repositorio.LibroRepositorio;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogoServicio {

    private final LibroRepositorio libros;
    private final EstudianteRepositorio estudiantes;

    public CatalogoServicio(LibroRepositorio libros, EstudianteRepositorio estudiantes) {
        this.libros = libros;
        this.estudiantes = estudiantes;
    }

    public List<Libro> listarLibros() {
        return libros.findAll(Sort.by("id"));
    }

    public List<Estudiante> listarEstudiantes() {
        return estudiantes.findAll(Sort.by("nombre"));
    }
}
