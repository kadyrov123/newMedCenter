package kg.demo.newmedcenter.repository;

import kg.demo.newmedcenter.entity.NurseRound;
import kg.demo.newmedcenter.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface NurseRoundRepository extends JpaRepository<NurseRound, Long> {

    /**
     * Находит обход медсестры за конкретную дату.
     */
    Optional<NurseRound> findByNurseAndRoundDate(User nurse, LocalDate roundDate);

    /**
     * Проверяет существование обхода за дату.
     */
    boolean existsByNurseAndRoundDate(User nurse, LocalDate roundDate);
}
