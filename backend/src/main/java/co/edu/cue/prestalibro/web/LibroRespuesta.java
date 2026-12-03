package co.edu.cue.prestalibro.web;

import co.edu.cue.prestalibro.modelo.Libro;

public record LibroRespuesta(Long id, String isbn, String titulo, String autor, int ejemplaresDisponibles) {

    static LibroRespuesta de(Libro libro) {
        return new LibroRespuesta(libro.getId(), libro.getIsbn(), libro.getTitulo(), libro.getAutor(),
                libro.getEjemplaresDisponibles());
    }
}
