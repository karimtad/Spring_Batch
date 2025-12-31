package Sp_Batch_Can_2025.demo.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
@Entity

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String matchId;

    @Column(nullable = false)
    private LocalDateTime entryTime;

    @Column(length = 30)
    private String gate;

    @Column(length = 60)
    private String ticketNumber;

    @Column(length = 30)
    private String ticketType;

    @Column(length = 30)
    private String tribune;

    @Column(length = 10)
    private String bloc;

    private Integer rang;

    private Integer siege;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spectator_fk", nullable = false)
    private Spectator spectator;
}
