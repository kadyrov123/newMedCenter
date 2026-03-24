package kg.demo.newmedcenter.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Сущность для отслеживания введения препарата пациенту.
 * Фиксирует факт и время введения препарата медсестрой.
 */
@Entity
@Table(name = "medication_administrations",
    uniqueConstraints = @UniqueConstraint(columnNames = {
        "medical_history_medication_id",
        "administration_date",
        "administration_number"
    }))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicationAdministration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_history_medication_id", nullable = false)
    private MedicalHistoryMedication medicalHistoryMedication;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nurse_id", nullable = false)
    private User nurse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nurse_round_id")
    private NurseRound nurseRound;

    @Column(name = "administration_date", nullable = false)
    private LocalDate administrationDate;

    @Column(name = "administration_number", nullable = false)
    private Integer administrationNumber; // Номер введения в течение дня (1, 2, 3 и т.д.)

    @Column(nullable = false)
    private LocalDateTime administrationTime;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (administrationTime == null) {
            administrationTime = LocalDateTime.now();
        }
    }
}
