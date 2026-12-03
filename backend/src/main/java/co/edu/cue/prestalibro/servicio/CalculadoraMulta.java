package co.edu.cue.prestalibro.servicio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

@Component
public class CalculadoraMulta {

    public static final int VALOR_POR_DIA = 1_000;
    public static final int TOPE = 20_000;

    public long diasDeRetraso(LocalDate fechaLimite, LocalDate fechaDevolucion) {
        return Math.max(0, ChronoUnit.DAYS.between(fechaLimite, fechaDevolucion));
    }

    public int calcular(LocalDate fechaLimite, LocalDate fechaDevolucion) {
        long multa = diasDeRetraso(fechaLimite, fechaDevolucion) * VALOR_POR_DIA;
        return (int) Math.min(multa, TOPE);
    }
}
