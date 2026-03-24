package kg.demo.newmedcenter.service;

import kg.demo.newmedcenter.dto.MedicalHistoryDto;
import kg.demo.newmedcenter.dto.MedicalHistoryMedicationDto;
import kg.demo.newmedcenter.entity.*;
import kg.demo.newmedcenter.repository.MedicalHistoryRepository;
import kg.demo.newmedcenter.repository.MedicalHistoryMedicationRepository;
import kg.demo.newmedcenter.repository.MedicationScheduleRepository;
import kg.demo.newmedcenter.repository.MedicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalHistoryService {

    private final MedicalHistoryRepository medicalHistoryRepository;
    private final MedicalHistoryMedicationRepository medicalHistoryMedicationRepository;
    private final MedicationScheduleRepository medicationScheduleRepository;
    private final MedicationRepository medicationRepository;
    private final PatientService patientService;
    private final UserService userService;
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public List<MedicalHistory> getHistoriesByPatientId(Long patientId) {
        return medicalHistoryRepository.findByPatientIdOrderByStartDateDesc(patientId);
    }

    @Transactional(readOnly = true)
    public MedicalHistory findById(Long id) {
        return medicalHistoryRepository.findById(id)
                .orElseThrow(() -> {
                    String message = messageSource.getMessage("error.medicalhistory.not.found",
                        new Object[]{id}, LocaleContextHolder.getLocale());
                    return new RuntimeException(message);
                });
    }

    @Transactional
    public MedicalHistory createHistory(MedicalHistoryDto dto, String doctorUsername) {
        Patient patient = patientService.findById(dto.getPatientId());
        User doctor = userService.findByUsername(doctorUsername);

        MedicalHistory history = new MedicalHistory();
        history.setPatient(patient);
        history.setDoctor(doctor);
        history.setStartDate(dto.getStartDate());
        history.setEndDate(dto.getEndDate());
        history.setDiagnosis(dto.getDiagnosis());
        history.setNotes(dto.getNotes());

        MedicalHistory savedHistory = medicalHistoryRepository.save(history);

        // Добавляем препараты и график
        if (dto.getMedications() != null && !dto.getMedications().isEmpty()) {
            for (MedicalHistoryMedicationDto medDto : dto.getMedications()) {
                addMedicationToHistory(savedHistory, medDto);
            }
        }

        return savedHistory;
    }

    @Transactional
    public MedicalHistory updateHistory(Long id, MedicalHistoryDto dto) {
        MedicalHistory history = findById(id);

        history.setStartDate(dto.getStartDate());
        history.setEndDate(dto.getEndDate());
        history.setDiagnosis(dto.getDiagnosis());
        history.setNotes(dto.getNotes());

        // Удаляем старые препараты
        history.getMedications().clear();
        medicalHistoryRepository.flush();

        // Добавляем новые препараты и график
        if (dto.getMedications() != null && !dto.getMedications().isEmpty()) {
            for (MedicalHistoryMedicationDto medDto : dto.getMedications()) {
                addMedicationToHistory(history, medDto);
            }
        }

        return medicalHistoryRepository.save(history);
    }

    private void addMedicationToHistory(MedicalHistory history, MedicalHistoryMedicationDto medDto) {
        Medication medication = medicationRepository.findById(medDto.getMedicationId())
                .orElseThrow(() -> {
                    String message = messageSource.getMessage("error.medication.not.found",
                        new Object[]{medDto.getMedicationId()}, LocaleContextHolder.getLocale());
                    return new RuntimeException(message);
                });

        MedicalHistoryMedication historyMedication = new MedicalHistoryMedication();
        historyMedication.setMedicalHistory(history);
        historyMedication.setMedication(medication);
        historyMedication.setFrequency(medDto.getFrequency());
        historyMedication.setDescription(medDto.getDescription());

        MedicalHistoryMedication savedMedication = medicalHistoryMedicationRepository.save(historyMedication);

        // Добавляем график приема
        if (medDto.getScheduleDates() != null && !medDto.getScheduleDates().isEmpty()) {
            for (LocalDate date : medDto.getScheduleDates()) {
                MedicationSchedule schedule = new MedicationSchedule();
                schedule.setMedicalHistoryMedication(savedMedication);
                schedule.setScheduleDate(date);
                medicationScheduleRepository.save(schedule);
            }
        }

        history.getMedications().add(savedMedication);
    }

    @Transactional(readOnly = true)
    public MedicalHistoryDto convertToDto(MedicalHistory history) {
        MedicalHistoryDto dto = new MedicalHistoryDto();
        dto.setId(history.getId());
        dto.setPatientId(history.getPatient().getId());
        dto.setDoctorId(history.getDoctor().getId());
        dto.setStartDate(history.getStartDate());
        dto.setEndDate(history.getEndDate());
        dto.setDiagnosis(history.getDiagnosis());
        dto.setNotes(history.getNotes());

        // Конвертируем препараты
        List<MedicalHistoryMedicationDto> medicationDtos = history.getMedications().stream()
                .map(this::convertMedicationToDto)
                .collect(Collectors.toList());
        dto.setMedications(medicationDtos);

        return dto;
    }

    private MedicalHistoryMedicationDto convertMedicationToDto(MedicalHistoryMedication medication) {
        MedicalHistoryMedicationDto dto = new MedicalHistoryMedicationDto();
        dto.setId(medication.getId());
        dto.setMedicationId(medication.getMedication().getId());
        dto.setMedicationName(medication.getMedication().getName());
        dto.setFrequency(medication.getFrequency());
        dto.setDescription(medication.getDescription());

        // Получаем даты приема
        List<LocalDate> scheduleDates = medication.getSchedules().stream()
                .map(MedicationSchedule::getScheduleDate)
                .sorted()
                .collect(Collectors.toList());
        dto.setScheduleDates(scheduleDates);

        return dto;
    }

    @Transactional
    public void deleteHistory(Long id) {
        MedicalHistory history = findById(id);
        medicalHistoryRepository.delete(history);
    }
}
