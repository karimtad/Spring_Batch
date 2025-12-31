package Sp_Batch_Can_2025.demo.Writer;

import Sp_Batch_Can_2025.demo.Entities.Entry;
import Sp_Batch_Can_2025.demo.Entities.ProcessedRecord;
import Sp_Batch_Can_2025.demo.Entities.Spectator;
import Sp_Batch_Can_2025.demo.Repository.EntryRepository;
import Sp_Batch_Can_2025.demo.Service.SpectatorService;
import lombok.RequiredArgsConstructor;

import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SpectatorEntryWriter implements ItemWriter<ProcessedRecord> {

    private final SpectatorService spectatorService;
    private final EntryRepository entryRepository;

    @Override
    @Transactional
    public void write(Chunk<? extends ProcessedRecord> chunk) {

        List<? extends ProcessedRecord> items = chunk.getItems();
        if (items == null || items.isEmpty()) return;

        // 1) Collect spectator IDs (Long)
        List<Long> ids = items.stream()
                .map(pr -> pr.getSpectator().getSpectatorId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // 2) Load existing spectators in bulk
        Map<Long, Spectator> existing = spectatorService.loadExistingByIds(ids);

        // 3) Merge spectators (upsert)
        Map<Long, Spectator> merged = new HashMap<>();
        for (ProcessedRecord pr : items) {
            Spectator incoming = pr.getSpectator();
            Spectator base = existing.get(incoming.getSpectatorId());
            Spectator out = (base != null) ? spectatorService.merge(base, incoming) : incoming;
            merged.put(out.getSpectatorId(), out);
        }

        // 4) Save spectators
        List<Spectator> saved = spectatorService.saveAll(merged.values());
        Map<Long, Spectator> savedMap = saved.stream()
                .collect(Collectors.toMap(Spectator::getSpectatorId, s -> s));

        // 5) Prepare entries
        List<Entry> entries = new ArrayList<>(items.size());
        for (ProcessedRecord pr : items) {
            Entry e = pr.getEntry();
            Long sid = pr.getSpectator().getSpectatorId();
            e.setSpectator(savedMap.get(sid));

            // Idempotence (optional)
            if (e.getTicketNumber() != null && entryRepository.existsByTicketNumber(e.getTicketNumber())) {
                continue;
            }
            entries.add(e);
        }

        entryRepository.saveAll(entries);
    }
}
