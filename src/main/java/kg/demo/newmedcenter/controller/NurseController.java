package kg.demo.newmedcenter.controller;

import kg.demo.newmedcenter.dto.MedicationAdministrationRequestDto;
import kg.demo.newmedcenter.dto.NursePatientDto;
import kg.demo.newmedcenter.entity.NurseRound;
import kg.demo.newmedcenter.entity.User;
import kg.demo.newmedcenter.service.NurseService;
import kg.demo.newmedcenter.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Контроллер для функциональности медсестры.
 */
@Controller
@RequestMapping("/nurse")
@RequiredArgsConstructor
@Slf4j
public class NurseController {

    private final NurseService nurseService;
    private final UserService userService;

    /**
     * Главная страница медсестры - список активных пациентов.
     */
    @GetMapping("/patients")
    public String getActivePatients(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        List<NursePatientDto> patients = nurseService.getActivePatientsForToday();
        model.addAttribute("patients", patients);
        model.addAttribute("currentDate", LocalDate.now());

        return "nurse/patients-list";
    }

    /**
     * Страница обхода - список пациентов с препаратами на сегодня.
     */
    @GetMapping("/round")
    public String getRoundPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User nurse = userService.findByUsername(userDetails.getUsername());

        List<NursePatientDto> patientsWithMedications = nurseService.getPatientsWithMedicationsForToday(nurse);
        Optional<NurseRound> currentRound = nurseService.getCurrentRound(nurse);

        model.addAttribute("patients", patientsWithMedications);
        model.addAttribute("currentDate", LocalDate.now());
        model.addAttribute("roundCompleted", currentRound.map(NurseRound::getCompleted).orElse(false));

        return "nurse/round";
    }

    /**
     * AJAX endpoint для отметки введения препарата.
     */
    @PostMapping("/api/mark-medication")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> markMedicationAdministered(
            @RequestBody MedicationAdministrationRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Map<String, Object> response = new HashMap<>();

        try {
            User nurse = userService.findByUsername(userDetails.getUsername());

            // Проверяем, не завершен ли обход
            if (nurseService.isRoundCompleted(nurse, LocalDate.now())) {
                response.put("success", false);
                response.put("message", "nurse.round.already.completed");
                return ResponseEntity.ok(response);
            }

            nurseService.markMedicationAdministered(
                    request.getMedicalHistoryMedicationId(),
                    request.getAdministrationNumber(),
                    request.getAdministered(),
                    nurse
            );

            response.put("success", true);
            response.put("message", request.getAdministered() ?
                    "nurse.medication.marked" : "nurse.medication.unmarked");

            log.info("Medication {} by nurse {} for medication ID {} administration #{}",
                    request.getAdministered() ? "marked" : "unmarked",
                    nurse.getFullName(),
                    request.getMedicalHistoryMedicationId(),
                    request.getAdministrationNumber());

        } catch (IllegalStateException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            log.warn("Failed to mark medication: {}", e.getMessage());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "nurse.error.occurred");
            log.error("Error marking medication", e);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * AJAX endpoint для завершения обхода.
     */
    @PostMapping("/api/complete-round")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> completeRound(
            @AuthenticationPrincipal UserDetails userDetails) {

        Map<String, Object> response = new HashMap<>();

        try {
            User nurse = userService.findByUsername(userDetails.getUsername());

            nurseService.completeRound(nurse);

            response.put("success", true);
            response.put("message", "nurse.round.completed.success");

            log.info("Round completed by nurse {}", nurse.getFullName());

        } catch (IllegalStateException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            log.warn("Failed to complete round: {}", e.getMessage());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "nurse.error.occurred");
            log.error("Error completing round", e);
        }

        return ResponseEntity.ok(response);
    }
}
