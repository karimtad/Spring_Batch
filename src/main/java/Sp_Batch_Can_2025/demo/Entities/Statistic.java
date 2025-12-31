package Sp_Batch_Can_2025.demo.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Statistic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String statType;   // e.g. NATIONALITY_DISTRIBUTION

    @Column(nullable = false, length = 80)
    private String statKey;    // e.g. "Maroc"

    @Column(nullable = false)
    private Long statValue;    // e.g. 123

    private LocalDateTime createdAt;
}
