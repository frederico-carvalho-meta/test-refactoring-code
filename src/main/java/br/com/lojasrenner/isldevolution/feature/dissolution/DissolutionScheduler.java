package br.com.lojasrenner.isldevolution.feature.dissolution;

import br.com.lojasrenner.isldevolution.feature.dissolution.config.DissolutionFlowConfig;
import br.com.lojasrenner.isldevolution.service.DissolutionFlowService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@AllArgsConstructor
@EnableScheduling
public class DissolutionScheduler {

    @Autowired
    private DissolutionFlowService dissolutionFlowService;

    @Autowired
    private DissolutionFlowConfig config;

    /**
     * Executa diariamente às 00:00 (meia-noite)
     * Identifica e processa pedidos RETIRE expirados
     */
    @Scheduled(cron = "${dissolution.config.expiredOrdersCron:0 0 0 * * *}")
    public void scheduleExpiredRetireOrders() {
        if (!config.getSchedulersEnabled()) {
            log.debug("Agendador de pedidos expirados está desabilitado");
            return;
        }

        log.info("SCHEDULER: Processamento de Pedidos Expirados (RETIRE)");
        log.info("Horário: 00:00");
        log.info("Dias configurados - Pedidos Expirados: {}", config.getExpiredRetireDays());

        try {
            dissolutionFlowService.processExpiredRetireOrders();
        } catch (Exception e) {
            log.error("Erro no agendador de pedidos expirados", e);
        }
    }

    /**
     * Executa diariamente às 01:00
     * Processa pedidos com falha na entrega (via Intelipost)
     */
    @Scheduled(cron = "${dissolution.config.deliveryFailureCron:0 0 1 * * *}")
    public void scheduleDeliveryFailureOrders() {
        if (!config.getSchedulersEnabled()) {
            log.debug("Agendador de falha na entrega está desabilitado");
            return;
        }

        log.info("SCHEDULER: Processamento de Falhas na Entrega");
        log.info("Horário: 01:00");

        try {
            dissolutionFlowService.processDeliveryFailureOrders();
        } catch (Exception e) {
            log.error("Erro no agendador de falha na entrega", e);
        }
    }

    /**
     * Executa diariamente às 02:00
     * Move pedidos à fila de Perdas (após 90 dias de expiração)
     */
    @Scheduled(cron = "${dissolution.config.lossesOrdersCron:0 0 2 * * *}")
    public void scheduleMovementToLossesQueue() {
        if (!config.getLossesQueueEnabled()) {
            log.debug("Agendador de fila de perdas está desabilitado");
            return;
        }

        log.info("SCHEDULER: Movimentação para Fila de Perdas");
        log.info("Horário: 02:00");
        log.info("Dias configurados - Fila de Perdas: {}", config.getLossesQueueDays());

        try {
            dissolutionFlowService.processMovementToLossesQueue();
        } catch (Exception e) {
            log.error("Erro no agendador de fila de perdas", e);
        }
    }
}
