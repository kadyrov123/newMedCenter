package kg.demo.newmedcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalHistoryMedicationDto {

    private Long id;

    @NotNull(message = "{medicalhistorymedication.medication.required}")
    private Long medicationId;

    private String medicationName; // Для отображения

    @NotBlank(message = "{medicalhistorymedication.frequency.required}")
    @Size(max = 100, message = "{medicalhistorymedication.frequency.size}")
    private String frequency;

    @Size(max = 500, message = "{medicalhistorymedication.description.size}")
    private String description;

    private List<LocalDate> scheduleDates = new ArrayList<>();
}
