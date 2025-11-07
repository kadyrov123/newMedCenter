package kg.demo.newmedcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiseaseRecordDto {

    private Long id;

    @NotNull(message = "Patient is required")
    private Long patientId;

    private Long doctorId;

    @NotNull(message = "Visit date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate visitDate;

    @NotBlank(message = "Diagnosis is required")
    @Size(max = 200, message = "Diagnosis must not exceed 200 characters")
    private String diagnosis;

    @NotBlank(message = "Symptoms are required")
    private String symptoms;

    private String treatment;

    private String notes;
}
