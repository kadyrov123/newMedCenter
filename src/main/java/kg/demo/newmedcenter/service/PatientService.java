package kg.demo.newmedcenter.service;

import kg.demo.newmedcenter.dto.PatientDto;
import kg.demo.newmedcenter.entity.Patient;
import kg.demo.newmedcenter.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Patient> getAllPatientsPaginated(Pageable pageable) {
        return patientRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Patient> searchPatients(String searchTerm, Pageable pageable) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllPatientsPaginated(pageable);
        }
        return patientRepository.searchPatients(searchTerm.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> {
                    String message = messageSource.getMessage("error.patient.not.found",
                        new Object[]{id}, LocaleContextHolder.getLocale());
                    return new RuntimeException(message);
                });
    }

    @Transactional
    public Patient createPatient(PatientDto patientDto) {
        if (patientRepository.existsByPin(patientDto.getPin())) {
            String message = messageSource.getMessage("error.patient.pin.exists", null, LocaleContextHolder.getLocale());
            throw new RuntimeException(message);
        }

        Patient patient = new Patient();
        patient.setFullName(patientDto.getFullName());
        patient.setPin(patientDto.getPin());
        patient.setDateOfBirth(patientDto.getDateOfBirth());
        patient.setGender(patientDto.getGender());
        patient.setPhoneNumber(patientDto.getPhoneNumber());
        patient.setAddress(patientDto.getAddress());

        return patientRepository.save(patient);
    }

    @Transactional
    public Patient updatePatient(Long id, PatientDto patientDto) {
        Patient patient = findById(id);

        if (!patient.getPin().equals(patientDto.getPin()) &&
                patientRepository.existsByPin(patientDto.getPin())) {
            String message = messageSource.getMessage("error.patient.pin.exists", null, LocaleContextHolder.getLocale());
            throw new RuntimeException(message);
        }

        patient.setFullName(patientDto.getFullName());
        patient.setPin(patientDto.getPin());
        patient.setDateOfBirth(patientDto.getDateOfBirth());
        patient.setGender(patientDto.getGender());
        patient.setPhoneNumber(patientDto.getPhoneNumber());
        patient.setAddress(patientDto.getAddress());

        return patientRepository.save(patient);
    }

    @Transactional(readOnly = true)
    public PatientDto convertToDto(Patient patient) {
        PatientDto dto = new PatientDto();
        dto.setId(patient.getId());
        dto.setFullName(patient.getFullName());
        dto.setPin(patient.getPin());
        dto.setDateOfBirth(patient.getDateOfBirth());
        dto.setGender(patient.getGender());
        dto.setPhoneNumber(patient.getPhoneNumber());
        dto.setAddress(patient.getAddress());
        return dto;
    }
}
