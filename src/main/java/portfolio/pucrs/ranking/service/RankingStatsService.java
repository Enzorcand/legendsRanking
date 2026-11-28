package portfolio.pucrs.ranking.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import portfolio.pucrs.match.calculator.WinRateCalculator;
import portfolio.pucrs.ranking.dto.ChampionPopularityEntry;
import portfolio.pucrs.ranking.dto.RankingStatsResponse;
import portfolio.pucrs.riot.entity.PlayerStats;
import portfolio.pucrs.riot.entity.RankedStats;
import portfolio.pucrs.riot.entity.RiotAccount;
import portfolio.pucrs.riot.entity.Tier;
import portfolio.pucrs.riot.repository.RiotAccountRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RankingStatsService {

    private static final int TOP_CHAMPIONS_LIMIT = 5;

    private final RiotAccountRepository riotAccountRepository;

    public RankingStatsService(RiotAccountRepository riotAccountRepository) {
        this.riotAccountRepository = riotAccountRepository;
    }

    public RankingStatsResponse getStats() {
        List<RiotAccount> eligible = riotAccountRepository.findRankingCandidates("%%", null, null, null, null);

        return new RankingStatsResponse(
                eligible.size(),
                averageWinRate(eligible),
                tierDistribution(eligible),
                roleDistribution(eligible),
                topChampions(eligible));
    }

    private double averageWinRate(List<RiotAccount> eligible) {
        return eligible.stream()
                .mapToDouble(this::winRate)
                .average()
                .orElse(0.0);
    }

    private double winRate(RiotAccount riotAccount) {
        RankedStats rankedStats = riotAccount.getRankedStats();
        return WinRateCalculator.calculate(rankedStats.getWins(), rankedStats.getLosses());
    }

    private Map<Tier, Long> tierDistribution(List<RiotAccount> eligible) {
        return eligible.stream()
                .collect(Collectors.groupingBy(
                        ra -> ra.getRankedStats().getTier(), Collectors.counting()));
    }

    private Map<String, Long> roleDistribution(List<RiotAccount> eligible) {
        return eligible.stream()
                .map(RiotAccount::getPlayerStats)
                .filter(playerStats -> playerStats != null && playerStats.getPrimaryRole() != null)
                .collect(Collectors.groupingBy(PlayerStats::getPrimaryRole, Collectors.counting()));
    }

    private List<ChampionPopularityEntry> topChampions(List<RiotAccount> eligible) {
        Map<Integer, Long> countsByChampion = eligible.stream()
                .map(RiotAccount::getPlayerStats)
                .filter(playerStats -> playerStats != null && playerStats.getMostPlayedChampionId() != null)
                .collect(Collectors.groupingBy(PlayerStats::getMostPlayedChampionId, Collectors.counting()));

        return countsByChampion.entrySet().stream()
                .sorted(Comparator
                        .comparing(Map.Entry<Integer, Long>::getValue).reversed()
                        .thenComparing(Map.Entry::getKey))
                .limit(TOP_CHAMPIONS_LIMIT)
                .map(entry -> new ChampionPopularityEntry(entry.getKey(), entry.getValue()))
                .toList();
    }
}
