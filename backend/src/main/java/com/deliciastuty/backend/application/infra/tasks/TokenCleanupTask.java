package com.deliciastuty.backend.application.infra.tasks;

import com.deliciastuty.backend.application.domain.ports.out.RevokedTokenOutputPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupTask {
    private final RevokedTokenOutputPort revokedTokenOutputPort;

    // roda as 3h da manha, todos os dias
    @Scheduled(cron = "0 0 3 * * *")
    public void executeTokenCleanUp() {
        log.info("--------- Task de clean de tokens antigos ---------");

        int deleteCount = revokedTokenOutputPort.cleanOldRevokeTokens();

        log.info("--------- {} tokens foram limpados do banco de dados ---------", deleteCount);
    }
}
