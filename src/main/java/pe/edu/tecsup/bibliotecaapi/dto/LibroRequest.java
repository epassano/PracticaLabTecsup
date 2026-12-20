package pe.edu.tecsup.bibliotecaapi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LibroRequest(

        @NotBlank(message = "El título es obligatorio")
        @Size(min = 2, max = 120, message = "El título debe tener entre 2 y 120 caracteres")
        String titulo,

        @NotBlank(message = "El ISBN es obligatorio")
        @Size(min = 10, max = 13, message = "El ISBN debe tener entre 10 y 13 caracteres")
        String isbn,

        @NotNull(message = "El año de publicación es obligatorio")
        @Min(value = 1450, message = "El año de publicación debe ser mayor o igual a 1450")
        @Max(value = 2026, message = "El año de publicación debe ser menor o igual a 2026")
        Integer anioPublicacion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor que 0")
        BigDecimal precio,

        @NotNull(message = "El autor es obligatorio")
        Long autorId) {
}
