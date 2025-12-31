package Sp_Batch_Can_2025.demo.Repository;

import Sp_Batch_Can_2025.demo.Entities.Spectator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpectatorRepository extends JpaRepository<Spectator, Long> {
    Optional<Spectator> findBySpectatorId(Long spectatorId);
    List<Spectator> findBySpectatorIdIn(List<Long> spectatorIds);
}
