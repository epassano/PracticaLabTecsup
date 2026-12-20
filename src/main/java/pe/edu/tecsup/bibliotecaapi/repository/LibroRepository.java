package pe.edu.tecsup.bibliotecaapi.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.tecsup.bibliotecaapi.model.Libro;

import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Trae el libro junto con su autor en una sola consulta (evita una consulta extra por el LAZY)
    @Override
    @EntityGraph(attributePaths = "autor")
    Optional<Libro> findById(Long id);
}
