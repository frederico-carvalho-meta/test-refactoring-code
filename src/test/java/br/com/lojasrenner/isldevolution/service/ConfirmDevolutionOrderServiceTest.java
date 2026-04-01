package br.com.lojasrenner.isldevolution.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.lojasrenner.isldevolution.entity.Item;
import br.com.lojasrenner.isldevolution.entity.ItemPartial;
import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.facade.RetireNaLojaClient;
import br.com.lojasrenner.isldevolution.repository.OrderRepository;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionOrderResponse;
import br.com.lojasrenner.isldevolution.response.DevolutionRetireResponse.OrderDevolutionRetireResponse;

@ExtendWith(MockitoExtension.class)
public class ConfirmDevolutionOrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ConfirmDevolutionFromOmsRetireService confirmDevolutionFromOmsRetireService;

    @Mock
    private UpdateDevolutionService updateDevolutionService;

    @Mock
    private TrueVueService trueVueService;

    @Mock
    private RetireNaLojaClient retireNaLojaClient;

    @InjectMocks
    private ConfirmDevolutionOrderService confirmDevolutionOrderService;

    @Captor
    private ArgumentCaptor<List<ConfirmDevolutionOrderRequest>> orderRequestCaptor;

    @Captor
    private ArgumentCaptor<List<String>> epcsCaptor;

    @Captor
    private ArgumentCaptor<ConfirmDevolutionResponse> devolutionResponseCaptor;

    private String collaboratorUid;
    private Long storeCode;
    private String locale;
    private String company;
    private ConfirmDevolutionOrderRequest request;

    @BeforeEach
    public void setUp() {
        collaboratorUid = "12345";
        storeCode = 1L;
        locale = "pt-BR";
        company = "RENNER";

        request = ConfirmDevolutionOrderRequest.builder()
                .orderCode("ORD123")
                .source("OMS")
                .build();
    }

    private void mockRetireNaLojaClient(String orderCode, String origemPedido) {
        OrderDevolutionRetireResponse retireResponse = OrderDevolutionRetireResponse.builder()
                .numeroPedido(orderCode)
                .origemPedido(origemPedido)
                .build();
        when(retireNaLojaClient.getOrderByCode(orderCode)).thenReturn(retireResponse);
    }

    @Test
    public void testExecute_Success_WithEpcs() {
        // Arrange
        mockRetireNaLojaClient("ORD123", "OMS");

        Order order = createOrderWithEpcs(Arrays.asList("EPC001", "EPC002", "EPC003"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = createSuccessDevolutionResponse("ORD123");
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture()))
                .thenReturn(devolutionResponse);

        when(trueVueService.updateItemLocation(epcsCaptor.capture(), eq("1")))
                .thenReturn("TrueVUE atualizado com sucesso");

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, request
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("ORD123", response.getOrderCode());
        assertEquals("OMS", response.getSource());
        assertEquals("TrueVUE atualizado com sucesso", response.getTrueVueResult());

        List<ConfirmDevolutionOrderRequest> capturedRequests = orderRequestCaptor.getValue();
        assertEquals(1, capturedRequests.size());
        assertEquals("ORD123", capturedRequests.get(0).getOrderCode());
        assertEquals("OMS", capturedRequests.get(0).getSource());

        List<String> capturedEpcs = epcsCaptor.getValue();
        assertEquals(3, capturedEpcs.size());
        assertTrue(capturedEpcs.contains("EPC001"));
        assertTrue(capturedEpcs.contains("EPC002"));
        assertTrue(capturedEpcs.contains("EPC003"));

        verify(orderRepository, times(1)).findByCode("ORD123");
        // ✅ Todos os argumentos usando eq()
        verify(confirmDevolutionFromOmsRetireService, times(1)).execute(eq(company), eq(capturedRequests));
        verify(updateDevolutionService, times(1)).execute(eq(devolutionResponse));
        verify(trueVueService, times(1)).updateItemLocation(eq(capturedEpcs), eq("1"));
    }

    @Test
    public void testExecute_OrderNotFound() {
        // Arrange
        mockRetireNaLojaClient("ORD123", "OMS");

        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.empty());

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, request
        );

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("ORD123", response.getOrderCode());
        assertEquals("OMS", response.getSource());
        assertTrue(response.getMessage().contains("Order não encontrada no banco local"));

        verifyNoInteractions(confirmDevolutionFromOmsRetireService);
        verifyNoInteractions(updateDevolutionService);
        verifyNoInteractions(trueVueService);
    }

    @Test
    public void testExecute_ExternalSystemError() {
        // Arrange
        mockRetireNaLojaClient("ORD123", "OMS");

        Order order = createOrderWithEpcs(Arrays.asList("EPC001"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = createErrorDevolutionResponse("ORD123", "Erro no sistema externo");
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture())).thenReturn(devolutionResponse);

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, request
        );

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Erro ao confirmar devolução no sistema externo"));

        verifyNoInteractions(updateDevolutionService);
        verifyNoInteractions(trueVueService);
    }

    @Test
    public void testExecute_NoSuccessResponse() {
        // Arrange
        mockRetireNaLojaClient("ORD123", "OMS");

        Order order = createOrderWithEpcs(Arrays.asList("EPC001"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = ConfirmDevolutionResponse.builder()
                .ordersSuccess(Collections.emptyList())
                .ordersError(Collections.emptyList())
                .build();
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture())).thenReturn(devolutionResponse);

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, request
        );

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Confirmação de devolução não retornou sucesso"));

        verifyNoInteractions(updateDevolutionService);
        verifyNoInteractions(trueVueService);
    }

    @Test
    public void testExecute_UpdateDevolutionServiceFails() {
        // Arrange
        mockRetireNaLojaClient("ORD123", "OMS");

        Order order = createOrderWithEpcs(Arrays.asList("EPC001"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = createSuccessDevolutionResponse("ORD123");
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture()))
                .thenReturn(devolutionResponse);

        doThrow(new RuntimeException("Erro ao atualizar"))
                .when(updateDevolutionService).execute(eq(devolutionResponse));

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, request
        );

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Erro ao processar devolução"));
        verifyNoInteractions(trueVueService);
    }

    @Test
    public void testExecute_TrueVueServiceFails_DoesNotCauseRollback() {
        // Arrange
        mockRetireNaLojaClient("ORD123", "OMS");

        Order order = createOrderWithEpcs(Arrays.asList("EPC001", "EPC002"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = createSuccessDevolutionResponse("ORD123");
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture()))
                .thenReturn(devolutionResponse);

        when(trueVueService.updateItemLocation(epcsCaptor.capture(), eq("1")))
                .thenThrow(new RuntimeException("Erro de conexão com TrueVUE"));

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, request
        );

        // Assert - operação deve ter sucesso mesmo com TrueVUE falhando
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("ORD123", response.getOrderCode());
        assertTrue(response.getTrueVueResult().contains("Aviso: Erro ao atualizar TrueVUE"));
        assertTrue(response.getTrueVueResult().contains("Erro de conexão com TrueVUE"));

        List<String> capturedEpcs = epcsCaptor.getValue();
        assertEquals(2, capturedEpcs.size());
        assertTrue(capturedEpcs.contains("EPC001"));
        assertTrue(capturedEpcs.contains("EPC002"));

        verify(orderRepository, times(1)).findByCode(eq("ORD123"));
        // ✅ Todos os argumentos usando eq()
        verify(confirmDevolutionFromOmsRetireService, times(1))
                .execute(eq(company), eq(orderRequestCaptor.getValue()));
        verify(updateDevolutionService, times(1)).execute(eq(devolutionResponse));
        verify(trueVueService, times(1)).updateItemLocation(eq(capturedEpcs), eq("1"));
    }

    @Test
    public void testExecute_ExtractEpcsFiltersNullAndEmpty() {
        mockRetireNaLojaClient("ORD123", "OMS");

        Order order = createOrderWithEpcs(Arrays.asList("EPC001", null, "", "  ", "EPC002"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = createSuccessDevolutionResponse("ORD123");
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture()))
                .thenReturn(devolutionResponse);

        when(trueVueService.updateItemLocation(epcsCaptor.capture(), eq("1"))).thenReturn("TrueVUE OK");

        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, request
        );

        assertNotNull(response);
        assertTrue(response.isSuccess());

        List<String> capturedEpcs = epcsCaptor.getValue();
        assertEquals(2, capturedEpcs.size());
        assertEquals("EPC001", capturedEpcs.get(0));
        assertEquals("EPC002", capturedEpcs.get(1));

        verify(trueVueService, times(1)).updateItemLocation(capturedEpcs, "1");
    }

    @Test
    public void testExecute_UnexpectedException() {
        when(retireNaLojaClient.getOrderByCode("ORD123"))
                .thenThrow(new RuntimeException("Conexão com banco perdida"));

        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, request
        );

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Erro ao processar devolução"));
    }

    @Test
    public void testExecute_FetchSourceFromRetire_Success() {
        // Arrange - request sem source
        ConfirmDevolutionOrderRequest requestWithoutSource = ConfirmDevolutionOrderRequest.builder()
                .orderCode("ORD123")
                .source(null)
                .build();

        OrderDevolutionRetireResponse retireResponse = OrderDevolutionRetireResponse.builder()
                .numeroPedido("ORD123")
                .origemPedido("OMS")
                .build();
        when(retireNaLojaClient.getOrderByCode("ORD123")).thenReturn(retireResponse);

        Order order = createOrderWithEpcs(Arrays.asList("EPC001"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = createSuccessDevolutionResponse("ORD123");
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture()))
                .thenReturn(devolutionResponse);

        when(trueVueService.updateItemLocation(epcsCaptor.capture(), eq("1")))
                .thenReturn("TrueVUE atualizado");

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, requestWithoutSource
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("OMS", response.getSource());

        verify(retireNaLojaClient, times(1)).getOrderByCode("ORD123");
    }

    @Test
    public void testExecute_FetchSourceFromRetire_MapToRetire() {
        // Arrange - request sem source
        ConfirmDevolutionOrderRequest requestWithoutSource = ConfirmDevolutionOrderRequest.builder()
                .orderCode("ORD123")
                .source("")
                .build();

        OrderDevolutionRetireResponse retireResponse = OrderDevolutionRetireResponse.builder()
                .numeroPedido("ORD123")
                .origemPedido("INTELIPOST")
                .build();
        when(retireNaLojaClient.getOrderByCode("ORD123")).thenReturn(retireResponse);

        Order order = createOrderWithEpcs(Arrays.asList("EPC001"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = createSuccessDevolutionResponse("ORD123");
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture()))
                .thenReturn(devolutionResponse);

        when(trueVueService.updateItemLocation(epcsCaptor.capture(), eq("1")))
                .thenReturn("TrueVUE atualizado");

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, requestWithoutSource
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("RETIRE", response.getSource());

        verify(retireNaLojaClient, times(1)).getOrderByCode("ORD123");
    }

    @Test
    public void testExecute_FetchSourceFromRetire_NotFound() {
        // Arrange - request sem source
        ConfirmDevolutionOrderRequest requestWithoutSource = ConfirmDevolutionOrderRequest.builder()
                .orderCode("ORD123")
                .source(null)
                .build();

        when(retireNaLojaClient.getOrderByCode("ORD123"))
                .thenThrow(FeignException.NotFound.class);

        Order order = createOrderWithEpcs(Arrays.asList("EPC001"));
        when(orderRepository.findByCode("ORD123")).thenReturn(Optional.of(order));

        ConfirmDevolutionResponse devolutionResponse = createSuccessDevolutionResponse("ORD123");
        when(confirmDevolutionFromOmsRetireService.execute(eq(company), orderRequestCaptor.capture()))
                .thenReturn(devolutionResponse);

        when(trueVueService.updateItemLocation(epcsCaptor.capture(), eq("1")))
                .thenReturn("TrueVUE atualizado");

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, requestWithoutSource
        );

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("OMS", response.getSource());

        verify(retireNaLojaClient, times(1)).getOrderByCode("ORD123");
    }

    @Test
    public void testExecute_FetchSourceFromRetire_Error() {
        // Arrange - request sem source
        ConfirmDevolutionOrderRequest requestWithoutSource = ConfirmDevolutionOrderRequest.builder()
                .orderCode("ORD123")
                .source(null)
                .build();

        when(retireNaLojaClient.getOrderByCode("ORD123"))
                .thenThrow(new RuntimeException("Timeout ao conectar"));

        // Act
        ConfirmDevolutionOrderResponse response = confirmDevolutionOrderService.execute(
                collaboratorUid, storeCode, locale, company, requestWithoutSource
        );

        // Assert - erro genérico no Retire causa falha na operação
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("ORD123", response.getOrderCode());
        assertTrue(response.getMessage().contains("Erro ao processar devolução"));

        verify(retireNaLojaClient, times(1)).getOrderByCode("ORD123");
        // Como falhou antes, estes services não devem ser chamados
        verifyNoInteractions(orderRepository);
        verifyNoInteractions(confirmDevolutionFromOmsRetireService);
        verifyNoInteractions(updateDevolutionService);
        verifyNoInteractions(trueVueService);
    }

    // Helper methods

    private Order createOrderWithEpcs(List<String> epcs) {
        Order order = new Order();
        order.setCode("ORD123");

        Item item = new Item();
        item.setItemPartials(epcs.stream()
                .map(epc -> {
                    ItemPartial partial = new ItemPartial();
                    partial.setEpc(epc);
                    return partial;
                })
                .collect(java.util.stream.Collectors.toList()));

        order.setItems(Arrays.asList(item));
        return order;
    }

    private ConfirmDevolutionResponse createSuccessDevolutionResponse(String orderCode) {
        ConfirmDevolutionResponse.Order successOrder = ConfirmDevolutionResponse.Order.builder()
                .orderCode(orderCode)
                .source("OMS")
                .notFound(false)
                .build();

        return ConfirmDevolutionResponse.builder()
                .ordersSuccess(Arrays.asList(successOrder))
                .ordersError(Collections.emptyList())
                .build();
    }

    private ConfirmDevolutionResponse createErrorDevolutionResponse(String orderCode, String errorMessage) {
        ConfirmDevolutionResponse.Order errorOrder = ConfirmDevolutionResponse.Order.builder()
                .orderCode(orderCode)
                .source("OMS")
                .notFound(false)
                .build();

        return ConfirmDevolutionResponse.builder()
                .ordersSuccess(Collections.emptyList())
                .ordersError(Arrays.asList(errorOrder))
                .build();
    }
}