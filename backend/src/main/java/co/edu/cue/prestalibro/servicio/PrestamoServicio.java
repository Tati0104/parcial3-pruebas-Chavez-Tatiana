package co.edu.cue.prestalibro.servicio;

import co.edu.cue.prestalibro.modelo.Estudiante;
import co.edu.cue.prestalibro.modelo.Libro;
import co.edu.cue.prestalibro.modelo.Prestamo;
import co.edu.cue.prestalibro.repositorio.EstudianteRepositorio;
import co.edu.cue.prestalibro.repositorio.LibroRepositorio;
import co.edu.cue.prestalibro.repositorio.PrestamoRepositorio;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PrestamoServicio {

    public static final int MAXIMO_PRESTAMOS_ACTIVOS = 3;
    public static final int DIAS_DE_PRESTAMO = 7;

    private final PrestamoRepositorio prestamos;
    private final EstudianteRepositorio estudiantes;
    private final LibroRepositorio libros;
    private final CalculadoraMulta calculadora;

    public PrestamoServicio(PrestamoRepositorio prestamos, EstudianteRepositorio estudiantes,
            LibroRepositorio libros, CalculadoraMulta calculadora) {
        this.prestamos = prestamos;
        this.estudiantes = estudiantes;
        this.libros = libros;
        this.calculadora = calculadora;
    }

    public DetallePrestamo prestar(Long estudianteId, Long libroId, LocalDate fechaPrestamo) {
        Estudiante estudiante = estudiantes.findById(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el estudiante " + estudianteId));
        Libro libro = libros.findById(libroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el libro " + libroId));

        if (prestamos.countByEstudianteIdAndFechaDevolucionIsNull(estudianteId) >= MAXIMO_PRESTAMOS_ACTIVOS) {
            throw new OperacionNoPermitidaException(
                    "El estudiante ya tiene " + MAXIMO_PRESTAMOS_ACTIVOS + " préstamos activos");
        }
        if (!libro.tieneEjemplares()) {
            throw new OperacionNoPermitidaException("El libro no tiene ejemplares disponibles");
        }

        libro.entregarEjemplar();
        Prestamo prestamo = new Prestamo(estudiante, libro, fechaPrestamo, fechaPrestamo.plusDays(DIAS_DE_PRESTAMO));
        return DetallePrestamo.de(prestamos.save(prestamo));
    }

    public DetallePrestamo devolver(Long prestamoId, LocalDate fechaDevolucion) {
        Prestamo prestamo = buscarPrestamo(prestamoId);

        if (!prestamo.estaActivo()) {
            throw new OperacionNoPermitidaException("El préstamo ya fue devuelto");
        }
        if (fechaDevolucion.isBefore(prestamo.getFechaPrestamo())) {
            throw new DatoInvalidoException("La fecha de devolución no puede ser anterior a la fecha del préstamo");
        }

        int multa = calculadora.calcular(prestamo.getFechaLimite(), fechaDevolucion);
        prestamo.registrarDevolucion(fechaDevolucion, multa);
        prestamo.getLibro().recibirEjemplar();
        return DetallePrestamo.de(prestamo);
    }

    @Transactional(readOnly = true)
    public DetallePrestamo buscar(Long prestamoId) {
        return DetallePrestamo.de(buscarPrestamo(prestamoId));
    }

    @Transactional(readOnly = true)
    public List<DetallePrestamo> listarActivos() {
        return prestamos.findByFechaDevolucionIsNullOrderByIdAsc().stream()
                .map(DetallePrestamo::de)
                .toList();
    }

    private Prestamo buscarPrestamo(Long prestamoId) {
        return prestamos.findById(prestamoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el préstamo " + prestamoId));
    }
}
