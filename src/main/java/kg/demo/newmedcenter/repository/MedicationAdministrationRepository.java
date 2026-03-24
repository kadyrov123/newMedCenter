package kg.demo.newmedcenter.repository;

import kg.demo.newmedcenter.entity.MedicationAdministration;
import kg.demo.newmedcenter.entity.MedicalHistoryMedication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicationAdministrationRepository extends JpaRepository<MedicationAdministration, Long> {

    /**
     * Находит администрацию препарата по медикации, дате и номеру введения.
     */
    Optional<MedicationAdministration> findByMedicalHistoryMedicationAndAdministrationDateAndAdministrationNumber(
            MedicalHistoryMedication medicalHistoryMedication,
            LocalDate administrationDate,
            Integer administrationNumber
    );

    /**
     * Находит все введения препаратов для конкретной медикации за определенную дату.
     */
    List<MedicationAdministration> findByMedicalHistoryMedicationAndAdministrationDate(
            MedicalHistoryMedication medicalHistoryMedication,
            LocalDate administrationDate
    );

    /**
     * Находит все введения препаратов за определенную дату для обхода.
     */
    @Query("SELECT ma FROM MedicationAdministration ma " +
           "WHERE ma.administrationDate = :date " +
           "AND ma.nurseRound.id = :nurseRoundId")
    List<MedicationAdministration> findByAdministrationDateAndNurseRoundId(
            @Param("date") LocalDate date,
            @Param("nurseRoundId") Long nurseRoundId
    );

    /**
     * Проверяет, был ли препарат введен в конкретное время.
     */
    boolean existsByMedicalHistoryMedicationAndAdministrationDateAndAdministrationNumber(
            MedicalHistoryMedication medicalHistoryMedication,
            LocalDate administrationDate,
            Integer administrationNumber
    );
}
