package kg.demo.newmedcenter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO для чекбокса введения препарата.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdministrationCheckDto {
    private Integer administrationNumber; // Номер введения (1, 2, 3 и т.д.)
    private Boolean administered; // Был ли введен препарат
    private LocalDateTime administrationTime; // Время введения
}
