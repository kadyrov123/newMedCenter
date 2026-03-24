package kg.demo.newmedcenter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO для информации о пациенте с его препаратами для медсестры.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NursePatientDto {
    private Long patientId;
    private String patientFullName;
    private Long medicalHistoryId;
    private String diagnosis;
    private LocalDate treatmentStartDate;
    private LocalDate treatmentEndDate;
    private List<PatientMedicationDto> medications = new ArrayList<>();
}
