package Sp_Batch_Can_2025.demo.Repository;


import Sp_Batch_Can_2025.demo.Entities.Entry;
import Sp_Batch_Can_2025.demo.Entities.Spectator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntryRepository extends JpaRepository<Entry, Long> {
    boolean existsByTicketNumber(String ticketNumber);
    long countBySpectator(Spectator spectator);

    List<Entry> findAll();
}