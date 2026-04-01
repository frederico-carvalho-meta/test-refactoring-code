package br.com.lojasrenner.isldevolution.feature.dissolution.event.listener;

import br.com.lojasrenner.isldevolution.entity.DissolutionLog;
import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.enumerate.DissolutionReasonType;
import br.com.lojasrenner.isldevolution.feature.dissolution.event.LogisticsEvent;
import br.com.lojasrenner.isldevolution.repository.DissolutionLogRepository;
import br.com.lojasrenner.isldevolution.repository.DissolutionOrderRepository;
import br.com.lojasrenner.isldevolution.service.DissolutionFlowService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@AllArgsConstructor
public class LogisticsEventListener {

    @Autowired
    private DissolutionFlowService dissolutionFlowService;

    @Autowired
    private DissolutionOrderRepository orderRepository;

    @Autowired
    private DissolutionLogRepository logRepository;

    /**
     * Ouve eventos de mudança de status logístico
     * Processa automaticamente quando há falha na entrega
     */
    @EventListener
    @Transactional
    public void onLogisticsStatusChanged(LogisticsEvent event) {

        log.info("EVENT: Evento logístico recebido");
        log.info("Event ID: {}", event.getEventId());
        log.info("Pedido: {}", event.getOrderCode());
        log.info("Status: {} → {}", event.getPreviousLogisticsStatus(), event.getLogisticsStatus());
        log.info("Data: {}", event.getEventDate());
        log.info("Transportadora: {}", event.getCarrier());

        try {
            event.setProcessed(true);

            if (!shouldProcessEvent(event)) {
                log.debug("Evento não requer processamento de desfazimento");
                return;
            }

            event.setRequiresDissolution(true);

            Order order = orderRepository.findById(event.getOrderId())
                    .orElseThrow(() -> {
                        log.error("Pedido não encontrado: {}", event.getOrderCode());
                        return new Exception("Pedido não encontrado: " + event.getOrderCode());
                    });

            log.info("Pedido encontrado: ID={}, Status={}", order.getId(), order.getStatus());

            order.setLogisticsStatus(event.getLogisticsStatus());
            order.setLastLogisticsUpdate(event.getEventDate());
            orderRepository.save(order);

            log.info("Status logístico atualizado: {}", event.getLogisticsStatus());

            DissolutionReasonType reason = determineDeliveryFailureReason(event);

            log.warn("Falha na entrega detectada! Iniciando fluxo de desfazimento automático");
            log.warn("Motivo: {}", reason.getDescription());

            dissolutionFlowService.processDissolutionFromLogisticsEvent(order, reason, event);

            log.info("Fluxo de desfazimento iniciado automaticamente");

            recordLogisticsEventProcessing(order, event, "SUCCESS");

        } catch (Exception e) {
            log.error("Erro ao processar evento logístico: {}", e.getMessage(), e);
            event.setCritical(true);
            recordLogisticsEventProcessing(null, event, "ERROR: " + e.getMessage());
        }
    }

    /**
     * Valida se evento requer processamento
     * Apenas eventos de falha na entrega disparam desfazimento
     */
    private boolean shouldProcessEvent(LogisticsEvent event) {
        if (event == null || event.getLogisticsStatus() == null) {
            return false;
        }

        String status = event.getLogisticsStatus().toUpperCase();

        return status.contains("DEVOLUCAO") ||
                status.contains("RECUSADO") ||
                status.contains("FALHA") ||
                status.contains("PERDIDO") ||
                status.contains("ATRASO") ||
                status.contains("ACORDO_COMERCIAL");
    }

    /**
     * Mapeia status logístico para razão de desfazimento
     */
    private DissolutionReasonType determineDeliveryFailureReason(LogisticsEvent event) {
        String status = event.getLogisticsStatus().toUpperCase();

        if (status.contains("EM_DEVOLUCAO")) {
            return DissolutionReasonType.DELIVERY_FAILURE_RETURN;
        } else if (status.contains("ACORDO_COMERCIAL")) {
            return DissolutionReasonType.DELIVERY_FAILURE_COMMERCIAL;
        } else if (status.contains("RECUSADO")) {
            return DissolutionReasonType.DELIVERY_FAILURE_RETURN;
        } else if (status.contains("PERDIDO")) {
            return DissolutionReasonType.DELIVERY_FAILURE_RETURN;
        } else if (status.contains("FALHA")) {
            return DissolutionReasonType.DELIVERY_FAILURE_RETURN;
        }

        return DissolutionReasonType.DELIVERY_FAILURE_RETURN;
    }

    /**
     * Registra processamento do evento de logística
     */
    private void recordLogisticsEventProcessing(Order order, LogisticsEvent event, String result) {
        try {
            if (order != null) {
                DissolutionLog log = DissolutionLog.builder()
                        .orderId(order.getId())
                        .orderCode(order.getCode())
                        .actionType("LOGISTICS_EVENT_PROCESSED")
                        .previousStatus(event.getPreviousLogisticsStatus())
                        .newStatus(event.getLogisticsStatus())
                        .executedAt(event.getEventDate())
                        .executionResult(result)
                        .details(String.format(
                                "Event ID: %s | Carrier: %s | Tracking: %s",
                                event.getEventId(),
                                event.getCarrier(),
                                event.getTrackingCode()
                        ))
                        .traceId(event.getCorrelationId())
                        .build();

                logRepository.save(log);
            }
        } catch (Exception e) {
            log.warn("Erro ao registrar log do evento logístico: {}", e.getMessage());
        }
    }
}
