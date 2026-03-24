package kg.demo.newmedcenter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO для препарата пациента с информацией о введении.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedicationDto {
    private Long medicalHistoryMedicationId;
    private String medicationName;
    private String frequency;
    private Integer frequencyCount; // Количество раз в день (извлечено из frequency)
    private String description;
    private List<AdministrationCheckDto> administrations = new ArrayList<>();
}
