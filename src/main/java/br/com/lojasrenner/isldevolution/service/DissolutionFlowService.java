package br.com.lojasrenner.isldevolution.service;

import br.com.lojasrenner.isldevolution.entity.DissolutionLog;
import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.entity.ItemPartial;
import br.com.lojasrenner.isldevolution.enumerate.DissolutionReasonType;
import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;
import br.com.lojasrenner.isldevolution.feature.dissolution.config.DissolutionFlowConfig;
import br.com.lojasrenner.isldevolution.feature.dissolution.event.DissolutionOrderEvent;
import br.com.lojasrenner.isldevolution.feature.dissolution.event.LogisticsEvent;
import br.com.lojasrenner.isldevolution.repository.DissolutionLogRepository;
import br.com.lojasrenner.isldevolution.repository.DissolutionOrderRepository;
import br.com.lojasrenner.isldevolution.request.RmaOrderRequest;
import br.com.lojasrenner.isldevolution.request.StoreCreditOrderRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static br.com.lojasrenner.isldevolution.enumerate.OrderStatus.*;

@Service
@Slf4j
public class DissolutionFlowService {

    @Autowired
    private DissolutionOrderRepository orderRepository;

    @Autowired
    private DissolutionLogRepository logRepository;

    @Autowired
    private StoreCreditService storeCreditService;

    @Autowired
    private RmaService rmaService;

    @Autowired
    private DissolutionFlowConfig config;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private TrueVueService trueVueService;

    @Transactional
    public void processExpiredRetireOrders() {
        log.info("=== INICIANDO PROCESSAMENTO DE PEDIDOS EXPIRADOS (RETIRE) ===");

        if (!config.getExpiredRetireEnabled()) {
            log.warn("Processamento de pedidos expirados está DESABILITADO");
            return;
        }

        LocalDate expirationDate = LocalDate.now().minusDays(config.getExpiredRetireDays());
        List<Order> expiredOrders = orderRepository.findExpiredRetireOrders(expirationDate);

        if (expiredOrders.isEmpty()) {
            log.info("Nenhum pedido expirado encontrado");
            return;
        }
        List<Order> filteredOrders = filterByEnabledStores(expiredOrders);
        log.info("Encontrados {} pedidos expirados", expiredOrders.size());

        expiredOrders.forEach(order -> {
            try {
                executeDissolutionFlow(order, DissolutionReasonType.EXPIRED);
                log.info("Pedido {} processado com sucesso", order.getCode());
            } catch (Exception e) {
                log.error("Erro ao processar pedido {}: {}", order.getCode(), e.getMessage(), e);
                recordFailure(order, DissolutionReasonType.EXPIRED, e, null);
            }
        });

        log.info("=== PROCESSAMENTO CONCLUÍDO ===");
    }

    @Transactional
    public void processDeliveryFailureOrders() {
        log.info("=== PROCESSANDO PEDIDOS COM FALHA NA ENTREGA ===");

        List<Order> failedOrders = orderRepository.findOrdersWithDeliveryFailure();

        if (failedOrders.isEmpty()) {
            log.info("Nenhum pedido com falha na entrega encontrado");
            return;
        }

        List<Order> filteredOrders = filterByEnabledStores(failedOrders);
        log.info("Encontrados {} pedidos com falha na entrega", failedOrders.size());

        failedOrders.forEach(order -> {
            try {
                DissolutionReasonType reason = determineDeliveryFailureReason(order);
                executeDissolutionFlow(order, reason);
                log.info("Pedido {} movido para devolução retaguarda", order.getCode());
            } catch (Exception e) {
                log.error("Erro ao processar pedido {}: {}", order.getCode(), e.getMessage(), e);
                recordFailure(order, DissolutionReasonType.DELIVERY_FAILURE_RETURN, e, null);
            }
        });
    }

    @Transactional
    public DissolutionManualResult processManualDissolution(Long orderId, String orderCode,
                                                            String reason, String collaboratorMatricula) {
        log.info("=== DESFAZIMENTO MANUAL ===");
        log.info("Pedido: {} (ID: {}) | Solicitante: {} | Motivo: {}",
                orderCode, orderId, collaboratorMatricula, reason);

        Order order;

        if (orderId != null) {
            order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Pedido não encontrado: ID " + orderId));
        } else if (orderCode != null && !orderCode.isEmpty()) {
            order = orderRepository.findById(Long.parseLong(orderCode))
                    .orElseThrow(() -> new RuntimeException("Pedido não encontrado: " + orderCode));
        } else {
            throw new RuntimeException("ID ou código do pedido obrigatório");
        }

        if (LOSSES_QUEUE.equals(order.getStatus()) || CANCELED.equals(order.getStatus())) {
            throw new RuntimeException("Pedido " + order.getCode() +
                    " em status " + order.getStatus().getCode() + " não é elegível para desfazimento");
        }

        String traceId = generateTraceId();
        DissolutionLog manualLog = DissolutionLog.builder()
                .orderId(order.getId())
                .orderCode(order.getCode())
                .actionType("MANUAL_DISSOLUTION_INITIATED")
                .previousStatus(order.getStatus().getCode())
                .newStatus("PROCESSING_DISSOLUTION")
                .collaboratorMatricula(collaboratorMatricula)
                .executedAt(ZonedDateTime.now())
                .executionResult("IN_PROGRESS")
                .traceId(traceId)
                .details("Desfazimento manual solicitado. Motivo: " + reason)
                .build();
        logRepository.save(manualLog);

        executeDissolutionFlow(order, DissolutionReasonType.MANUAL);

        DissolutionLog completionLog = DissolutionLog.builder()
                .orderId(order.getId())
                .orderCode(order.getCode())
                .actionType("MANUAL_DISSOLUTION_COMPLETED")
                .previousStatus("PROCESSING_DISSOLUTION")
                .newStatus(order.getStatus().getCode())
                .collaboratorMatricula(collaboratorMatricula)
                .executedAt(ZonedDateTime.now())
                .executionResult("SUCCESS")
                .traceId(traceId)
                .details(String.format("VT: %s | RMA: %s | Motivo: %s",
                        order.getStoreCreditCode(), order.getRmaCode(), reason))
                .build();
        logRepository.save(completionLog);

        return DissolutionManualResult.builder()
                .success(true)
                .storeCredit(order.getStoreCreditCode())
                .rmaCode(order.getRmaCode())
                .build();
    }

    @Transactional
    public void executeDissolutionFlow(Order order, DissolutionReasonType reason) {
        String orderCode = order.getCode();

        log.info("Iniciando fluxo de desfazimento para pedido: {} (Motivo: {})",
                orderCode, reason.getDescription());

        String traceId = generateTraceId();
        DissolutionLog initiationLog = createLog(order, "DISSOLUTION_INITIATED",
                order.getStatus().getCode(), "PROCESSING", reason, traceId);
        logRepository.save(initiationLog);

        try {
            order.setStatus(OrderStatus.PROCESSING_DISSOLUTION);
            orderRepository.save(order);
            log.debug("Status atualizado para PROCESSING_DISSOLUTION");

            String storeCode;
            if (order.getStoreCreditCode() != null && !order.getStoreCreditCode().isEmpty()) {
                log.warn("VT já existe para pedido {}: {} — reutilizando (idempotência)",
                        orderCode, order.getStoreCreditCode());
                storeCode = order.getStoreCreditCode();
            } else if (storeCreditService.storeCreditExists(order.getId(), null)) {
                log.warn("VT encontrado no serviço externo para pedido {} — evitando duplicidade", orderCode);
                storeCode = order.getStoreCreditCode(); // já foi setado
            } else {
                storeCode = generateStoreCreditWithRetry(order, reason, traceId);
            }

            if (storeCode == null) {
                log.warn("Falha ao gerar VT após {} tentativas", config.getVtMaxRetries());
                order.setStatus(STORE_CREDIT_PENDING);
                orderRepository.save(order);
                recordFailure(order, reason, new Exception("VT generation failed after " +
                        config.getVtMaxRetries() + " attempts"), null);
                return;
            }

            order.setStoreCreditCode(storeCode);
            order.setStatus(STORE_CREDIT_GENERATED);
            order.setStoreCodeGenerated(ZonedDateTime.now());

            String rmaCode = generateRmaWithValidation(order, storeCode, traceId);

            if (rmaCode == null) {
                log.warn("Falha ao gerar RMA para pedido {}", orderCode);
                orderRepository.save(order);
                recordFailure(order, reason, new Exception("RMA generation failed"), null);
                return;
            }

            order.setRmaCode(rmaCode);
            order.setRmaStatus(RMA_GENERATED.getDescription());
            order.setRmaCodeGenerated(ZonedDateTime.now());

            order.setStatus(OrderStatus.STORE_CREDIT_GENERATED);
            order.setDissolutionDate(ZonedDateTime.now());
            order.setDissolutionReasonType(reason.getDescription());
            orderRepository.save(order);

            DissolutionLog successLog = createLog(order, "STORECREDIT_AND_RMA_GENERATED",
                    "PROCESSING_DISSOLUTION", STORE_CREDIT_GENERATED.getCode(), reason, traceId);
            successLog.setDetails(String.format("VT: %s | RMA: %s", storeCode, rmaCode));
            logRepository.save(successLog);
            reactivateRfidItems(order, traceId);
            publishDissolutionEvent(order, reason, storeCode, rmaCode, true, true);

            log.info("Desfazimento completo para pedido {}: VT={}, RMA={}",
                    orderCode, storeCode, rmaCode);

        } catch (Exception e) {
            log.error("Erro crítico no fluxo de desfazimento: {}", e.getMessage(), e);
            order.setDissolutionStatus("ERROR");
            orderRepository.save(order);
            recordFailure(order, reason, e, null);
            throw new RuntimeException("Dissolution flow failed: " + e.getMessage(), e);
        }
    }

    private String generateStoreCreditWithRetry(Order order, DissolutionReasonType reason, String traceId) {
        String orderCode = order.getCode();

        for (int attempt = 1; attempt <= config.getVtMaxRetries(); attempt++) {
            try {
                log.info("Tentativa {} de {} para gerar VT do pedido {}",
                        attempt, config.getVtMaxRetries(), orderCode);

                StoreCreditOrderRequest vtRequest = StoreCreditOrderRequest.builder()
                        .orderId(order.getId())
                        .orderCode(orderCode)
                        .customerId(order.getCustomer().getId())
                        .customerDocument(order.getCustomer().getIdentificationDocument())
                        .customerName(order.getCustomer().getName())
                        .customerEmail(order.getCustomer().getEmail())
                        .customerPhone(order.getCustomer().getPhone())
                        .reason(reason.getDescription())
                        .traceId(traceId)
                        .source("DISSOLUTION_FLOW")
                        .companyId(order.getTargetStore() != null ? order.getTargetStore().getCode() : null)
                        .deliveryType(order.getDeliveryType() != null ? order.getDeliveryType().name() : null)
                        .build();

                String storeCode = storeCreditService.generateStoreCredit(vtRequest);

                DissolutionLog vtLog = DissolutionLog.builder()
                        .orderId(order.getId())
                        .orderCode(orderCode)
                        .actionType("VT_GENERATED")
                        .executedAt(ZonedDateTime.now())
                        .executionResult("SUCCESS")
                        .attemptNumber(attempt)
                        .maxRetries(config.getVtMaxRetries())
                        .traceId(traceId)
                        .details("VT Code: " + storeCode)
                        .build();
                logRepository.save(vtLog);

                log.info("Vale-troca gerado com sucesso na tentativa {}: {}", attempt, storeCode);

                return storeCode;

            } catch (Exception e) {
                log.warn("Falha na tentativa {} de gerar VT: {}", attempt, e.getMessage());

                DissolutionLog failLog = DissolutionLog.builder()
                        .orderId(order.getId())
                        .orderCode(orderCode)
                        .actionType("VT_GENERATION_FAILED")
                        .executedAt(ZonedDateTime.now())
                        .executionResult("FAILED")
                        .attemptNumber(attempt)
                        .maxRetries(config.getVtMaxRetries())
                        .failureReason(e.getMessage())
                        .traceId(traceId)
                        .build();
                logRepository.save(failLog);

                if (attempt < config.getVtMaxRetries()) {
                    try {
                        Thread.sleep(2000L * attempt); // Backoff exponencial
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }

        log.error("VT não pôde ser gerado após {} tentativas para pedido {}",
                config.getVtMaxRetries(), orderCode);
        return null;
    }

    /**
     * Gera RMA com validações de duplicidade
     */
    private String generateRmaWithValidation(Order order, String storeCredit, String traceId) {
        try {
            log.info("Gerando RMA para pedido: {}", order.getCode());

            if (order.getRmaCode() != null && !order.getRmaCode().isEmpty()) {
                log.warn("RMA já existe para este pedido: {} — reutilizando (idempotência)",
                        order.getRmaCode());
                return order.getRmaCode();
            }

            RmaOrderRequest rmaRequest = RmaOrderRequest.builder()
                    .orderId(order.getId())
                    .orderCode(order.getCode())
                    .storeCredit(storeCredit)
                    .items(order.getItems())
                    .customerId(order.getCustomer().getId())
                    .traceId(traceId)
                    .build();

            String rmaCode = rmaService.generateRMA(rmaRequest);

            DissolutionLog rmaLog = DissolutionLog.builder()
                    .orderId(order.getId())
                    .orderCode(order.getCode())
                    .actionType("RMA_GENERATED")
                    .executedAt(ZonedDateTime.now())
                    .executionResult("SUCCESS")
                    .traceId(traceId)
                    .details("RMA Code: " + rmaCode + " | VT Code: " + storeCredit)
                    .build();
            logRepository.save(rmaLog);

            log.info("RMA gerado com sucesso: {}", rmaCode);
            return rmaCode;

        } catch (Exception e) {
            log.error("Erro ao gerar RMA para pedido {}: {}", order.getCode(), e.getMessage(), e);

            DissolutionLog rmaFailLog = DissolutionLog.builder()
                    .orderId(order.getId())
                    .orderCode(order.getCode())
                    .actionType("RMA_GENERATION_FAILED")
                    .executedAt(ZonedDateTime.now())
                    .executionResult("FAILED")
                    .failureReason(e.getMessage())
                    .traceId(traceId)
                    .build();
            logRepository.save(rmaFailLog);

            return null;
        }
    }

    @Transactional
    public void processMovementToLossesQueue() {
        log.info("=== PROCESSANDO MOVIMENTAÇÃO PARA FILA DE PERDAS ===");

        if (!config.getLossesQueueEnabled()) {
            log.warn("Movimentação para fila de perdas está DESABILITADA");
            return;
        }

        List<Order> ordersForLosses = orderRepository.
                findOrdersForLossesQueue(ZonedDateTime.now().minusDays(config.getLossesQueueDays()));

        if (ordersForLosses.isEmpty()) {
            log.info("Nenhum pedido elegível para fila de perdas");
            return;
        }

        log.info("Encontrados {} pedidos para mover à fila de perdas", ordersForLosses.size());

        ordersForLosses.forEach(order -> {
            try {
                orderRepository.moveToLossesQueue(order.getId());

                DissolutionLog lossesLog = createLog(order, "MOVED_TO_LOSSES_QUEUE",
                        order.getStatus().getCode(), "LOSSES_QUEUE",
                        DissolutionReasonType.EXPIRED, generateTraceId());
                logRepository.save(lossesLog);

                log.info("Pedido {} movido para fila de perdas", order.getCode());

            } catch (Exception e) {
                log.error("Erro ao mover pedido {} para perdas: {}", order.getCode(), e.getMessage());
            }
        });
    }

    private DissolutionReasonType determineDeliveryFailureReason(Order order) {
        if ("DEVOLUCAO_ACORDO_COMERCIAL".equals(order.getLogisticsStatus())) {
            return DissolutionReasonType.DELIVERY_FAILURE_COMMERCIAL;
        }
        return DissolutionReasonType.DELIVERY_FAILURE_RETURN;
    }

    private DissolutionLog createLog(Order order, String actionType, String previousStatus,
                                     String newStatus, DissolutionReasonType reason, String traceId) {
        return DissolutionLog.builder()
                .orderId(order.getId())
                .orderCode(order.getCode())
                .actionType(actionType)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .executedAt(ZonedDateTime.now())
                .executionResult("SUCCESS")
                .details(reason.getDescription())
                .traceId(traceId)
                .build();
    }

    private void recordFailure(Order order, DissolutionReasonType reason, Exception e,
                               String collaboratorMatricula) {
        DissolutionLog failureLog = DissolutionLog.builder()
                .orderId(order.getId())
                .orderCode(order.getCode())
                .actionType("DISSOLUTION_FAILED")
                .previousStatus(order.getStatus().getCode())
                .newStatus("ERROR")
                .executedAt(ZonedDateTime.now())
                .executionResult("FAILED")
                .failureReason(e.getMessage())
                .collaboratorMatricula(collaboratorMatricula)
                .traceId(generateTraceId())
                .build();
        logRepository.save(failureLog);
    }

    private void publishDissolutionEvent(Order order, DissolutionReasonType reason,
                                         String vtCode, String rmaCode,
                                         Boolean vtSuccess, Boolean rmaSuccess) {
        DissolutionOrderEvent event = DissolutionOrderEvent.builder()
                .orderId(order.getId())
                .orderCode(order.getCode())
                .reason(reason)
                .newStatus(order.getStatus().getCode())
                .vtCode(vtCode)
                .vtGenerationSuccess(vtSuccess)
                .rmaCode(rmaCode)
                .rmaGenerationSuccess(rmaSuccess)
                .eventDate(ZonedDateTime.now())
                .build();

        eventPublisher.publishEvent(event);
        log.debug("Evento de desfazimento publicado: {}", event);
    }

    @Transactional
    public void processDissolutionFromLogisticsEvent(Order order, DissolutionReasonType reason, LogisticsEvent logisticsEvent) {
        log.info("Iniciando desfazimento a partir de evento logístico: {}", logisticsEvent.getEventId());

        executeDissolutionFlow(order, reason);

        DissolutionLog eventLog = DissolutionLog.builder()
                .orderId(order.getId())
                .orderCode(order.getCode())
                .actionType("DISSOLUTION_FROM_LOGISTICS_EVENT")
                .details(String.format(
                        "Event ID: %s | Status: %s | Carrier: %s | Tracking: %s",
                        logisticsEvent.getEventId(),
                        logisticsEvent.getLogisticsStatus(),
                        logisticsEvent.getCarrier(),
                        logisticsEvent.getTrackingCode()
                ))
                .executedAt(logisticsEvent.getEventDate())
                .executionResult("SUCCESS")
                .traceId(logisticsEvent.getCorrelationId())
                .build();

        logRepository.save(eventLog);
    }

    private void reactivateRfidItems(Order order, String traceId) {
        try {
            List<String> epcs = extractEpcsFromOrder(order);
            if (epcs.isEmpty()) {
                log.info("Nenhum EPC encontrado para reativação | Pedido: {}", order.getCode());
                return;
            }

            String siteCode = order.getTargetStore() != null ? order.getTargetStore().getCode() : "000";
            log.info("Reativando {} EPCs no TrueVUE | Pedido: {} | Loja: {}",
                    epcs.size(), order.getCode(), siteCode);

            String result = trueVueService.updateItemLocation(epcs, siteCode);

            DissolutionLog rfidLog = DissolutionLog.builder()
                    .orderId(order.getId())
                    .orderCode(order.getCode())
                    .actionType("RFID_REACTIVATION_SUCCESS")
                    .executedAt(ZonedDateTime.now())
                    .executionResult("SUCCESS")
                    .traceId(traceId)
                    .details(String.format("EPCs: %d | Loja: %s | Resultado: %s",
                            epcs.size(), siteCode, result))
                    .build();
            logRepository.save(rfidLog);

            log.info("Reativação RFID concluída | Pedido: {} | {}", order.getCode(), result);

        } catch (Exception e) {
            log.warn("RFID_REACTIVATION_WARNING | Pedido: {} | Erro: {} (não impede fluxo)",
                    order.getCode(), e.getMessage());

            DissolutionLog rfidFailLog = DissolutionLog.builder()
                    .orderId(order.getId())
                    .orderCode(order.getCode())
                    .actionType("RFID_REACTIVATION_FAILED")
                    .executedAt(ZonedDateTime.now())
                    .executionResult("WARNING")
                    .failureReason(e.getMessage())
                    .traceId(traceId)
                    .build();
            logRepository.save(rfidFailLog);
        }
    }

    private List<String> extractEpcsFromOrder(Order order) {
        if (CollectionUtils.isEmpty(order.getItems())) {
            return List.of();
        }
        return order.getItems().stream()
                .filter(item -> !CollectionUtils.isEmpty(item.getItemPartials()))
                .flatMap(item -> item.getItemPartials().stream())
                .map(ItemPartial::getEpc)
                .filter(epc -> epc != null && !epc.trim().isEmpty())
                .collect(Collectors.toList());
    }

    private List<Order> filterByEnabledStores(List<Order> orders) {
        List<String> enabledStores = config.getEnabledStores();
        if (enabledStores == null || enabledStores.isEmpty()) {
            return orders; // Todas habilitadas
        }
        return orders.stream()
                .filter(order -> order.getTargetStore() != null
                        && enabledStores.contains(order.getTargetStore().getCode()))
                .collect(Collectors.toList());
    }

    private String generateTraceId() {
        return "DISSOL-" + System.currentTimeMillis() + "-" + Thread.currentThread().getId();
    }

    @lombok.Builder
    @lombok.Data
    public static class DissolutionManualResult {
        private Boolean success;
        private String storeCredit;
        private String rmaCode;
    }
}
