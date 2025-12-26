package kg.demo.newmedcenter.controller;

import jakarta.validation.Valid;
import kg.demo.newmedcenter.dto.MedicationDto;
import kg.demo.newmedcenter.dto.PasswordChangeDto;
import kg.demo.newmedcenter.dto.UserDto;
import kg.demo.newmedcenter.entity.DiseaseRecord;
import kg.demo.newmedcenter.entity.Medication;
import kg.demo.newmedcenter.entity.Patient;
import kg.demo.newmedcenter.entity.User;
import kg.demo.newmedcenter.service.DiseaseRecordService;
import kg.demo.newmedcenter.service.MedicationService;
import kg.demo.newmedcenter.service.PatientService;
import kg.demo.newmedcenter.service.UserService;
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
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final PatientService patientService;
    private final DiseaseRecordService diseaseRecordService;
    private final MedicationService medicationService;
    private final MessageSource messageSource;

    @GetMapping("/doctors")
    public String listDoctors(Model model) {
        List<User> doctors = userService.getAllDoctors();
        model.addAttribute("doctors", doctors);
        return "admin/doctors-list";
    }

    @GetMapping("/doctors/new")
    public String showCreateDoctorForm(Model model) {
        model.addAttribute("userDto", new UserDto());
        model.addAttribute("roles", User.Role.values());
        model.addAttribute("isEdit", false);
        return "admin/doctor-form";
    }

    @PostMapping("/doctors/new")
    public String createDoctor(@Valid @ModelAttribute UserDto userDto,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", User.Role.values());
            model.addAttribute("isEdit", false);
            return "admin/doctor-form";
        }

        try {
            userService.createUser(userDto);
            String message = messageSource.getMessage("success.doctor.created", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/admin/doctors";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", User.Role.values());
            model.addAttribute("isEdit", false);
            return "admin/doctor-form";
        }
    }

    @GetMapping("/doctors/edit/{id}")
    public String showEditDoctorForm(@PathVariable Long id, Model model) {
        User doctor = userService.findById(id);
        model.addAttribute("userDto", userService.convertToDto(doctor));
        model.addAttribute("roles", User.Role.values());
        model.addAttribute("isEdit", true);
        return "admin/doctor-form";
    }

    @PostMapping("/doctors/edit/{id}")
    public String updateDoctor(@PathVariable Long id,
                               @Valid @ModelAttribute UserDto userDto,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", User.Role.values());
            model.addAttribute("isEdit", true);
            return "admin/doctor-form";
        }

        try {
            userService.updateUser(id, userDto);
            String message = messageSource.getMessage("success.doctor.updated", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/admin/doctors";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", User.Role.values());
            model.addAttribute("isEdit", true);
            return "admin/doctor-form";
        }
    }

    @PostMapping("/doctors/toggle/{id}")
    public String toggleDoctorStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            String message = messageSource.getMessage("success.doctor.status.updated", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/doctors";
    }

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

        model.addAttribute("patientsPage", patientsPage);
        return "admin/patients-list";
    }

    @GetMapping("/patients/{id}/records")
    public String viewPatientRecords(@PathVariable Long id, Model model) {
        Patient patient = patientService.findById(id);
        List<DiseaseRecord> records = diseaseRecordService.getRecordsByPatientId(id);
        model.addAttribute("patient", patient);
        model.addAttribute("records", records);
        return "admin/patient-records";
    }

    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model) {
        model.addAttribute("passwordChangeDto", new PasswordChangeDto());
        return "admin/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute PasswordChangeDto passwordChangeDto,
                                 BindingResult bindingResult,
                                 Authentication authentication,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/change-password";
        }

        try {
            userService.changePassword(authentication.getName(), passwordChangeDto);
            String message = messageSource.getMessage("success.password.changed", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/admin/doctors";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/change-password";
        }
    }

    // ========== MEDICATION MANAGEMENT ==========

    @GetMapping("/medications")
    public String listMedications(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String search,
                                   Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Medication> medicationsPage;

        if (search != null && !search.trim().isEmpty()) {
            medicationsPage = medicationService.searchMedications(search, pageable);
            model.addAttribute("search", search);
        } else {
            medicationsPage = medicationService.getAllMedicationsPaginated(pageable);
        }

        model.addAttribute("medicationsPage", medicationsPage);
        return "admin/medications-list";
    }

    @GetMapping("/medications/new")
    public String showCreateMedicationForm(Model model) {
        model.addAttribute("medicationDto", new MedicationDto());
        model.addAttribute("isEdit", false);
        return "admin/medication-form";
    }

    @PostMapping("/medications/new")
    public String createMedication(@Valid @ModelAttribute MedicationDto medicationDto,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "admin/medication-form";
        }

        try {
            medicationService.createMedication(medicationDto);
            String message = messageSource.getMessage("success.medication.created", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/admin/medications";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("isEdit", false);
            return "admin/medication-form";
        }
    }

    @GetMapping("/medications/edit/{id}")
    public String showEditMedicationForm(@PathVariable Long id, Model model) {
        Medication medication = medicationService.findById(id);
        model.addAttribute("medicationDto", medicationService.convertToDto(medication));
        model.addAttribute("isEdit", true);
        return "admin/medication-form";
    }

    @PostMapping("/medications/edit/{id}")
    public String updateMedication(@PathVariable Long id,
                                   @Valid @ModelAttribute MedicationDto medicationDto,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "admin/medication-form";
        }

        try {
            medicationService.updateMedication(id, medicationDto);
            String message = messageSource.getMessage("success.medication.updated", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/admin/medications";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("isEdit", true);
            return "admin/medication-form";
        }
    }

    @PostMapping("/medications/delete/{id}")
    public String deleteMedication(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            medicationService.deleteMedication(id);
            String message = messageSource.getMessage("success.medication.deleted", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/medications";
    }
}
