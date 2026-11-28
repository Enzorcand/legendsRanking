package portfolio.pucrs.ranking.service;

import org.junit.jupiter.api.Test;
import portfolio.pucrs.ranking.dto.ChampionPopularityEntry;
import portfolio.pucrs.ranking.dto.RankingStatsResponse;
import portfolio.pucrs.riot.entity.PlayerStats;
import portfolio.pucrs.riot.entity.RankedStats;
import portfolio.pucrs.riot.entity.RiotAccount;
import portfolio.pucrs.riot.entity.Tier;
import portfolio.pucrs.riot.repository.RiotAccountRepository;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RankingStatsServiceTest {

    private final RiotAccountRepository riotAccountRepository = mock(RiotAccountRepository.class);
    private final RankingStatsService rankingStatsService = new RankingStatsService(riotAccountRepository);

    private RiotAccount account(Tier tier, int wins, int losses, String role, Integer championId) {
        RankedStats rankedStats = new RankedStats();
        rankedStats.setTier(tier);
        rankedStats.setWins(wins);
        rankedStats.setLosses(losses);

        RiotAccount riotAccount = new RiotAccount();
        riotAccount.setRankedStats(rankedStats);

        if (role != null || championId != null) {
            PlayerStats playerStats = new PlayerStats();
            playerStats.setPrimaryRole(role);
            playerStats.setMostPlayedChampionId(championId);
            riotAccount.setPlayerStats(playerStats);
        }

        return riotAccount;
    }

    @Test
    void countsTotalPlayersAndAverageWinRate() {
        when(riotAccountRepository.findRankingCandidates(any(), any(), any(), any(), any())).thenReturn(List.of(
                account(Tier.GOLD, 10, 0, null, null),
                account(Tier.GOLD, 0, 10, null, null)));

        RankingStatsResponse stats = rankingStatsService.getStats();

        assertEquals(2, stats.totalRankedPlayers());
        assertEquals(0.5, stats.averageWinRate());
    }

    @Test
    void groupsTierDistribution() {
        when(riotAccountRepository.findRankingCandidates(any(), any(), any(), any(), any())).thenReturn(List.of(
                account(Tier.GOLD, 10, 0, null, null),
                account(Tier.GOLD, 10, 0, null, null),
                account(Tier.DIAMOND, 10, 0, null, null)));

        RankingStatsResponse stats = rankingStatsService.getStats();

        assertEquals(Map.of(Tier.GOLD, 2L, Tier.DIAMOND, 1L), stats.tierDistribution());
    }

    @Test
    void groupsRoleDistributionIgnoringPlayersWithoutPlayerStats() {
        when(riotAccountRepository.findRankingCandidates(any(), any(), any(), any(), any())).thenReturn(List.of(
                account(Tier.GOLD, 10, 0, "MIDDLE", 103),
                account(Tier.GOLD, 10, 0, "MIDDLE", 103),
                account(Tier.GOLD, 10, 0, null, null)));

        RankingStatsResponse stats = rankingStatsService.getStats();

        assertEquals(Map.of("MIDDLE", 2L), stats.roleDistribution());
    }

    @Test
    void ranksTopChampionsByPopularityWithDeterministicTieBreak() {
        when(riotAccountRepository.findRankingCandidates(any(), any(), any(), any(), any())).thenReturn(List.of(
                account(Tier.GOLD, 10, 0, "MIDDLE", 103),
                account(Tier.GOLD, 10, 0, "MIDDLE", 103),
                account(Tier.GOLD, 10, 0, "JUNGLE", 238),
                account(Tier.GOLD, 10, 0, "TOP", 24)));

        RankingStatsResponse stats = rankingStatsService.getStats();

        assertEquals(List.of(
                new ChampionPopularityEntry(103, 2),
                new ChampionPopularityEntry(24, 1),
                new ChampionPopularityEntry(238, 1)), stats.topChampions());
    }

    @Test
    void returnsZeroedStatsWhenThereAreNoEligiblePlayers() {
        when(riotAccountRepository.findRankingCandidates(any(), any(), any(), any(), any())).thenReturn(List.of());

        RankingStatsResponse stats = rankingStatsService.getStats();

        assertEquals(0, stats.totalRankedPlayers());
        assertEquals(0.0, stats.averageWinRate());
        assertEquals(Map.of(), stats.tierDistribution());
        assertEquals(Map.of(), stats.roleDistribution());
        assertEquals(List.of(), stats.topChampions());
    }
}
