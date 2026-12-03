package co.edu.cue.prestalibro;

import co.edu.cue.prestalibro.modelo.Estudiante;
import co.edu.cue.prestalibro.modelo.Libro;
import co.edu.cue.prestalibro.repositorio.EstudianteRepositorio;
import co.edu.cue.prestalibro.repositorio.LibroRepositorio;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements ApplicationRunner {

    private final EstudianteRepositorio estudiantes;
    private final LibroRepositorio libros;

    public DatosIniciales(EstudianteRepositorio estudiantes, LibroRepositorio libros) {
        this.estudiantes = estudiantes;
        this.libros = libros;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (estudiantes.count() == 0) {
            estudiantes.saveAll(List.of(
                    new Estudiante("20261001", "Ana María Gómez"),
                    new Estudiante("20261002", "Carlos Andrés Pérez"),
                    new Estudiante("20261003", "Laura Valentina Ríos"),
                    new Estudiante("20261004", "Santiago Morales"),
                    new Estudiante("20261005", "Daniela Ospina"),
                    new Estudiante("20261006", "Juan Felipe Cárdenas")));
        }
        if (libros.count() == 0) {
            libros.saveAll(List.of(
                    new Libro("978-0307474728", "Cien años de soledad", "Gabriel García Márquez", 5),
                    new Libro("978-0132350884", "Clean Code", "Robert C. Martin", 4),
                    new Libro("978-6070726198", "Ingeniería de software", "Ian Sommerville", 3),
                    new Libro("978-8432248320", "El túnel", "Ernesto Sabato", 3),
                    new Libro("978-6075228826", "Cálculo de una variable", "James Stewart", 2),
                    new Libro("978-9584254236", "La vorágine", "José Eustasio Rivera", 1),
                    new Libro("978-8478290598", "Estructuras de datos en Java", "Mark Allen Weiss", 0)));
        }
    }
}
