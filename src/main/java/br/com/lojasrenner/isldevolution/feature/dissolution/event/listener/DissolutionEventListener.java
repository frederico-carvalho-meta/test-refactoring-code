package br.com.lojasrenner.isldevolution.feature.dissolution.event.listener;

import br.com.lojasrenner.isldevolution.entity.DissolutionLog;
import br.com.lojasrenner.isldevolution.feature.dissolution.config.DissolutionFlowConfig;
import br.com.lojasrenner.isldevolution.feature.dissolution.event.DissolutionOrderEvent;
import br.com.lojasrenner.isldevolution.repository.DissolutionLogRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;

@Component
@Slf4j
@AllArgsConstructor
public class DissolutionEventListener {

    private static final String DISSOLUTION_NOTIFICATION_EXCHANGE = "dissolution.notification.exchange";
    private static final String DISSOLUTION_NOTIFICATION_ROUTING_KEY = "dissolution.completed";

    @Autowired
    private DissolutionLogRepository logRepository;

    @Autowired
    private DissolutionFlowConfig config;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * Ouve evento quando pedido é desfeito com sucesso.
     * Registra log de auditoria e publica notificação na fila para sistemas externos.
     */
    @EventListener
    public void onDissolutionOrderEvent(DissolutionOrderEvent event) {
        log.info("EVENT: Pedido desfeito com sucesso — Pedido: {}, Motivo: {}, VT: {}, RMA: {}",
                event.getOrderCode(),
                event.getReason().getDescription(),
                event.getVtCode(),
                event.getRmaCode());

        try {
            recordDissolutionCompletedAudit(event);
            notifyExternalSystems(event);
        } catch (Exception e) {
            log.error("Erro ao processar evento de desfazimento para pedido {}: {}",
                    event.getOrderCode(), e.getMessage(), e);
        }
    }

    /**
     * Registra log de auditoria consolidado do desfazimento concluído.
     */
    private void recordDissolutionCompletedAudit(DissolutionOrderEvent event) {
        if (!config.getAuditingEnabled()) {
            return;
        }

        DissolutionLog auditLog = DissolutionLog.builder()
                .orderId(event.getOrderId())
                .orderCode(event.getOrderCode())
                .actionType("DISSOLUTION_EVENT_COMPLETED")
                .previousStatus(event.getPreviousStatus())
                .newStatus(event.getNewStatus())
                .executedAt(event.getEventDate() != null ? event.getEventDate() : ZonedDateTime.now())
                .executionResult("SUCCESS")
                .details(buildAuditDetails(event))
                .traceId("DISSOL-EVT-" + System.currentTimeMillis() + "-" + Thread.currentThread().getId())
                .build();

        logRepository.save(auditLog);

        log.debug("Auditoria registrada para evento de desfazimento do pedido {}", event.getOrderCode());
    }

    /**
     * Publica evento na fila RabbitMQ para notificar sistemas externos
     * (retaguarda, BI/Analytics, notificações ao cliente).
     */
    private void notifyExternalSystems(DissolutionOrderEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    DISSOLUTION_NOTIFICATION_EXCHANGE,
                    DISSOLUTION_NOTIFICATION_ROUTING_KEY,
                    event
            );

            log.debug("Notificação de desfazimento publicada na fila para pedido {}", event.getOrderCode());
        } catch (Exception e) {
            log.warn("Falha ao publicar notificação de desfazimento na fila para pedido {}: {}",
                    event.getOrderCode(), e.getMessage());
        }
    }

    private String buildAuditDetails(DissolutionOrderEvent event) {
        return String.format("Motivo: %s | VT: %s (sucesso: %s) | RMA: %s (sucesso: %s)",
                event.getReason().getDescription(),
                event.getVtCode(),
                event.getVtGenerationSuccess(),
                event.getRmaCode(),
                event.getRmaGenerationSuccess());
    }
}
