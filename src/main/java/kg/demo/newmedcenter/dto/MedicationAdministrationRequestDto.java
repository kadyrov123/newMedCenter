package kg.demo.newmedcenter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для запроса на отметку введения препарата.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicationAdministrationRequestDto {
    private Long medicalHistoryMedicationId;
    private Integer administrationNumber;
    private Boolean administered; // true - отметить как введенный, false - снять отметку
}
