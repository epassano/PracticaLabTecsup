package pe.edu.tecsup.bibliotecaapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.tecsup.bibliotecaapi.model.Autor;

public interface AutorRepository extends JpaRepository<Autor, Long> {
}
