package pe.edu.tecsup.bibliotecaapi.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.edu.tecsup.bibliotecaapi.dto.LibroRequest;
import pe.edu.tecsup.bibliotecaapi.dto.LibroResponse;
import pe.edu.tecsup.bibliotecaapi.model.Libro;

@Mapper(componentModel = "spring")
public interface LibroMapper {

    // El autor se asigna en el servicio, después de buscarlo por su id
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "autor", ignore = true)
    Libro toEntity(LibroRequest request);

    // La respuesta incluye solo el nombre del autor, no la entidad
    @Mapping(target = "autor", source = "autor.nombre")
    LibroResponse toResponse(Libro libro);
}
