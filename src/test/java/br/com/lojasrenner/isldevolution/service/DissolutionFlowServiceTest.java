package br.com.lojasrenner.isldevolution.service;

import br.com.lojasrenner.isldevolution.entity.Customer;
import br.com.lojasrenner.isldevolution.entity.DissolutionLog;
import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.enumerate.DeliveryType;
import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;
import br.com.lojasrenner.isldevolution.feature.dissolution.config.DissolutionFlowConfig;
import br.com.lojasrenner.isldevolution.repository.DissolutionLogRepository;
import br.com.lojasrenner.isldevolution.repository.DissolutionOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do Fluxo de Desfazimento Automático")
public class DissolutionFlowServiceTest {

    @Mock
    private DissolutionOrderRepository orderRepository;

    @Mock
    private DissolutionLogRepository logRepository;

    @Mock
    private StoreCreditService storeCreditService;

    @Mock
    private RmaService rmaService;

    @Mock
    private DissolutionFlowConfig config;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private DissolutionFlowService dissolutionFlowService;

    @Captor
    private ArgumentCaptor<DissolutionLog> logCaptor;

    private Order testOrder;
    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
                .id(100L)
                .name("Cliente Teste")
                .build();

        testOrder = Order.builder()
                .id(1L)
                .code("ORD-2024-001")
                .status(OrderStatus.PENDING)
                .expirationDate(LocalDate.now().minusDays(15))
                .deliveryType(DeliveryType.STORE)
                .customer(testCustomer)
                .items(new ArrayList<>())
                .build();
    }

    @Nested
    @DisplayName("Processamento de Pedidos Expirados")
    class ProcessExpiredRetireOrders {

        @Test
        @DisplayName("Deve processar pedidos expirados com sucesso — VT + RMA gerados")
        void testProcessExpiredRetireOrdersSuccess() {
            when(config.getExpiredRetireEnabled()).thenReturn(true);
            when(config.getExpiredRetireDays()).thenReturn(10);
            when(config.getVtMaxRetries()).thenReturn(3);
            when(orderRepository.findExpiredRetireOrders(any(LocalDate.class)))
                    .thenReturn(List.of(testOrder));
            when(storeCreditService.generateStoreCredit(any())).thenReturn("VT-12345");
            when(storeCreditService.storeCreditExists(anyLong(), any())).thenReturn(false);
            when(rmaService.generateRMA(any())).thenReturn("RMA-12345");

            dissolutionFlowService.processExpiredRetireOrders();

            verify(orderRepository).findExpiredRetireOrders(any(LocalDate.class));
            verify(storeCreditService).generateStoreCredit(any());
            verify(rmaService).generateRMA(any());
            verify(logRepository, atLeastOnce()).save(any(DissolutionLog.class));
            verify(orderRepository, atLeastOnce()).save(any(Order.class));
        }

        @Test
        @DisplayName("Deve lidar com lista vazia de pedidos expirados — nenhuma ação")
        void testProcessExpiredRetireOrdersEmpty() {
            when(config.getExpiredRetireEnabled()).thenReturn(true);
            when(config.getExpiredRetireDays()).thenReturn(10);
            when(orderRepository.findExpiredRetireOrders(any(LocalDate.class)))
                    .thenReturn(Collections.emptyList());

            dissolutionFlowService.processExpiredRetireOrders();

            verify(orderRepository).findExpiredRetireOrders(any(LocalDate.class));
            verify(storeCreditService, never()).generateStoreCredit(any());
            verify(rmaService, never()).generateRMA(any());
        }

        @Test
        @DisplayName("Deve desabilitar processamento quando flag está false")
        void testProcessingDisabled() {
            when(config.getExpiredRetireEnabled()).thenReturn(false);

            dissolutionFlowService.processExpiredRetireOrders();

            verify(orderRepository, never()).findExpiredRetireOrders(any());
            verify(storeCreditService, never()).generateStoreCredit(any());
        }
    }

    @Nested
    @DisplayName("Processamento de Falhas na Entrega")
    class ProcessDeliveryFailure {

        @Test
        @DisplayName("Deve processar falha com logisticsStatus EM_DEVOLUCAO → DELIVERY_FAILURE_RETURN")
        void testDeliveryFailureReturn() {
            testOrder.setLogisticsStatus("EM_DEVOLUCAO");
            when(config.getVtMaxRetries()).thenReturn(3);
            when(orderRepository.findOrdersWithDeliveryFailure())
                    .thenReturn(List.of(testOrder));
            when(storeCreditService.generateStoreCredit(any())).thenReturn("VT-99999");
            when(storeCreditService.storeCreditExists(anyLong(), any())).thenReturn(false);
            when(rmaService.generateRMA(any())).thenReturn("RMA-99999");

            dissolutionFlowService.processDeliveryFailureOrders();

            verify(orderRepository).findOrdersWithDeliveryFailure();
            verify(storeCreditService).generateStoreCredit(any());
            verify(logRepository, atLeastOnce()).save(logCaptor.capture());

            List<DissolutionLog> savedLogs = logCaptor.getAllValues();
            assertTrue(savedLogs.stream()
                    .anyMatch(log -> log.getDetails() != null
                            && log.getDetails().contains("Falha na entrega - EM DEVOLUÇÃO")));
        }

        @Test
        @DisplayName("Deve processar falha com logisticsStatus DEVOLUCAO_ACORDO_COMERCIAL → DELIVERY_FAILURE_COMMERCIAL")
        void testDeliveryFailureCommercial() {
            testOrder.setLogisticsStatus("DEVOLUCAO_ACORDO_COMERCIAL");
            when(config.getVtMaxRetries()).thenReturn(3);
            when(orderRepository.findOrdersWithDeliveryFailure())
                    .thenReturn(List.of(testOrder));
            when(storeCreditService.generateStoreCredit(any())).thenReturn("VT-COMM");
            when(storeCreditService.storeCreditExists(anyLong(), any())).thenReturn(false);
            when(rmaService.generateRMA(any())).thenReturn("RMA-COMM");

            dissolutionFlowService.processDeliveryFailureOrders();

            verify(logRepository, atLeastOnce()).save(logCaptor.capture());
            List<DissolutionLog> savedLogs = logCaptor.getAllValues();
            assertTrue(savedLogs.stream()
                    .anyMatch(log -> log.getDetails() != null
                            && log.getDetails().contains("Falha na entrega - DEVOLUÇÃO ACORDO COMERCIAL")));
        }

        @Test
        @DisplayName("Deve tratar logisticsStatus nulo como DELIVERY_FAILURE_RETURN (default)")
        void testDeliveryFailureNullLogisticsStatus() {
            testOrder.setLogisticsStatus(null);
            when(config.getVtMaxRetries()).thenReturn(3);
            when(orderRepository.findOrdersWithDeliveryFailure())
                    .thenReturn(List.of(testOrder));
            when(storeCreditService.generateStoreCredit(any())).thenReturn("VT-NULL");
            when(storeCreditService.storeCreditExists(anyLong(), any())).thenReturn(false);
            when(rmaService.generateRMA(any())).thenReturn("RMA-NULL");

            dissolutionFlowService.processDeliveryFailureOrders();

            verify(storeCreditService).generateStoreCredit(any());
        }
    }

    @Nested
    @DisplayName("Geração de VT com Retry")
    class VTGenerationRetry {

        @Test
        @DisplayName("Deve fazer retry ao falhar e ter sucesso na 3ª tentativa")
        void testVTGenerationRetrySuccess() {
            when(config.getExpiredRetireEnabled()).thenReturn(true);
            when(config.getExpiredRetireDays()).thenReturn(10);
            when(config.getVtMaxRetries()).thenReturn(3);
            when(orderRepository.findExpiredRetireOrders(any(LocalDate.class)))
                    .thenReturn(List.of(testOrder));
            when(storeCreditService.storeCreditExists(anyLong(), any())).thenReturn(false);

            when(storeCreditService.generateStoreCredit(any()))
                    .thenThrow(new RuntimeException("Erro VT tentativa 1"))
                    .thenThrow(new RuntimeException("Erro VT tentativa 2"))
                    .thenReturn("VT-12345");

            when(rmaService.generateRMA(any())).thenReturn("RMA-12345");

            dissolutionFlowService.processExpiredRetireOrders();

            verify(storeCreditService, times(3)).generateStoreCredit(any());
            verify(logRepository, atLeast(3)).save(any(DissolutionLog.class));
        }

        @Test
        @DisplayName("Deve falhar definitivamente após esgotar todas as tentativas")
        void testVTGenerationAllRetriesExhausted() {
            when(config.getExpiredRetireEnabled()).thenReturn(true);
            when(config.getExpiredRetireDays()).thenReturn(10);
            when(config.getVtMaxRetries()).thenReturn(3);
            when(orderRepository.findExpiredRetireOrders(any(LocalDate.class)))
                    .thenReturn(List.of(testOrder));
            when(storeCreditService.storeCreditExists(anyLong(), any())).thenReturn(false);

            when(storeCreditService.generateStoreCredit(any()))
                    .thenThrow(new RuntimeException("Erro VT"));

            dissolutionFlowService.processExpiredRetireOrders();

            verify(storeCreditService, times(3)).generateStoreCredit(any());
            verify(rmaService, never()).generateRMA(any());
        }
    }

    @Nested
    @DisplayName("Idempotência — Evitar duplicidades")
    class Idempotency {

        @Test
        @DisplayName("Não deve gerar VT duplicado quando storeCreditCode já existe na Order")
        void testSkipVTWhenAlreadyExists() {
            testOrder.setStoreCreditCode("VT-EXISTENTE");
            when(config.getExpiredRetireEnabled()).thenReturn(true);
            when(config.getExpiredRetireDays()).thenReturn(10);
            when(orderRepository.findExpiredRetireOrders(any(LocalDate.class)))
                    .thenReturn(List.of(testOrder));
            when(rmaService.generateRMA(any())).thenReturn("RMA-12345");

            dissolutionFlowService.processExpiredRetireOrders();

            verify(storeCreditService, never()).generateStoreCredit(any());
            verify(rmaService).generateRMA(any());
        }

        @Test
        @DisplayName("Não deve gerar RMA duplicado quando rmaCode já existe na Order")
        void testSkipRMAWhenAlreadyExists() {
            testOrder.setStoreCreditCode("VT-EXISTENTE");
            testOrder.setRmaCode("RMA-EXISTENTE");
            when(config.getExpiredRetireEnabled()).thenReturn(true);
            when(config.getExpiredRetireDays()).thenReturn(10);

            dissolutionFlowService.processExpiredRetireOrders();

            verify(storeCreditService, never()).generateStoreCredit(any());
            verify(rmaService, never()).generateRMA(any());
        }
    }

    @Nested
    @DisplayName("Fila de Perdas")
    class LossesQueue {

        @Test
        @DisplayName("Deve movimentar pedidos para fila de perdas após 90 dias")
        void testMoveToLossesQueueSuccess() {
            when(config.getLossesQueueEnabled()).thenReturn(true);
            when(config.getLossesQueueDays()).thenReturn(90);
            when(orderRepository.findOrdersForLossesQueue(any(ZonedDateTime.class)))  // ← any matcher
                    .thenReturn(List.of(testOrder));

            dissolutionFlowService.processMovementToLossesQueue();

            verify(orderRepository).findOrdersForLossesQueue(any(ZonedDateTime.class));
            verify(orderRepository).moveToLossesQueue(testOrder.getId());
            verify(logRepository).save(any(DissolutionLog.class));
        }

        @Test
        @DisplayName("Deve desabilitar fila de perdas quando flag está false")
        void testLossesQueueDisabled() {
            when(config.getLossesQueueEnabled()).thenReturn(false);

            dissolutionFlowService.processMovementToLossesQueue();

            verify(orderRepository, never()).findOrdersForLossesQueue(any());
        }
    }

    @Nested
    @DisplayName("Desfazimento Manual")
    class ManualDissolution {

        @Test
        @DisplayName("Deve executar desfazimento manual com sucesso")
        void testManualDissolutionSuccess() {
            when(config.getVtMaxRetries()).thenReturn(3);
            when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
            when(storeCreditService.storeCreditExists(anyLong(), any())).thenReturn(false);
            when(storeCreditService.generateStoreCredit(any())).thenReturn("VT-MANUAL");
            when(rmaService.generateRMA(any())).thenReturn("RMA-MANUAL");

            DissolutionFlowService.DissolutionManualResult result =
                    dissolutionFlowService.processManualDissolution(
                            1L, "ORD-2024-001", "Solicitação do cliente", "MAT-12345");

            assertTrue(result.getSuccess());
            assertEquals("VT-MANUAL", result.getStoreCredit());
            assertEquals("RMA-MANUAL", result.getRmaCode());
            verify(logRepository, atLeast(2)).save(logCaptor.capture());

            List<DissolutionLog> savedLogs = logCaptor.getAllValues();
            assertTrue(savedLogs.stream()
                    .anyMatch(log -> "MAT-12345".equals(log.getCollaboratorMatricula())));
        }

        @Test
        @DisplayName("Deve rejeitar pedido não encontrado")
        void testManualDissolutionOrderNotFound() {
            when(orderRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () ->
                    dissolutionFlowService.processManualDissolution(
                            999L, null, "Motivo", "MAT-12345"));
        }

        @Test
        @DisplayName("Deve rejeitar pedido em status não elegível (LOSSES_QUEUE)")
        void testManualDissolutionInvalidStatus() {
            testOrder.setStatus(OrderStatus.LOSSES_QUEUE);
            when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

            assertThrows(RuntimeException.class, () ->
                    dissolutionFlowService.processManualDissolution(
                            1L, "ORD-2024-001", "Motivo", "MAT-12345"));
        }

        @Test
        @DisplayName("Deve rejeitar pedido cancelado")
        void testManualDissolutionCanceledOrder() {
            testOrder.setStatus(OrderStatus.CANCELED);
            when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

            assertThrows(RuntimeException.class, () ->
                    dissolutionFlowService.processManualDissolution(
                            1L, null, "Motivo", "MAT-12345"));
        }
    }

    @Nested
    @DisplayName("Novos Status no Enum OrderStatus")
    class OrderStatusEnum {

        @Test
        @DisplayName("UNSUCCESSFUL_DELIVERY deve existir e ser resolvível")
        void testInsucessoEntregaExists() {
            OrderStatus status = OrderStatus.getEnum("UNSUCCESSFUL_DELIVERY");
            assertNotNull(status);
            assertEquals(OrderStatus.UNSUCCESSFUL_DELIVERY, status);
        }

        @Test
        @DisplayName("LOSSES_QUEUE deve existir e ser resolvível")
        void testLossesQueueExists() {
            OrderStatus status = OrderStatus.getEnum("LOSSES_QUEUE");
            assertNotNull(status);
            assertEquals(OrderStatus.LOSSES_QUEUE, status);
        }

        @Test
        @DisplayName("VT_GERADO deve existir e ser resolvível")
        void testVtGeradoExists() {
            OrderStatus status = OrderStatus.getEnum("STORE_CREDIT_GENERATED");
            assertNotNull(status);
            assertEquals(OrderStatus.STORE_CREDIT_GENERATED, status);
        }
    }

    @Nested
    @DisplayName("Logs de Auditoria")
    class AuditLogs {

        @Test
        @DisplayName("Deve registrar log com traceId em cada ação")
        void testLogsContainTraceId() {
            when(config.getExpiredRetireEnabled()).thenReturn(true);
            when(config.getExpiredRetireDays()).thenReturn(10);
            when(config.getVtMaxRetries()).thenReturn(3);
            when(orderRepository.findExpiredRetireOrders(any(LocalDate.class)))
                    .thenReturn(List.of(testOrder));
            when(storeCreditService.storeCreditExists(anyLong(), anyString())).thenReturn(false);
            when(storeCreditService.generateStoreCredit(any())).thenReturn("VT-LOG");
            when(rmaService.generateRMA(any())).thenReturn("RMA-LOG");

            dissolutionFlowService.processExpiredRetireOrders();

            verify(logRepository, atLeastOnce()).save(logCaptor.capture());
            List<DissolutionLog> savedLogs = logCaptor.getAllValues();

            savedLogs.forEach(log ->
                    assertNotNull(log.getTraceId(), "TraceId não pode ser nulo"));

            savedLogs.forEach(log ->
                    assertTrue(log.getTraceId().startsWith("DISSOL-"),
                            "TraceId deve iniciar com DISSOL-"));
        }

        @Test
        @DisplayName("Deve registrar log de falha com failureReason")
        void testFailureLogContainsReason() {
            when(config.getExpiredRetireEnabled()).thenReturn(true);
            when(config.getExpiredRetireDays()).thenReturn(10);
            when(config.getVtMaxRetries()).thenReturn(1); // Apenas 1 tentativa
            when(orderRepository.findExpiredRetireOrders(any(LocalDate.class)))
                    .thenReturn(List.of(testOrder));
            when(storeCreditService.storeCreditExists(anyLong(), any())).thenReturn(false);
            when(storeCreditService.generateStoreCredit(any()))
                    .thenThrow(new RuntimeException("Serviço VT indisponível"));

            dissolutionFlowService.processExpiredRetireOrders();

            verify(logRepository, atLeastOnce()).save(logCaptor.capture());
            List<DissolutionLog> savedLogs = logCaptor.getAllValues();

            assertTrue(savedLogs.stream()
                    .anyMatch(log -> "FAILED".equals(log.getExecutionResult())
                            && log.getFailureReason() != null
                            && log.getFailureReason().contains("Serviço VT indisponível")));
        }
    }
}