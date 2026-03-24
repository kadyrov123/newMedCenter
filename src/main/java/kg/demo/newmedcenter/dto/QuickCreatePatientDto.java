package kg.demo.newmedcenter.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kg.demo.newmedcenter.entity.Patient;
import lombok.Data;

@Data
public class QuickCreatePatientDto {

    @NotBlank(message = "{patient.quickcreate.fullname.required}")
    @Size(max = 100, message = "{patient.quickcreate.fullname.size}")
    private String fullName;

    @NotNull(message = "{patient.quickcreate.age.required}")
    @Min(value = 1, message = "{patient.quickcreate.age.min}")
    @Max(value = 150, message = "{patient.quickcreate.age.max}")
    private Integer age;

    @NotNull(message = "{patient.quickcreate.gender.required}")
    private Patient.Gender gender;
}
