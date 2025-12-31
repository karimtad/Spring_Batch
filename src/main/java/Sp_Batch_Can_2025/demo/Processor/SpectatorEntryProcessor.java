package Sp_Batch_Can_2025.demo.Processor;

import Sp_Batch_Can_2025.demo.Dto.SpectatorEntryRaw;
import Sp_Batch_Can_2025.demo.Entities.Entry;
import Sp_Batch_Can_2025.demo.Entities.ProcessedRecord;
import Sp_Batch_Can_2025.demo.Entities.Spectator;
import Sp_Batch_Can_2025.demo.Exception.ValidationException;
import Sp_Batch_Can_2025.demo.Util.DateParser;
import Sp_Batch_Can_2025.demo.Util.Normalizer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.batch.item.ItemProcessor;

import java.util.Set;

public class SpectatorEntryProcessor implements ItemProcessor<SpectatorEntryRaw, ProcessedRecord> {

    private static final Set<String> ALLOWED_TICKETS = Set.of("VIP", "Standard");

    private final String source;
    private final ObjectMapper mapper = new ObjectMapper();

    public SpectatorEntryProcessor(String source) {
        this.source = source;
    }

    @Override
    public ProcessedRecord process(SpectatorEntryRaw item) throws Exception {
        validate(item);

        Spectator spectator = Spectator.builder()
                .spectatorId(Long.valueOf(item.getSpectatorId().trim()))
                .age(item.getAge())
                .nationality(Normalizer.trimToNull(item.getNationality()))
                .ticketType(Normalizer.trimToNull(item.getTicketType()))
                .build();

        Entry entry = Entry.builder()
                .matchId(item.getMatchId().trim())
                .entryTime(DateParser.parseIso(item.getEntryTime()))
                .gate(Normalizer.trimToNull(item.getGate()))
                .ticketNumber(Normalizer.trimToNull(item.getTicketNumber()))
                .ticketType(Normalizer.trimToNull(item.getTicketType()))
                .tribune(item.getSeatLocation() != null ? Normalizer.trimToNull(item.getSeatLocation().getTribune()) : null)
                .bloc(item.getSeatLocation() != null ? Normalizer.trimToNull(item.getSeatLocation().getBloc()) : null)
                .rang(item.getSeatLocation() != null ? item.getSeatLocation().getRang() : null)
                .siege(item.getSeatLocation() != null ? item.getSeatLocation().getSiege() : null)
                .build();

        String payload = mapper.writeValueAsString(item);
        return new ProcessedRecord(spectator, entry, source, payload);
    }

    private void validate(SpectatorEntryRaw item) {
        if (item == null) throw new ValidationException("Item null");
        if (isBlank(item.getSpectatorId())) throw new ValidationException("spectatorId missing");
        if (isBlank(item.getMatchId())) throw new ValidationException("matchId missing");
        if (isBlank(item.getEntryTime())) throw new ValidationException("entryTime missing");
        if (item.getAge() == null || item.getAge() <= 0) throw new ValidationException("Invalid age: " + item.getAge());
        if (isBlank(item.getTicketType())) throw new ValidationException("ticketType missing");
        if (!ALLOWED_TICKETS.contains(item.getTicketType().trim())) {
            throw new ValidationException("Unknown ticketType: " + item.getTicketType());
        }
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
