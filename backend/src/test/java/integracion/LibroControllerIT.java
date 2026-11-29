package integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import upeu.bibliotech_v2.BibliotechV2Application;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.controller.LibroController;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.service.LibroService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** @WebMvcTest + MockMvc sobre el controlador de libros: 200, 201, 400 y 404. */
@WebMvcTest(LibroController.class)
@ContextConfiguration(classes = BibliotechV2Application.class)
class LibroControllerIT {

    @Autowired MockMvc mockMvc;
    @MockitoBean LibroService libroService;

    @Test
    @DisplayName("GET /api/libros → 200 con la lista y el estado calculado")
    void listar_200() throws Exception {
        when(libroService.listar()).thenReturn(List.of(
                new Libro("978-1", "Clean Code", "Robert Martin", 2),
                new Libro("978-2", "Refactoring", "Martin Fowler", 0)));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"))
                .andExpect(jsonPath("$[1].estado").value("NO DISPONIBLE"));
    }

    @Test
    @DisplayName("POST /api/libros válido → 201")
    void registrar_201() throws Exception {
        Libro guardado = new Libro("978-1", "Clean Code", "Robert Martin", 2);
        guardado.setId(4L);
        when(libroService.registrar(any(Libro.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-1\",\"titulo\":\"Clean Code\",\"autor\":\"Robert Martin\",\"ejemplaresDisponibles\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.isbn").value("978-1"));
    }

    @Test
    @DisplayName("POST /api/libros sin ISBN → 400 con mensaje")
    void registrar_400() throws Exception {
        when(libroService.registrar(any(Libro.class))).thenThrow(new ReglaNegocioException("El ISBN es obligatorio"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Clean Code\",\"autor\":\"Robert Martin\",\"ejemplaresDisponibles\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El ISBN es obligatorio"));
    }

    @Test
    @DisplayName("POST /api/libros con JSON mal formado → 400 sin llegar al servicio")
    void registrar_jsonInvalido_400() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{isbn:"))
                .andExpect(status().isBadRequest());

        verify(libroService, never()).registrar(any());
    }

    @Test
    @DisplayName("GET /api/libros/{id} inexistente → 404")
    void buscar_404() throws Exception {
        when(libroService.buscar(99L)).thenThrow(new RecursoNoEncontradoException("El libro no existe"));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El libro no existe"));
    }

    @Test
    @DisplayName("POST /api/libros que choca con la restricción UNIQUE (registro simultáneo) → 400, no 500")
    void registrar_violacionUnique_400() throws Exception {
        when(libroService.registrar(any(Libro.class)))
                .thenThrow(new org.springframework.dao.DataIntegrityViolationException("uk_isbn"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-1\",\"titulo\":\"Clean Code\",\"autor\":\"Robert Martin\",\"ejemplaresDisponibles\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El registro viola una restricción de unicidad"));
    }

    @Test
    @DisplayName("GET /api/libros/{id} existente → 200")
    void buscar_200() throws Exception {
        when(libroService.buscar(1L)).thenReturn(new Libro("978-1", "Clean Code", "Robert Martin", 2));

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"));
    }
}
