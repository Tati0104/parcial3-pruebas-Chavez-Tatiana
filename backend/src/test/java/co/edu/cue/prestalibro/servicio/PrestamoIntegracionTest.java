// Parcial individual: el uso de IA está prohibido por las reglas del curso.
package co.edu.cue.prestalibro.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.edu.cue.prestalibro.modelo.Estudiante;
import co.edu.cue.prestalibro.modelo.Libro;
import co.edu.cue.prestalibro.repositorio.EstudianteRepositorio;
import co.edu.cue.prestalibro.repositorio.LibroRepositorio;
import co.edu.cue.prestalibro.repositorio.PrestamoRepositorio;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({PrestamoServicio.class, CalculadoraMulta.class})
class PrestamoIntegracionTest {

    @Autowired
    private PrestamoServicio servicio;

    @Autowired
    private EstudianteRepositorio estudiantes;

    @Autowired
    private LibroRepositorio libros;

    @Autowired
    private PrestamoRepositorio prestamos;

    @Test
    void prestarGuardaElPrestamoConFechaLimiteASieteDiasYDescuentaUnEjemplar() {
        Estudiante ana = crearEstudiante("Ana María Gómez");
        Libro tunel = crearLibro("El túnel", 2);

        DetallePrestamo prestamo = servicio.prestar(ana.getId(), tunel.getId(), LocalDate.of(2026, 12, 1));

        assertThat(prestamo.fechaLimite()).isEqualTo(LocalDate.of(2026, 12, 8));
        assertThat(prestamo.estado()).isEqualTo("ACTIVO");
        assertThat(prestamos.findById(prestamo.id())).isPresent();
        assertThat(libros.findById(tunel.getId()).orElseThrow().getEjemplaresDisponibles()).isEqualTo(1);
    }

    @Test
    void noPermitePrestarUnCuartoLibroSiYaTieneTresActivos() {
        Estudiante carlos = crearEstudiante("Carlos Pérez");
        Libro libro1 = crearLibro("Libro 1", 1);
        Libro libro2 = crearLibro("Libro 2", 1);
        Libro libro3 = crearLibro("Libro 3", 1);
        Libro libro4 = crearLibro("libro 4", 1);
        LocalDate fecha = LocalDate.of(2026, 12, 1);

        servicio.prestar(carlos.getId(), Libro1.getId(), fecha);
        servicio.prestar(carlos.getId(), Libro2.getId(), fecha);
        servicio.prestar(carlos.getId(), Libro3.getId(), fecha);

        assertThatThrownBy(() -> servicio.prestar(carlos.getId(), libro4.getId(), fecha))
            .isInstanceOf(OperacionNoPermitidaException.class)
            .hasMessage("El estudiante ya tiene 3 préstamos activos");

        assertThat(prestamos.countByEstudianteIdAndFechaDevolucionIsNull(carlos.getId()))
            .isEqualTo(3);
        }

        @Test 
        void calculaLaMultaPorRetrasoYAplicaElTopeDeVeinteMil() {
            Estudiante laura = crearEstudiante("Laura Ríos");
        Libro libro1 = crearLibro("Libro A", 1);
        Libro libro2 = crearLibro("Libro B", 1);
        LocalDate fechaPrestamo = LocalDate.of(2026, 12, 1);

        DetallePrestamo prestamo1 = servicio.prestar(laura.getId(), libro1.getId(), fechaPrestamo);
        DetallePrestamo prestamo2 = servicio.prestar(laura.getId(), libro2.getId(), fechaPrestamo);

        DetallePrestamo devuelto1 = servicio.devolver(prestamo1.id(), LocalDate.of(2026, 12, 11));
        DetallePrestamo devuelto2 = servicio.devolver(prestamo2.id(), LocalDate.of(2027, 1, 15));

        assertThat(devuelto1.multa()).isEqualTo(3000);
        assertThat(devuelto1.estado()).isEqualTo("Devuelto");
        assertThat(devuelto2.multa()).isEqualTo(20000);
        }

        @Test
        void noPermiteDevolverDosVecesElMismoPrestamo() {
            
        Estudiante santiago = crearEstudiante("Santiago Morales");
        Libro libro = crearLibro("Libro C", 1);

        DetallePrestamo prestamo = servicio.prestar(santiago.getId(), libro.getId(), LocalDate.of(2026, 12, 1));
        servicio.devolver(prestamo.id(), LocalDate.of(2026, 12, 5));

        assertThatThrownBy(() -> servicio.devolver(prestamo.id(), LocalDate.of(2026, 12, 20)))
                .isInstanceOf(OperacionNoPermitidaException.class)
                .hasMessage("El préstamo ya fue devuelto");

        assertThat(prestamos.findById(prestamo.id()).orElseThrow().getFechaDevolucion())
                .isEqualTo(LocalDate.of(2026, 12, 5));
        }

        @Test 
        void devolverElDiaDeLaFechaLimiteNoGeneraMulta() {

        Estudiante daniela = crearEstudiante("Daniela Ospina");
        Libro libro = crearLibro("Libro D", 1);

        DetallePrestamo prestamo = servicio.prestar(daniela.getId(), libro.getId(), LocalDate.of(2026, 12, 1));
        DetallePrestamo devuelto = servicio.devolver(prestamo.id(), LocalDate.of(2026, 12, 8));

        assertThat(devuelto.multa()).isEqualTo(0);
        assertThat(devuelto.estado()).isEqualTo("DEVUELTO");
        }

    private Estudiante crearEstudiante(String nombre) {
        return estudiantes.save(new Estudiante("cod-" + nombre, nombre));
    }

    private Libro crearLibro(String titulo, int ejemplares) {
        return libros.save(new Libro("isbn-" + titulo, titulo, "Autor de prueba", ejemplares));
    }
}
