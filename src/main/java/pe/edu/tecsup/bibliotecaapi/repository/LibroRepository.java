package pe.edu.tecsup.bibliotecaapi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.tecsup.bibliotecaapi.model.Libro;

import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Trae el libro junto con su autor en una sola consulta (evita una consulta extra por el LAZY)
    @Override
    @EntityGraph(attributePaths = "autor")
    Optional<Libro> findById(Long id);

    // Listado paginado con el autor cargado (evita N+1)
    @Override
    @EntityGraph(attributePaths = "autor")
    Page<Libro> findAll(Pageable pageable);

    // Filtro por título: contiene el texto, sin distinguir mayúsculas de minúsculas
    @EntityGraph(attributePaths = "autor")
    Page<Libro> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);
}
