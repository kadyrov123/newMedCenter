package kg.demo.newmedcenter.service;

import kg.demo.newmedcenter.dto.*;
import kg.demo.newmedcenter.entity.*;
import kg.demo.newmedcenter.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Сервис для работы с функциональностью медсестры.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NurseService {

    private final MedicalHistoryRepository medicalHistoryRepository;
    private final MedicationAdministrationRepository medicationAdministrationRepository;
    private final NurseRoundRepository nurseRoundRepository;
    private final MedicalHistoryMedicationRepository medicalHistoryMedicationRepository;

    /**
     * Получает список активных пациентов на текущую дату.
     */
    @Transactional(readOnly = true)
    public List<NursePatientDto> getActivePatientsForToday() {
        return getActivePatientsForDate(LocalDate.now());
    }

    /**
     * Получает список активных пациентов на указанную дату.
     */
    @Transactional(readOnly = true)
    public List<NursePatientDto> getActivePatientsForDate(LocalDate date) {
        List<MedicalHistory> activeHistories = medicalHistoryRepository.findActiveMedicalHistoriesOnDate(date);
        List<NursePatientDto> patients = new ArrayList<>();

        for (MedicalHistory history : activeHistories) {
            NursePatientDto dto = new NursePatientDto();
            dto.setPatientId(history.getPatient().getId());
            dto.setPatientFullName(history.getPatient().getFullName());
            dto.setMedicalHistoryId(history.getId());
            dto.setDiagnosis(history.getDiagnosis());
            dto.setTreatmentStartDate(history.getStartDate());
            dto.setTreatmentEndDate(history.getEndDate());
            patients.add(dto);
        }

        return patients;
    }

    /**
     * Получает список пациентов с их препаратами для обхода на текущую дату.
     */
    @Transactional(readOnly = true)
    public List<NursePatientDto> getPatientsWithMedicationsForToday(User nurse) {
        return getPatientsWithMedicationsForDate(LocalDate.now(), nurse);
    }

    /**
     * Получает список пациентов с их препаратами для обхода на указанную дату.
     */
    @Transactional(readOnly = true)
    public List<NursePatientDto> getPatientsWithMedicationsForDate(LocalDate date, User nurse) {
        List<MedicalHistory> activeHistories = medicalHistoryRepository.findActiveMedicalHistoriesOnDate(date);
        List<NursePatientDto> patients = new ArrayList<>();

        for (MedicalHistory history : activeHistories) {
            // Проверяем, есть ли у пациента препараты, запланированные на эту дату
            if (history.getMedications() == null || history.getMedications().isEmpty()) {
                continue;
            }

            NursePatientDto dto = new NursePatientDto();
            dto.setPatientId(history.getPatient().getId());
            dto.setPatientFullName(history.getPatient().getFullName());
            dto.setMedicalHistoryId(history.getId());
            dto.setDiagnosis(history.getDiagnosis());
            dto.setTreatmentStartDate(history.getStartDate());
            dto.setTreatmentEndDate(history.getEndDate());

            List<PatientMedicationDto> medicationDtos = new ArrayList<>();
            for (MedicalHistoryMedication medication : history.getMedications()) {
                // Проверяем, запланирован ли препарат на эту дату
                boolean scheduledForDate = medication.getSchedules().stream()
                        .anyMatch(schedule -> schedule.getScheduleDate().equals(date));

                if (!scheduledForDate) {
                    continue;
                }

                PatientMedicationDto medDto = new PatientMedicationDto();
                medDto.setMedicalHistoryMedicationId(medication.getId());
                medDto.setMedicationName(medication.getMedication().getName());
                medDto.setFrequency(medication.getFrequency());
                medDto.setDescription(medication.getDescription());

                // Извлекаем количество раз из строки частоты
                Integer frequencyCount = extractFrequencyCount(medication.getFrequency());
                medDto.setFrequencyCount(frequencyCount);

                // Формируем список чекбоксов для каждого введения
                List<AdministrationCheckDto> checks = new ArrayList<>();
                for (int i = 1; i <= frequencyCount; i++) {
                    AdministrationCheckDto check = new AdministrationCheckDto();
                    check.setAdministrationNumber(i);

                    // Проверяем, было ли уже введение
                    Optional<MedicationAdministration> admin = medicationAdministrationRepository
                            .findByMedicalHistoryMedicationAndAdministrationDateAndAdministrationNumber(
                                    medication, date, i);

                    if (admin.isPresent()) {
                        check.setAdministered(true);
                        check.setAdministrationTime(admin.get().getAdministrationTime());
                    } else {
                        check.setAdministered(false);
                    }

                    checks.add(check);
                }

                medDto.setAdministrations(checks);
                medicationDtos.add(medDto);
            }

            if (!medicationDtos.isEmpty()) {
                dto.setMedications(medicationDtos);
                patients.add(dto);
            }
        }

        return patients;
    }

    /**
     * Извлекает количество раз из строки частоты (например, "2 раза в день" -> 2).
     */
    private Integer extractFrequencyCount(String frequency) {
        if (frequency == null || frequency.isEmpty()) {
            return 1;
        }

        // Ищем число в начале строки
        Pattern pattern = Pattern.compile("^(\\d+)");
        Matcher matcher = pattern.matcher(frequency.trim());

        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                log.warn("Failed to parse frequency count from: {}", frequency);
                return 1;
            }
        }

        return 1;
    }

    /**
     * Отмечает введение препарата пациенту.
     */
    @Transactional
    public void markMedicationAdministered(Long medicalHistoryMedicationId, Integer administrationNumber,
                                          Boolean administered, User nurse) {
        markMedicationAdministeredForDate(medicalHistoryMedicationId, administrationNumber,
                administered, LocalDate.now(), nurse);
    }

    /**
     * Отмечает введение препарата пациенту на указанную дату.
     */
    @Transactional
    public void markMedicationAdministeredForDate(Long medicalHistoryMedicationId, Integer administrationNumber,
                                                  Boolean administered, LocalDate date, User nurse) {
        // Проверяем, что обход еще не завершен
        Optional<NurseRound> roundOpt = nurseRoundRepository.findByNurseAndRoundDate(nurse, date);
        if (roundOpt.isPresent() && roundOpt.get().getCompleted()) {
            throw new IllegalStateException("nurse.round.already.completed");
        }

        MedicalHistoryMedication medication = medicalHistoryMedicationRepository
                .findById(medicalHistoryMedicationId)
                .orElseThrow(() -> new IllegalArgumentException("nurse.medication.not.found"));

        // Получаем или создаем обход
        NurseRound round = roundOpt.orElseGet(() -> createNurseRound(nurse, date));

        if (administered) {
            // Проверяем, не был ли уже отмечен
            Optional<MedicationAdministration> existingAdmin = medicationAdministrationRepository
                    .findByMedicalHistoryMedicationAndAdministrationDateAndAdministrationNumber(
                            medication, date, administrationNumber);

            if (existingAdmin.isEmpty()) {
                MedicationAdministration admin = new MedicationAdministration();
                admin.setMedicalHistoryMedication(medication);
                admin.setNurse(nurse);
                admin.setNurseRound(round);
                admin.setAdministrationDate(date);
                admin.setAdministrationNumber(administrationNumber);
                admin.setAdministrationTime(LocalDateTime.now());

                medicationAdministrationRepository.save(admin);
                log.info("Medication {} administered to patient {} at {}",
                        medication.getMedication().getName(),
                        medication.getMedicalHistory().getPatient().getFullName(),
                        admin.getAdministrationTime());
            }
        } else {
            // Снимаем отметку
            medicationAdministrationRepository
                    .findByMedicalHistoryMedicationAndAdministrationDateAndAdministrationNumber(
                            medication, date, administrationNumber)
                    .ifPresent(admin -> {
                        medicationAdministrationRepository.delete(admin);
                        log.info("Medication administration {} removed for patient {}",
                                medication.getMedication().getName(),
                                medication.getMedicalHistory().getPatient().getFullName());
                    });
        }
    }

    /**
     * Создает новый обход медсестры.
     */
    private NurseRound createNurseRound(User nurse, LocalDate date) {
        NurseRound round = new NurseRound();
        round.setNurse(nurse);
        round.setRoundDate(date);
        round.setCompleted(false);
        return nurseRoundRepository.save(round);
    }

    /**
     * Получает текущий обход медсестры.
     */
    @Transactional(readOnly = true)
    public Optional<NurseRound> getCurrentRound(User nurse) {
        return getRoundForDate(nurse, LocalDate.now());
    }

    /**
     * Получает обход медсестры за указанную дату.
     */
    @Transactional(readOnly = true)
    public Optional<NurseRound> getRoundForDate(User nurse, LocalDate date) {
        return nurseRoundRepository.findByNurseAndRoundDate(nurse, date);
    }

    /**
     * Завершает обход медсестры.
     */
    @Transactional
    public void completeRound(User nurse) {
        completeRoundForDate(nurse, LocalDate.now());
    }

    /**
     * Завершает обход медсестры за указанную дату.
     */
    @Transactional
    public void completeRoundForDate(User nurse, LocalDate date) {
        NurseRound round = nurseRoundRepository.findByNurseAndRoundDate(nurse, date)
                .orElseThrow(() -> new IllegalStateException("nurse.round.not.found"));

        if (round.getCompleted()) {
            throw new IllegalStateException("nurse.round.already.completed");
        }

        round.setCompleted(true);
        round.setCompletedAt(LocalDateTime.now());
        nurseRoundRepository.save(round);

        log.info("Nurse round completed by {} for date {}", nurse.getFullName(), date);
    }

    /**
     * Проверяет, завершен ли обход медсестры за указанную дату.
     */
    @Transactional(readOnly = true)
    public boolean isRoundCompleted(User nurse, LocalDate date) {
        return nurseRoundRepository.findByNurseAndRoundDate(nurse, date)
                .map(NurseRound::getCompleted)
                .orElse(false);
    }
}
