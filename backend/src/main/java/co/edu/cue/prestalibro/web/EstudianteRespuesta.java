package co.edu.cue.prestalibro.web;

import co.edu.cue.prestalibro.modelo.Estudiante;

public record EstudianteRespuesta(Long id, String codigo, String nombre) {

    static EstudianteRespuesta de(Estudiante estudiante) {
        return new EstudianteRespuesta(estudiante.getId(), estudiante.getCodigo(), estudiante.getNombre());
    }
}
