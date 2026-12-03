package co.edu.cue.prestalibro.web;

import co.edu.cue.prestalibro.servicio.CatalogoServicio;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoServicio servicio;

    public CatalogoController(CatalogoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/libros")
    public List<LibroRespuesta> listarLibros() {
        return servicio.listarLibros().stream().map(LibroRespuesta::de).toList();
    }

    @GetMapping("/estudiantes")
    public List<EstudianteRespuesta> listarEstudiantes() {
        return servicio.listarEstudiantes().stream().map(EstudianteRespuesta::de).toList();
    }
}
