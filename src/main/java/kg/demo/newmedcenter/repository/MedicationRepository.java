package kg.demo.newmedcenter.repository;

import kg.demo.newmedcenter.entity.Medication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository для работы с сущностью Medication.
 * Предоставляет методы для CRUD операций и поиска препаратов.
 */
@Repository
public interface MedicationRepository extends JpaRepository<Medication, Long> {

    /**
     * Проверяет существование препарата по названию
     * @param name название препарата
     * @return true если препарат с таким названием существует
     */
    boolean existsByName(String name);

    /**
     * Находит препарат по названию
     * @param name название препарата
     * @return Optional с препаратом, если найден
     */
    Optional<Medication> findByName(String name);

    /**
     * Поиск препаратов по названию или описанию с пагинацией
     * @param searchTerm поисковый запрос
     * @param pageable параметры пагинации
     * @return страница найденных препаратов
     */
    @Query("SELECT m FROM Medication m WHERE " +
           "LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(m.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Medication> searchMedications(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Находит все препараты с количеством меньше указанного
     * @param quantity минимальное количество
     * @param pageable параметры пагинации
     * @return страница препаратов с низким количеством
     */
    @Query("SELECT m FROM Medication m WHERE m.quantity < :quantity")
    Page<Medication> findLowStockMedications(@Param("quantity") Integer quantity, Pageable pageable);
}
