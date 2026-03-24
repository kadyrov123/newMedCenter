package kg.demo.newmedcenter.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Сущность графика приема препарата.
 * Содержит информацию о дате приема препарата.
 */
@Entity
@Table(name = "medication_schedules",
    uniqueConstraints = @UniqueConstraint(columnNames = {"medical_history_medication_id", "schedule_date"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicationSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_history_medication_id", nullable = false)
    private MedicalHistoryMedication medicalHistoryMedication;

    @Column(name = "schedule_date", nullable = false)
    private LocalDate scheduleDate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
