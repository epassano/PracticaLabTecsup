package pe.edu.tecsup.bibliotecaapi.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.tecsup.bibliotecaapi.dto.LibroRequest;
import pe.edu.tecsup.bibliotecaapi.dto.LibroResponse;
import pe.edu.tecsup.bibliotecaapi.exception.RecursoNoEncontradoException;
import pe.edu.tecsup.bibliotecaapi.service.LibroService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas unitarias de LibroController con MockMvc: el servicio se simula,
 * así que se prueban solo la capa web, las validaciones y el GlobalExceptionHandler.
 */
@WebMvcTest(LibroController.class)
class LibroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibroService service;

    private final LibroResponse cienAnios = new LibroResponse(4L, "Cien años de soledad",
            "9788497592208", 1967, new BigDecimal("74.90"), "Gabriel García Márquez");

    @Test
    @DisplayName("POST /api/libros con datos válidos: 201 Created y cabecera Location")
    void crear_datosValidos_devuelve201() throws Exception {
        when(service.crear(any(LibroRequest.class))).thenReturn(new LibroResponse(9L,
                "Travesuras de la niña mala", "9788420471860", 2006, new BigDecimal("64.90"),
                "Mario Vargas Llosa"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Travesuras de la niña mala", "isbn": "9788420471860",
                                 "anioPublicacion": 2006, "precio": 64.90, "autorId": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/libros/9"))
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.autor").value("Mario Vargas Llosa"));
    }

    @Test
    @DisplayName("POST /api/libros con título vacío y precio negativo: 400 con el detalle de cada campo")
    void crear_datosInvalidos_devuelve400() throws Exception {
        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "", "isbn": "9788420471877",
                                 "anioPublicacion": 2006, "precio": -10, "autorId": 1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.titulo").exists())
                .andExpect(jsonPath("$.errores.precio").value("El precio debe ser mayor que 0"));

        verify(service, never()).crear(any());
    }

    @Test
    @DisplayName("POST /api/libros con autor inexistente: 404 Not Found")
    void crear_autorInexistente_devuelve404() throws Exception {
        when(service.crear(any(LibroRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Autor 99 no encontrado"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Libro de prueba", "isbn": "9788420471884",
                                 "anioPublicacion": 2010, "precio": 50.00, "autorId": 99}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Autor 99 no encontrado"));
    }

    @Test
    @DisplayName("GET /api/libros/4: 200 OK con el libro y su autor")
    void buscar_idExistente_devuelve200() throws Exception {
        when(service.buscar(4L)).thenReturn(cienAnios);

        mockMvc.perform(get("/api/libros/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Cien años de soledad"))
                .andExpect(jsonPath("$.autor").value("Gabriel García Márquez"));
    }

    @Test
    @DisplayName("GET /api/libros/999: 404 Not Found")
    void buscar_idInexistente_devuelve404() throws Exception {
        when(service.buscar(999L)).thenThrow(new RecursoNoEncontradoException("Libro 999 no encontrado"));

        mockMvc.perform(get("/api/libros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"));
    }

    @Test
    @DisplayName("GET /api/libros?titulo=soledad&size=3: pasa el filtro y la paginación al servicio")
    void listar_conTituloYPaginacion_devuelvePagina() throws Exception {
        Pageable pageable = PageRequest.of(0, 3);
        when(service.listar(eq("soledad"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(cienAnios), pageable, 1));

        mockMvc.perform(get("/api/libros").param("titulo", "soledad").param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("Cien años de soledad"))
                .andExpect(jsonPath("$.page.size").value(3))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        verify(service).listar(eq("soledad"), eq(PageRequest.of(0, 3)));
    }

    @Test
    @DisplayName("GET /api/libros sin parámetros: titulo null y página por defecto (0, 20)")
    void listar_sinTitulo_pasaNullYPaginaPorDefecto() throws Exception {
        when(service.listar(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(cienAnios), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(4))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(20));

        verify(service).listar(isNull(), eq(PageRequest.of(0, 20)));
    }
}
