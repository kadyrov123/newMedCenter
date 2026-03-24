package kg.demo.newmedcenter.repository;

import kg.demo.newmedcenter.entity.MedicalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MedicalHistoryRepository extends JpaRepository<MedicalHistory, Long> {

    List<MedicalHistory> findByPatientIdOrderByStartDateDesc(Long patientId);

    List<MedicalHistory> findByDoctorIdOrderByStartDateDesc(Long doctorId);

    /**
     * Находит все активные медицинские истории на указанную дату.
     * Активная история - это та, где указанная дата находится между startDate и endDate.
     */
    @Query("SELECT DISTINCT mh FROM MedicalHistory mh " +
           "LEFT JOIN FETCH mh.patient p " +
           "LEFT JOIN FETCH mh.medications " +
           "WHERE :date BETWEEN mh.startDate AND mh.endDate " +
           "ORDER BY p.fullName")
    List<MedicalHistory> findActiveMedicalHistoriesOnDate(@Param("date") LocalDate date);
}
