package Sp_Batch_Can_2025.demo.Service;

import Sp_Batch_Can_2025.demo.Entities.Spectator;
import Sp_Batch_Can_2025.demo.Repository.SpectatorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SpectatorService {

    private final SpectatorRepository spectatorRepository;

    public Map<Long, Spectator> loadExistingByIds(List<Long> spectatorIds) {
        if (spectatorIds == null || spectatorIds.isEmpty()) return Collections.emptyMap();

        return spectatorRepository.findBySpectatorIdIn(spectatorIds).stream()
                .collect(Collectors.toMap(Spectator::getSpectatorId, Function.identity()));
    }

    public Spectator merge(Spectator existing, Spectator incoming) {
        existing.setAge(incoming.getAge());
        existing.setNationality(incoming.getNationality());
        existing.setTicketType(incoming.getTicketType());
        return existing;
    }

    public List<Spectator> saveAll(Collection<Spectator> spectators) {
        return spectatorRepository.saveAll(spectators);
    }
}
