package kg.demo.newmedcenter.service;

import kg.demo.newmedcenter.dto.DiseaseRecordDto;
import kg.demo.newmedcenter.entity.DiseaseRecord;
import kg.demo.newmedcenter.entity.Patient;
import kg.demo.newmedcenter.entity.User;
import kg.demo.newmedcenter.repository.DiseaseRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DiseaseRecordService {

    private final DiseaseRecordRepository diseaseRecordRepository;
    private final PatientService patientService;
    private final UserService userService;
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public List<DiseaseRecord> getRecordsByPatientId(Long patientId) {
        return diseaseRecordRepository.findByPatientIdOrderByVisitDateDesc(patientId);
    }

    @Transactional(readOnly = true)
    public DiseaseRecord findById(Long id) {
        return diseaseRecordRepository.findById(id)
                .orElseThrow(() -> {
                    String message = messageSource.getMessage("error.record.not.found",
                        new Object[]{id}, LocaleContextHolder.getLocale());
                    return new RuntimeException(message);
                });
    }

    @Transactional
    public DiseaseRecord createRecord(DiseaseRecordDto dto, String doctorUsername) {
        Patient patient = patientService.findById(dto.getPatientId());
        User doctor = userService.findByUsername(doctorUsername);

        DiseaseRecord record = new DiseaseRecord();
        record.setPatient(patient);
        record.setDoctor(doctor);
        record.setVisitDate(dto.getVisitDate());
        record.setDiagnosis(dto.getDiagnosis());
        record.setSymptoms(dto.getSymptoms());
        record.setTreatment(dto.getTreatment());
        record.setNotes(dto.getNotes());

        return diseaseRecordRepository.save(record);
    }

    @Transactional
    public DiseaseRecord updateRecord(Long id, DiseaseRecordDto dto) {
        DiseaseRecord record = findById(id);

        record.setVisitDate(dto.getVisitDate());
        record.setDiagnosis(dto.getDiagnosis());
        record.setSymptoms(dto.getSymptoms());
        record.setTreatment(dto.getTreatment());
        record.setNotes(dto.getNotes());

        return diseaseRecordRepository.save(record);
    }

    @Transactional(readOnly = true)
    public DiseaseRecordDto convertToDto(DiseaseRecord record) {
        DiseaseRecordDto dto = new DiseaseRecordDto();
        dto.setId(record.getId());
        dto.setPatientId(record.getPatient().getId());
        dto.setDoctorId(record.getDoctor().getId());
        dto.setVisitDate(record.getVisitDate());
        dto.setDiagnosis(record.getDiagnosis());
        dto.setSymptoms(record.getSymptoms());
        dto.setTreatment(record.getTreatment());
        dto.setNotes(record.getNotes());
        return dto;
    }
}
