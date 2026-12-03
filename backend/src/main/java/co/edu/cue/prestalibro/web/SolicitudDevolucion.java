package co.edu.cue.prestalibro.web;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record SolicitudDevolucion(
        @NotNull(message = "La fecha de devolución es obligatoria") LocalDate fechaDevolucion) {
}
