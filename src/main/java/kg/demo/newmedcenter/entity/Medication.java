package kg.demo.newmedcenter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Сущность препарата (медикамента) для системы медицинского центра.
 * Содержит информацию о названии препарата и его количестве на складе.
 */
@Entity
@Table(name = "medications", indexes = {
    @Index(name = "idx_medication_name", columnList = "name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Medication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{medication.name.required}")
    @Size(min = 2, max = 200, message = "{medication.name.size}")
    @Column(nullable = false, unique = true, length = 200)
    private String name;

    @NotNull(message = "{medication.quantity.required}")
    @Min(value = 0, message = "{medication.quantity.min}")
    @Column(nullable = false)
    private Integer quantity;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
