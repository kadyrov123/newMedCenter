package kg.demo.newmedcenter.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для передачи данных о препаратах между слоями приложения.
 * Используется для валидации входных данных и отображения информации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicationDto {

    private Long id;

    @NotBlank(message = "{medication.name.required}")
    @Size(min = 2, max = 200, message = "{medication.name.size}")
    private String name;

    @NotNull(message = "{medication.quantity.required}")
    @Min(value = 0, message = "{medication.quantity.min}")
    private Integer quantity;

    @Size(max = 500, message = "{medication.description.size}")
    private String description;
}
