// Parcial individual: el uso de IA está prohibido por las reglas del curso.
package co.edu.cue.prestalibro.web;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.edu.cue.prestalibro.servicio.DetallePrestamo;
import co.edu.cue.prestalibro.servicio.PrestamoServicio;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PrestamoController.class)
class PrestamoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PrestamoServicio servicio;

    @Test
    void listaLosPrestamosActivos() throws Exception {
        when(servicio.listarActivos()).thenReturn(List.of(prestamoActivo(1L)));

        mockMvc.perform(get("/api/prestamos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].tituloLibro").value("El túnel"))
                .andExpect(jsonPath("$[0].fechaLimite").value("2026-12-08"))
                .andExpect(jsonPath("$[0].estado").value("ACTIVO"));
    }

    private DetallePrestamo prestamoActivo(Long id) {
        return new DetallePrestamo(id, 1L, "Ana María Gómez", 4L, "El túnel",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 8), null, 0, "ACTIVO");
    }

    @Test 

    void crearPrestamoResponde201ConLocation() throws Exception {
        Exception {
        when(servicio.prestar(1L, 4L, LocalDate.of(2026, 12, 1))).thenReturn(prestamoActivo(7L));

     mockMvc.perform(post("/api/prestamos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUERPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/prestamos/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));

        verify(servicio).prestar(1L, 4L, LocalDate.of(2026, 12, 1));
    }

    @Test
    void sinFechaDePrestamoResponde400YNoLlamaAlServicio() throws Exception {
        mockMvc.perform(post("/api/prestamos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\": 1, \"libroId\": 4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La fecha del préstamo es obligatoria"));

        verifyNoInteractions(servicio);
    }
}
