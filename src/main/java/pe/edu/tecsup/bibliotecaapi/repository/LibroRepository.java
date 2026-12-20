package pe.edu.tecsup.bibliotecaapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.tecsup.bibliotecaapi.model.Libro;

public interface LibroRepository extends JpaRepository<Libro, Long> {
}
