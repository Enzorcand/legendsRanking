package portfolio.pucrs.riot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import portfolio.pucrs.riot.entity.RiotAccount;
import portfolio.pucrs.riot.repository.RiotAccountRepository;

import java.util.List;

@Component
@ConditionalOnProperty(name = "riot.sync.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class RiotAccountSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(RiotAccountSyncScheduler.class);

    private final RiotAccountRepository riotAccountRepository;
    private final RiotAccountService riotAccountService;

    public RiotAccountSyncScheduler(RiotAccountRepository riotAccountRepository, RiotAccountService riotAccountService) {
        this.riotAccountRepository = riotAccountRepository;
        this.riotAccountService = riotAccountService;
    }

    @Scheduled(cron = "${riot.sync.scheduler.cron:0 0 */6 * * *}")
    public void syncAllLinkedAccounts() {
        List<Long> riotAccountIds = riotAccountRepository.findAll().stream().map(RiotAccount::getId).toList();

        int syncedCount = 0;
        for (Long riotAccountId : riotAccountIds) {
            if (riotAccountService.syncIfDue(riotAccountId)) {
                syncedCount++;
            }
        }

        log.info("Scheduled Riot account sync finished: {}/{} accounts synced", syncedCount, riotAccountIds.size());
    }
}
