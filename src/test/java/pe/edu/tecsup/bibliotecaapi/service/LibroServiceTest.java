package pe.edu.tecsup.bibliotecaapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pe.edu.tecsup.bibliotecaapi.dto.LibroRequest;
import pe.edu.tecsup.bibliotecaapi.dto.LibroResponse;
import pe.edu.tecsup.bibliotecaapi.exception.RecursoNoEncontradoException;
import pe.edu.tecsup.bibliotecaapi.mapper.LibroMapper;
import pe.edu.tecsup.bibliotecaapi.model.Autor;
import pe.edu.tecsup.bibliotecaapi.model.Libro;
import pe.edu.tecsup.bibliotecaapi.repository.AutorRepository;
import pe.edu.tecsup.bibliotecaapi.repository.LibroRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de LibroService: los repositorios se simulan con Mockito
 * y se usa el mapper real generado por MapStruct. No necesita base de datos.
 */
@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private LibroRepository libroRepository;

    @Mock
    private AutorRepository autorRepository;

    @Spy
    private LibroMapper mapper = Mappers.getMapper(LibroMapper.class);

    @InjectMocks
    private LibroService service;

    private Autor autor;
    private Libro libro;

    @BeforeEach
    void setUp() {
        autor = new Autor();
        autor.setId(2L);
        autor.setNombre("Gabriel García Márquez");
        autor.setNacionalidad("Colombiana");

        libro = new Libro();
        libro.setId(4L);
        libro.setTitulo("Cien años de soledad");
        libro.setIsbn("9788497592208");
        libro.setAnioPublicacion(1967);
        libro.setPrecio(new BigDecimal("74.90"));
        libro.setAutor(autor);
    }

    @Test
    @DisplayName("crear: guarda el libro con su autor y devuelve el nombre del autor")
    void crear_conAutorExistente_devuelveLibroCreado() {
        LibroRequest request = new LibroRequest("Del amor y otros demonios", "9788497592529",
                1994, new BigDecimal("39.90"), 2L);
        when(autorRepository.findById(2L)).thenReturn(Optional.of(autor));
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> {
            Libro l = inv.getArgument(0);
            l.setId(9L);
            return l;
        });

        LibroResponse respuesta = service.crear(request);

        assertThat(respuesta.id()).isEqualTo(9L);
        assertThat(respuesta.titulo()).isEqualTo("Del amor y otros demonios");
        assertThat(respuesta.autor()).isEqualTo("Gabriel García Márquez");

        ArgumentCaptor<Libro> guardado = ArgumentCaptor.forClass(Libro.class);
        verify(libroRepository).save(guardado.capture());
        assertThat(guardado.getValue().getAutor()).isSameAs(autor);
        assertThat(guardado.getValue().getPrecio()).isEqualByComparingTo("39.90");
    }

    @Test
    @DisplayName("crear: si el autor no existe lanza RecursoNoEncontradoException y no guarda")
    void crear_conAutorInexistente_lanzaExcepcion() {
        LibroRequest request = new LibroRequest("Libro de prueba", "9788420471884",
                2010, new BigDecimal("50.00"), 99L);
        when(autorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Autor 99 no encontrado");

        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("buscar: devuelve el libro con el nombre del autor")
    void buscar_idExistente_devuelveLibro() {
        when(libroRepository.findById(4L)).thenReturn(Optional.of(libro));

        LibroResponse respuesta = service.buscar(4L);

        assertThat(respuesta.id()).isEqualTo(4L);
        assertThat(respuesta.titulo()).isEqualTo("Cien años de soledad");
        assertThat(respuesta.anioPublicacion()).isEqualTo(1967);
        assertThat(respuesta.autor()).isEqualTo("Gabriel García Márquez");
    }

    @Test
    @DisplayName("buscar: si el libro no existe lanza RecursoNoEncontradoException")
    void buscar_idInexistente_lanzaExcepcion() {
        when(libroRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(999L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Libro 999 no encontrado");
    }

    @Test
    @DisplayName("listar: con título filtra con findByTituloContainingIgnoreCase")
    void listar_conTitulo_usaFiltro() {
        Pageable pageable = PageRequest.of(0, 20);
        when(libroRepository.findByTituloContainingIgnoreCase("soledad", pageable))
                .thenReturn(new PageImpl<>(List.of(libro), pageable, 1));

        Page<LibroResponse> pagina = service.listar("soledad", pageable);

        assertThat(pagina.getTotalElements()).isEqualTo(1);
        assertThat(pagina.getContent()).extracting(LibroResponse::titulo)
                .containsExactly("Cien años de soledad");
        verify(libroRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("listar: sin título (o en blanco) devuelve todos con findAll")
    void listar_sinTitulo_usaFindAll() {
        Pageable pageable = PageRequest.of(0, 3);
        when(libroRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(libro), pageable, 8));

        Page<LibroResponse> sinTitulo = service.listar(null, pageable);
        Page<LibroResponse> enBlanco = service.listar("   ", pageable);

        assertThat(sinTitulo.getTotalElements()).isEqualTo(8);
        assertThat(enBlanco.getTotalElements()).isEqualTo(8);
        verify(libroRepository, never()).findByTituloContainingIgnoreCase(any(), any());
    }
}
