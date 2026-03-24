package kg.demo.newmedcenter.controller;

import jakarta.validation.Valid;
import kg.demo.newmedcenter.dto.MedicalHistoryDto;
import kg.demo.newmedcenter.entity.MedicalHistory;
import kg.demo.newmedcenter.entity.Medication;
import kg.demo.newmedcenter.entity.Patient;
import kg.demo.newmedcenter.service.MedicalHistoryPdfService;
import kg.demo.newmedcenter.service.MedicalHistoryService;
import kg.demo.newmedcenter.service.MedicationService;
import kg.demo.newmedcenter.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/doctor/medical-history")
@RequiredArgsConstructor
public class MedicalHistoryController {

    private final PatientService patientService;
    private final MedicalHistoryService medicalHistoryService;
    private final MedicationService medicationService;
    private final MedicalHistoryPdfService medicalHistoryPdfService;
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
        return "doctor/medical-history-patients-list";
    }

    @GetMapping("/patients/{patientId}")
    public String viewPatientHistories(@PathVariable Long patientId, Model model) {
        Patient patient = patientService.findById(patientId);
        List<MedicalHistory> histories = medicalHistoryService.getHistoriesByPatientId(patientId);

        model.addAttribute("patient", patient);
        model.addAttribute("histories", histories);
        return "doctor/patient-medical-histories";
    }

    @GetMapping("/patients/{patientId}/new")
    public String showCreateHistoryForm(@PathVariable Long patientId, Model model) {
        Patient patient = patientService.findById(patientId);
        List<Medication> medications = medicationService.getAllMedications();

        MedicalHistoryDto historyDto = new MedicalHistoryDto();
        historyDto.setPatientId(patientId);

        model.addAttribute("patient", patient);
        model.addAttribute("medicalHistoryDto", historyDto);
        model.addAttribute("medications", medications);
        model.addAttribute("isEdit", false);
        return "doctor/medical-history-form";
    }

    @PostMapping("/patients/{patientId}/new")
    public String createHistory(@PathVariable Long patientId,
                                @Valid @ModelAttribute MedicalHistoryDto medicalHistoryDto,
                                BindingResult bindingResult,
                                Authentication authentication,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            Patient patient = patientService.findById(patientId);
            List<Medication> medications = medicationService.getAllMedications();
            model.addAttribute("patient", patient);
            model.addAttribute("medications", medications);
            model.addAttribute("isEdit", false);
            return "doctor/medical-history-form";
        }

        try {
            medicalHistoryService.createHistory(medicalHistoryDto, authentication.getName());
            String message = messageSource.getMessage("success.medicalhistory.created", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/doctor/medical-history/patients/" + patientId;
        } catch (Exception e) {
            Patient patient = patientService.findById(patientId);
            List<Medication> medications = medicationService.getAllMedications();
            model.addAttribute("patient", patient);
            model.addAttribute("medications", medications);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("isEdit", false);
            return "doctor/medical-history-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditHistoryForm(@PathVariable Long id, Model model) {
        MedicalHistory history = medicalHistoryService.findById(id);
        List<Medication> medications = medicationService.getAllMedications();

        model.addAttribute("patient", history.getPatient());
        model.addAttribute("medicalHistoryDto", medicalHistoryService.convertToDto(history));
        model.addAttribute("medications", medications);
        model.addAttribute("isEdit", true);
        return "doctor/medical-history-form";
    }

    @PostMapping("/{id}/edit")
    public String updateHistory(@PathVariable Long id,
                                @Valid @ModelAttribute MedicalHistoryDto medicalHistoryDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        MedicalHistory history = medicalHistoryService.findById(id);

        if (bindingResult.hasErrors()) {
            List<Medication> medications = medicationService.getAllMedications();
            model.addAttribute("patient", history.getPatient());
            model.addAttribute("medications", medications);
            model.addAttribute("isEdit", true);
            return "doctor/medical-history-form";
        }

        try {
            medicalHistoryService.updateHistory(id, medicalHistoryDto);
            String message = messageSource.getMessage("success.medicalhistory.updated", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/doctor/medical-history/patients/" + history.getPatient().getId();
        } catch (Exception e) {
            List<Medication> medications = medicationService.getAllMedications();
            model.addAttribute("patient", history.getPatient());
            model.addAttribute("medications", medications);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("isEdit", true);
            return "doctor/medical-history-form";
        }
    }

    @GetMapping("/{id}/pdf")
    @ResponseBody
    public ResponseEntity<byte[]> downloadHistoryPdf(@PathVariable Long id,
                                                     RedirectAttributes redirectAttributes) {
        MedicalHistory history = medicalHistoryService.findById(id);
        byte[] pdfBytes = medicalHistoryPdfService.generateHistoryPdf(history);

        String filename = "history-" + history.getPatient().getFullName().replaceAll("\\s+", "_") + "-"
                + history.getStartDate() + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping("/{id}/delete")
    public String deleteHistory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            MedicalHistory history = medicalHistoryService.findById(id);
            Long patientId = history.getPatient().getId();
            medicalHistoryService.deleteHistory(id);
            String message = messageSource.getMessage("success.medicalhistory.deleted", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/doctor/medical-history/patients/" + patientId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/doctor/medical-history/patients";
        }
    }
}
