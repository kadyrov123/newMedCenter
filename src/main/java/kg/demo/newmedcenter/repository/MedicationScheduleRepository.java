package kg.demo.newmedcenter.repository;

import kg.demo.newmedcenter.entity.MedicationSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MedicationScheduleRepository extends JpaRepository<MedicationSchedule, Long> {

    List<MedicationSchedule> findByMedicalHistoryMedicationId(Long medicalHistoryMedicationId);

    void deleteByMedicalHistoryMedicationIdAndScheduleDateNotIn(Long medicalHistoryMedicationId, List<LocalDate> scheduleDates);
}
