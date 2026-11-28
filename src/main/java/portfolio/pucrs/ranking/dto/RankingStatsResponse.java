package portfolio.pucrs.ranking.dto;

import portfolio.pucrs.riot.entity.Tier;

import java.util.List;
import java.util.Map;

public record RankingStatsResponse(
        long totalRankedPlayers,
        double averageWinRate,
        Map<Tier, Long> tierDistribution,
        Map<String, Long> roleDistribution,
        List<ChampionPopularityEntry> topChampions) {
}
