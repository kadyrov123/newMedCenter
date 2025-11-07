package kg.demo.newmedcenter.repository;

import kg.demo.newmedcenter.entity.DiseaseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseRecordRepository extends JpaRepository<DiseaseRecord, Long> {

    List<DiseaseRecord> findByPatientIdOrderByVisitDateDesc(Long patientId);

    List<DiseaseRecord> findByDoctorIdOrderByVisitDateDesc(Long doctorId);
}
