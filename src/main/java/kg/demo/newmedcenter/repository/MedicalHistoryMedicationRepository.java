package kg.demo.newmedcenter.repository;

import kg.demo.newmedcenter.entity.MedicalHistoryMedication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalHistoryMedicationRepository extends JpaRepository<MedicalHistoryMedication, Long> {

    List<MedicalHistoryMedication> findByMedicalHistoryId(Long medicalHistoryId);
}
