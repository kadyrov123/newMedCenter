package kg.demo.newmedcenter.service;

import kg.demo.newmedcenter.dto.MedicationDto;
import kg.demo.newmedcenter.entity.Medication;
import kg.demo.newmedcenter.repository.MedicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с препаратами (медикаментами).
 * Содержит бизнес-логику для CRUD операций и управления складскими запасами.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final MessageSource messageSource;

    /**
     * Получение всех препаратов с пагинацией
     * @param pageable параметры пагинации и сортировки
     * @return страница препаратов
     */
    @Transactional(readOnly = true)
    public Page<Medication> getAllMedicationsPaginated(Pageable pageable) {
        log.debug("Getting all medications with pagination: {}", pageable);
        return medicationRepository.findAll(pageable);
    }

    /**
     * Получение всех препаратов без пагинации
     * @return список всех препаратов
     */
    @Transactional(readOnly = true)
    public List<Medication> getAllMedications() {
        log.debug("Getting all medications");
        return medicationRepository.findAll();
    }

    /**
     * Поиск препаратов по названию или описанию
     * @param searchTerm поисковый запрос
     * @param pageable параметры пагинации
     * @return страница найденных препаратов
     */
    @Transactional(readOnly = true)
    public Page<Medication> searchMedications(String searchTerm, Pageable pageable) {
        log.debug("Searching medications with term: {}", searchTerm);
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllMedicationsPaginated(pageable);
        }
        return medicationRepository.searchMedications(searchTerm.trim(), pageable);
    }

    /**
     * Получение препарата по ID
     * @param id идентификатор препарата
     * @return найденный препарат
     * @throws RuntimeException если препарат не найден
     */
    @Transactional(readOnly = true)
    public Medication findById(Long id) {
        log.debug("Finding medication by id: {}", id);
        return medicationRepository.findById(id)
                .orElseThrow(() -> {
                    String message = messageSource.getMessage("error.medication.not.found.id",
                            new Object[]{id}, LocaleContextHolder.getLocale());
                    log.error("Medication not found with id: {}", id);
                    return new RuntimeException(message);
                });
    }

    /**
     * Создание нового препарата
     * @param medicationDto данные препарата
     * @return созданный препарат
     * @throws RuntimeException если препарат с таким названием уже существует
     */
    @Transactional
    public Medication createMedication(MedicationDto medicationDto) {
        log.debug("Creating new medication: {}", medicationDto.getName());

        if (medicationRepository.existsByName(medicationDto.getName())) {
            String message = messageSource.getMessage("error.medication.name.exists",
                    null, LocaleContextHolder.getLocale());
            log.error("Medication with name already exists: {}", medicationDto.getName());
            throw new RuntimeException(message);
        }

        Medication medication = new Medication();
        medication.setName(medicationDto.getName());
        medication.setQuantity(medicationDto.getQuantity());
        medication.setDescription(medicationDto.getDescription());

        Medication savedMedication = medicationRepository.save(medication);
        log.info("Medication created successfully with id: {}", savedMedication.getId());
        return savedMedication;
    }

    /**
     * Обновление существующего препарата
     * @param id идентификатор препарата
     * @param medicationDto новые данные препарата
     * @return обновленный препарат
     * @throws RuntimeException если препарат не найден или название занято
     */
    @Transactional
    public Medication updateMedication(Long id, MedicationDto medicationDto) {
        log.debug("Updating medication with id: {}", id);
        Medication medication = findById(id);

        // Проверка на уникальность названия при изменении
        if (!medication.getName().equals(medicationDto.getName()) &&
                medicationRepository.existsByName(medicationDto.getName())) {
            String message = messageSource.getMessage("error.medication.name.exists",
                    null, LocaleContextHolder.getLocale());
            log.error("Medication with name already exists: {}", medicationDto.getName());
            throw new RuntimeException(message);
        }

        medication.setName(medicationDto.getName());
        medication.setQuantity(medicationDto.getQuantity());
        medication.setDescription(medicationDto.getDescription());

        Medication updatedMedication = medicationRepository.save(medication);
        log.info("Medication updated successfully with id: {}", updatedMedication.getId());
        return updatedMedication;
    }

    /**
     * Удаление препарата
     * @param id идентификатор препарата
     * @throws RuntimeException если препарат не найден
     */
    @Transactional
    public void deleteMedication(Long id) {
        log.debug("Deleting medication with id: {}", id);
        Medication medication = findById(id);
        medicationRepository.delete(medication);
        log.info("Medication deleted successfully with id: {}", id);
    }

    /**
     * Обновление количества препарата на складе
     * @param id идентификатор препарата
     * @param quantity новое количество
     * @return обновленный препарат
     * @throws RuntimeException если количество отрицательное
     */
    @Transactional
    public Medication updateQuantity(Long id, Integer quantity) {
        log.debug("Updating quantity for medication id: {} to {}", id, quantity);

        if (quantity < 0) {
            String message = messageSource.getMessage("error.medication.quantity.negative",
                    null, LocaleContextHolder.getLocale());
            log.error("Invalid quantity: {}", quantity);
            throw new RuntimeException(message);
        }

        Medication medication = findById(id);
        medication.setQuantity(quantity);

        Medication updatedMedication = medicationRepository.save(medication);
        log.info("Medication quantity updated successfully for id: {}", id);
        return updatedMedication;
    }

    /**
     * Получение препаратов с низким количеством на складе
     * @param threshold пороговое значение
     * @param pageable параметры пагинации
     * @return страница препаратов с низким количеством
     */
    @Transactional(readOnly = true)
    public Page<Medication> getLowStockMedications(Integer threshold, Pageable pageable) {
        log.debug("Getting low stock medications with threshold: {}", threshold);
        return medicationRepository.findLowStockMedications(threshold, pageable);
    }

    /**
     * Конвертация Entity в DTO
     * @param medication сущность препарата
     * @return DTO препарата
     */
    @Transactional(readOnly = true)
    public MedicationDto convertToDto(Medication medication) {
        MedicationDto dto = new MedicationDto();
        dto.setId(medication.getId());
        dto.setName(medication.getName());
        dto.setQuantity(medication.getQuantity());
        dto.setDescription(medication.getDescription());
        return dto;
    }
}
