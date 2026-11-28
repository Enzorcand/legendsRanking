package portfolio.pucrs.riot.service;

import org.junit.jupiter.api.Test;
import portfolio.pucrs.riot.entity.RiotAccount;
import portfolio.pucrs.riot.repository.RiotAccountRepository;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RiotAccountSyncSchedulerTest {

    private final RiotAccountRepository riotAccountRepository = mock(RiotAccountRepository.class);
    private final RiotAccountService riotAccountService = mock(RiotAccountService.class);
    private final RiotAccountSyncScheduler scheduler =
            new RiotAccountSyncScheduler(riotAccountRepository, riotAccountService);

    private RiotAccount riotAccount(Long id) {
        RiotAccount riotAccount = new RiotAccount();
        riotAccount.setId(id);
        return riotAccount;
    }

    @Test
    void syncsEveryLinkedRiotAccount() {
        when(riotAccountRepository.findAll()).thenReturn(List.of(riotAccount(1L), riotAccount(2L), riotAccount(3L)));

        scheduler.syncAllLinkedAccounts();

        verify(riotAccountService).syncIfDue(1L);
        verify(riotAccountService).syncIfDue(2L);
        verify(riotAccountService).syncIfDue(3L);
    }

    @Test
    void doesNothingWhenThereAreNoLinkedAccounts() {
        when(riotAccountRepository.findAll()).thenReturn(List.of());

        scheduler.syncAllLinkedAccounts();

        verify(riotAccountService, never()).syncIfDue(any());
    }
}
