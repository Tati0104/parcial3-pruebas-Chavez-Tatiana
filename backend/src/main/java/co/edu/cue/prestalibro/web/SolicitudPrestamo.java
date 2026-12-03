package co.edu.cue.prestalibro.web;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record SolicitudPrestamo(
        @NotNull(message = "El estudiante es obligatorio") Long estudianteId,
        @NotNull(message = "El libro es obligatorio") Long libroId,
        @NotNull(message = "La fecha del préstamo es obligatoria") LocalDate fechaPrestamo) {
}
