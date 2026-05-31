package trinity.oppe_be.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import trinity.oppe_be.domain.enums.PromotionType;

import java.time.LocalDateTime;

@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private PromotionType type;

    @Column(nullable = false, length = 255)
    private String description;

    /**
     * JSONB column storing type-specific config, e.g.:
     *   PERCENTAGE_DISCOUNT: {"discountPercent": 10}
     *   BUY_X_GET_Y:         {"buyX": 2, "freeY": 1}
     *   VIP_DISCOUNT:        {"discountPercent": 5}
     */
    @Column(nullable = false, columnDefinition = "jsonb")
    private String config;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
