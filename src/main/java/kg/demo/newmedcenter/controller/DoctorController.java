package kg.demo.newmedcenter.controller;

import jakarta.validation.Valid;
import kg.demo.newmedcenter.dto.DiseaseRecordDto;
import kg.demo.newmedcenter.dto.PatientDto;
import kg.demo.newmedcenter.entity.DiseaseRecord;
import kg.demo.newmedcenter.entity.Patient;
import kg.demo.newmedcenter.service.DiseaseRecordService;
import kg.demo.newmedcenter.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final PatientService patientService;
    private final DiseaseRecordService diseaseRecordService;
    private final MessageSource messageSource;

    @GetMapping("/patients")
    public String listPatients(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(required = false) String search,
                               Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fullName").ascending());
        Page<Patient> patientsPage;

        if (search != null && !search.trim().isEmpty()) {
            patientsPage = patientService.searchPatients(search, pageable);
            model.addAttribute("search", search);
        } else {
            patientsPage = patientService.getAllPatientsPaginated(pageable);
        }

        model.addAttribute("patients", patientsPage.getContent());
        model.addAttribute("patientsPage", patientsPage);
        return "doctor/patients-list";
    }

    @GetMapping("/patients/new")
    public String showCreatePatientForm(Model model) {
        model.addAttribute("patientDto", new PatientDto());
        model.addAttribute("genders", Patient.Gender.values());
        return "doctor/patient-form";
    }

    @PostMapping("/patients/new")
    public String createPatient(@Valid @ModelAttribute PatientDto patientDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("genders", Patient.Gender.values());
            return "doctor/patient-form";
        }

        try {
            patientService.createPatient(patientDto);
            String message = messageSource.getMessage("success.patient.created", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/doctor/medical-history/patients";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("genders", Patient.Gender.values());
            return "doctor/patient-form";
        }
    }

    @GetMapping("/patients/{id}/records")
    public String viewPatientRecords(@PathVariable Long id, Model model) {
        Patient patient = patientService.findById(id);
        List<DiseaseRecord> records = diseaseRecordService.getRecordsByPatientId(id);
        model.addAttribute("patient", patient);
        model.addAttribute("records", records);
        return "doctor/patient-records";
    }

    @GetMapping("/patients/{patientId}/records/new")
    public String showCreateRecordForm(@PathVariable Long patientId, Model model) {
        Patient patient = patientService.findById(patientId);
        DiseaseRecordDto recordDto = new DiseaseRecordDto();
        recordDto.setPatientId(patientId);
        model.addAttribute("patient", patient);
        model.addAttribute("diseaseRecordDto", recordDto);
        return "doctor/record-form";
    }

    @PostMapping("/patients/{patientId}/records/new")
    public String createRecord(@PathVariable Long patientId,
                               @Valid @ModelAttribute DiseaseRecordDto diseaseRecordDto,
                               BindingResult bindingResult,
                               Authentication authentication,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            Patient patient = patientService.findById(patientId);
            model.addAttribute("patient", patient);
            return "doctor/record-form";
        }

        try {
            diseaseRecordService.createRecord(diseaseRecordDto, authentication.getName());
            String message = messageSource.getMessage("success.record.created", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/doctor/patients/" + patientId + "/records";
        } catch (Exception e) {
            Patient patient = patientService.findById(patientId);
            model.addAttribute("patient", patient);
            model.addAttribute("errorMessage", e.getMessage());
            return "doctor/record-form";
        }
    }

    @GetMapping("/records/{id}/edit")
    public String showEditRecordForm(@PathVariable Long id, Model model) {
        DiseaseRecord record = diseaseRecordService.findById(id);
        model.addAttribute("patient", record.getPatient());
        model.addAttribute("diseaseRecordDto", diseaseRecordService.convertToDto(record));
        model.addAttribute("isEdit", true);
        return "doctor/record-form";
    }

    @PostMapping("/records/{id}/edit")
    public String updateRecord(@PathVariable Long id,
                               @Valid @ModelAttribute DiseaseRecordDto diseaseRecordDto,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        DiseaseRecord record = diseaseRecordService.findById(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("patient", record.getPatient());
            model.addAttribute("isEdit", true);
            return "doctor/record-form";
        }

        try {
            diseaseRecordService.updateRecord(id, diseaseRecordDto);
            String message = messageSource.getMessage("success.record.updated", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/doctor/patients/" + record.getPatient().getId() + "/records";
        } catch (Exception e) {
            model.addAttribute("patient", record.getPatient());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("isEdit", true);
            return "doctor/record-form";
        }
    }
}
