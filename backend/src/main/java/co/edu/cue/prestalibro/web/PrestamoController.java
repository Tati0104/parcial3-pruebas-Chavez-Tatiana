package co.edu.cue.prestalibro.web;

import co.edu.cue.prestalibro.servicio.DetallePrestamo;
import co.edu.cue.prestalibro.servicio.PrestamoServicio;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoServicio servicio;

    public PrestamoController(PrestamoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<DetallePrestamo> listarActivos() {
        return servicio.listarActivos();
    }

    @GetMapping("/{id}")
    public DetallePrestamo buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    public ResponseEntity<DetallePrestamo> prestar(@Valid @RequestBody SolicitudPrestamo solicitud) {
        DetallePrestamo prestamo = servicio.prestar(
                solicitud.estudianteId(), solicitud.libroId(), solicitud.fechaPrestamo());
        return ResponseEntity.created(URI.create("/api/prestamos/" + prestamo.id())).body(prestamo);
    }

    @PostMapping("/{id}/devolucion")
    public DetallePrestamo devolver(@PathVariable Long id, @Valid @RequestBody SolicitudDevolucion solicitud) {
        return servicio.devolver(id, solicitud.fechaDevolucion());
    }
}
