package pe.edu.tecsup.bibliotecaapi.dto;

import java.math.BigDecimal;

public record LibroResponse(
        Long id,
        String titulo,
        String isbn,
        Integer anioPublicacion,
        BigDecimal precio,
        String autor) {
}
