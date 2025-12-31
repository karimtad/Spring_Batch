package Sp_Batch_Can_2025.demo.Entities;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Spectator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long spectatorId;

    private Integer age;

    @Column(length = 30)
    private String nationality;

    @Column(length = 30)
    private String ticketType;

    private Integer totalMatches;

    @Column(length = 40)
    private String category;

    @OneToMany(mappedBy = "spectator", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Entry> entries = new ArrayList<>();
}
