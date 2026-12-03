package co.edu.cue.prestalibro.servicio;

import co.edu.cue.prestalibro.modelo.Prestamo;
import java.time.LocalDate;

public record DetallePrestamo(
        Long id,
        Long estudianteId,
        String nombreEstudiante,
        Long libroId,
        String tituloLibro,
        LocalDate fechaPrestamo,
        LocalDate fechaLimite,
        LocalDate fechaDevolucion,
        int multa,
        String estado) {

    public static DetallePrestamo de(Prestamo prestamo) {
        return new DetallePrestamo(
                prestamo.getId(),
                prestamo.getEstudiante().getId(),
                prestamo.getEstudiante().getNombre(),
                prestamo.getLibro().getId(),
                prestamo.getLibro().getTitulo(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaLimite(),
                prestamo.getFechaDevolucion(),
                prestamo.getMulta(),
                prestamo.estaActivo() ? "ACTIVO" : "DEVUELTO");
    }
}
