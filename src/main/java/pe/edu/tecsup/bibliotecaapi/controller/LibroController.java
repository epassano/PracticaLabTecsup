package pe.edu.tecsup.bibliotecaapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.tecsup.bibliotecaapi.dto.LibroRequest;
import pe.edu.tecsup.bibliotecaapi.dto.LibroResponse;
import pe.edu.tecsup.bibliotecaapi.service.LibroService;

import java.net.URI;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final LibroService service;

    /** POST /api/libros: 201 Created con el libro creado. */
    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest request) {
        LibroResponse creado = service.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    /**
     * GET /api/libros?titulo=&page=&size=&sort=campo,asc|desc
     * Listado paginado y ordenado; titulo es opcional.
     */
    @GetMapping
    public Page<LibroResponse> listar(@RequestParam(required = false) String titulo,
                                      Pageable pageable) {
        return service.listar(titulo, pageable);
    }

    /** GET /api/libros/{id}: 200 OK con el libro, o 404 si no existe. */
    @GetMapping("/{id}")
    public LibroResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
}
