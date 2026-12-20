package pe.edu.tecsup.bibliotecaapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.tecsup.bibliotecaapi.dto.LibroRequest;
import pe.edu.tecsup.bibliotecaapi.dto.LibroResponse;
import pe.edu.tecsup.bibliotecaapi.exception.RecursoNoEncontradoException;
import pe.edu.tecsup.bibliotecaapi.mapper.LibroMapper;
import pe.edu.tecsup.bibliotecaapi.model.Autor;
import pe.edu.tecsup.bibliotecaapi.model.Libro;
import pe.edu.tecsup.bibliotecaapi.repository.AutorRepository;
import pe.edu.tecsup.bibliotecaapi.repository.LibroRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final LibroMapper mapper;

    /**
     * Registra un libro. Si el autor no existe lanza RecursoNoEncontradoException (404).
     */
    @Transactional
    public LibroResponse crear(LibroRequest request) {
        Autor autor = autorRepository.findById(request.autorId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Autor " + request.autorId() + " no encontrado"));

        Libro libro = mapper.toEntity(request);
        libro.setAutor(autor);

        Libro guardado = libroRepository.save(libro);
        log.info("Libro creado: id={}, titulo={}", guardado.getId(), guardado.getTitulo());

        return mapper.toResponse(guardado);
    }

    /**
     * Busca un libro por su id. Si no existe lanza RecursoNoEncontradoException (404).
     */
    public LibroResponse buscar(Long id) {
        return libroRepository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> {
                    log.warn("Libro {} no encontrado", id);
                    return new RecursoNoEncontradoException("Libro " + id + " no encontrado");
                });
    }
}
