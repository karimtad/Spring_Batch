package Sp_Batch_Can_2025.demo.Service;

import Sp_Batch_Can_2025.demo.Entities.Entry;
import Sp_Batch_Can_2025.demo.Entities.Spectator;
import Sp_Batch_Can_2025.demo.Entities.Statistic;
import Sp_Batch_Can_2025.demo.Repository.EntryRepository;
import Sp_Batch_Can_2025.demo.Repository.SpectatorRepository;
import Sp_Batch_Can_2025.demo.Repository.StatisticRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StatisticsService {

    private final SpectatorRepository spectatorRepository;
    private final EntryRepository entryRepository;
    private final StatisticRepository statisticRepository;

    /* ==============================
       1) TOTAL MATCHES + CATEGORY
       ============================== */
    public void computeTotalsAndCategory() {
        List<Spectator> spectators = spectatorRepository.findAll();

        for (Spectator spectator : spectators) {
            long totalMatches = entryRepository.countBySpectator(spectator);
            spectator.setTotalMatches((int) totalMatches);
            spectator.setCategory(classifySpectator(totalMatches));
        }

        spectatorRepository.saveAll(spectators);
    }

    private String classifySpectator(long totalMatches) {
        if (totalMatches == 1) return "Première visite";
        if (totalMatches >= 2 && totalMatches <= 3) return "Spectateur occasionnel";
        if (totalMatches >= 4 && totalMatches <= 6) return "Spectateur régulier";
        if (totalMatches > 6) return "Super fan";
        return "UNKNOWN";
    }

    /* ==============================
       2) STATISTIQUES DÉRIVÉES
       ============================== */
    public void computeStatistics() {
        statisticRepository.deleteAll();

        LocalDateTime now = LocalDateTime.now();

        List<Spectator> spectators = spectatorRepository.findAll();
        List<Entry> entries = entryRepository.findAll();

        saveNationalityDistribution(spectators, now);
        saveTicketTypeDistribution(spectators, now);

        saveGateOccupancy(entries, now);
        saveTribuneAffluence(entries, now);
        saveBlocAffluence(entries, now);
        saveRangAffluence(entries, now);

        saveMatchAttendance(entries, now);
        saveArrivalMinMaxAvg(entries, now);

        saveTop10Active(spectators, now);
        saveLoyaltyRate(spectators, now);
    }

    /* =========================
       Helpers génériques
       ========================= */

    private void saveStatistics(String type, Map<String, Long> map, LocalDateTime now) {
        List<Statistic> stats = map.entrySet().stream()
                .map(e -> Statistic.builder()
                        .statType(type)
                        .statKey(normalizeKey(e.getKey()))
                        .statValue(e.getValue() == null ? 0L : e.getValue())
                        .createdAt(now)
                        .build()
                )
                .toList();

        statisticRepository.saveAll(stats);
    }

    private void saveSingle(String type, String key, Long value, LocalDateTime now) {
        statisticRepository.save(
                Statistic.builder()
                        .statType(type)
                        .statKey(normalizeKey(key))
                        .statValue(value == null ? 0L : value)
                        .createdAt(now)
                        .build()
        );
    }

    private String normalizeKey(String key) {
        if (key == null) return "UNKNOWN";
        String t = key.trim();
        return t.isEmpty() ? "UNKNOWN" : t;
    }

    /* =========================
       KPI 1 : Nationalité
       ========================= */
    private void saveNationalityDistribution(List<Spectator> spectators, LocalDateTime now) {
        Map<String, Long> byNationality = spectators.stream()
                .collect(Collectors.groupingBy(
                        s -> normalizeKey(s.getNationality()),
                        Collectors.counting()
                ));
        saveStatistics("NATIONALITY_DISTRIBUTION", byNationality, now);
    }

    /* =========================
       KPI 2 : Ticket type
       ========================= */
    private void saveTicketTypeDistribution(List<Spectator> spectators, LocalDateTime now) {
        Map<String, Long> byTicketType = spectators.stream()
                .collect(Collectors.groupingBy(
                        s -> normalizeKey(s.getTicketType()),
                        Collectors.counting()
                ));
        saveStatistics("TICKETTYPE_DISTRIBUTION", byTicketType, now);
    }

    /* =========================
       KPI 3 : Gate occupancy
       ========================= */
    private void saveGateOccupancy(List<Entry> entries, LocalDateTime now) {
        Map<String, Long> byGate = entries.stream()
                .collect(Collectors.groupingBy(
                        e -> normalizeKey(e.getGate()),
                        Collectors.counting()
                ));
        saveStatistics("GATE_OCCUPANCY", byGate, now);
    }

    /* =========================
       KPI 4 : Tribune affluence
       ========================= */
    private void saveTribuneAffluence(List<Entry> entries, LocalDateTime now) {
        Map<String, Long> byTribune = entries.stream()
                .collect(Collectors.groupingBy(
                        e -> normalizeKey(e.getTribune()),
                        Collectors.counting()
                ));
        saveStatistics("TRIBUNE_AFFLUENCE", byTribune, now);
    }

    /* =========================
       KPI 5 : Bloc affluence
       ========================= */
    private void saveBlocAffluence(List<Entry> entries, LocalDateTime now) {
        Map<String, Long> byBloc = entries.stream()
                .collect(Collectors.groupingBy(
                        e -> normalizeKey(e.getBloc()),
                        Collectors.counting()
                ));
        saveStatistics("BLOC_AFFLUENCE", byBloc, now);
    }

    /* =========================
       KPI 6 : Rang affluence
       ========================= */
    private void saveRangAffluence(List<Entry> entries, LocalDateTime now) {
        Map<String, Long> byRang = entries.stream()
                .collect(Collectors.groupingBy(
                        e -> (e.getRang() == null ? "UNKNOWN" : String.valueOf(e.getRang())),
                        Collectors.counting()
                ));
        saveStatistics("RANG_AFFLUENCE", byRang, now);
    }

    /* =========================
       KPI 7 : Match attendance
       ========================= */
    private void saveMatchAttendance(List<Entry> entries, LocalDateTime now) {
        Map<String, Long> byMatch = entries.stream()
                .collect(Collectors.groupingBy(
                        e -> normalizeKey(e.getMatchId()),
                        Collectors.counting()
                ));
        saveStatistics("MATCH_ATTENDANCE", byMatch, now);
    }

    /* =========================
       KPI 8 : Arrival min/max/avg
       ========================= */
    private void saveArrivalMinMaxAvg(List<Entry> entries, LocalDateTime now) {
        List<LocalDateTime> times = entries.stream()
                .map(Entry::getEntryTime)
                .filter(Objects::nonNull)
                .sorted()
                .toList();

        if (times.isEmpty()) return;

        LocalDateTime min = times.get(0);
        LocalDateTime max = times.get(times.size() - 1);
        LocalDateTime avg = computeAverageDateTime(times);

        saveSingle("ARRIVAL_MIN", min.toString(), 1L, now);
        saveSingle("ARRIVAL_MAX", max.toString(), 1L, now);
        saveSingle("ARRIVAL_AVG", avg.toString(), 1L, now);
    }

    private LocalDateTime computeAverageDateTime(List<LocalDateTime> times) {
        ZoneId zone = ZoneId.systemDefault();
        long avgEpoch = Math.round(times.stream()
                .mapToLong(t -> t.atZone(zone).toEpochSecond())
                .average()
                .orElse(0));
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(avgEpoch), zone);
    }

    /* =========================
       KPI 9 : Top 10
       ========================= */
    private void saveTop10Active(List<Spectator> spectators, LocalDateTime now) {
        spectators.stream()
                .filter(s -> s.getTotalMatches() != null)
                .sorted(Comparator.comparingInt(Spectator::getTotalMatches).reversed())
                .limit(10)
                .forEach(s -> saveSingle(
                        "TOP10_ACTIVE",
                        String.valueOf(s.getSpectatorId()),
                        (long) s.getTotalMatches(),
                        now
                ));
    }

    /* =========================
       KPI 10 : Loyalty rate
       fidèle = totalMatches >= 2
       ========================= */
    private void saveLoyaltyRate(List<Spectator> spectators, LocalDateTime now) {
        long total = spectators.size();
        long loyal = spectators.stream()
                .filter(s -> s.getTotalMatches() != null && s.getTotalMatches() >= 2)
                .count();

        long rate = (total == 0) ? 0 : Math.round((loyal * 100.0) / total);

        saveSingle("LOYALTY_RATE_PERCENT",
                "total=" + total + ", loyal=" + loyal,
                rate,
                now
        );
    }
}
