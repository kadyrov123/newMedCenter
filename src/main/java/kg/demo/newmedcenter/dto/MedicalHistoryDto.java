package kg.demo.newmedcenter.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalHistoryDto {

    private Long id;

    @NotNull(message = "{medicalhistory.patient.required}")
    private Long patientId;

    private Long doctorId;

    @NotNull(message = "{medicalhistory.startdate.required}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "{medicalhistory.enddate.required}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @Size(max = 200, message = "{medicalhistory.diagnosis.size}")
    private String diagnosis;

    private String notes;

    @Valid
    private List<MedicalHistoryMedicationDto> medications = new ArrayList<>();
}
