package br.com.lojasrenner.isldevolution.service;

import br.com.lojasrenner.isldevolution.facade.StoreCreditClient;
import br.com.lojasrenner.isldevolution.request.StoreCreditOrderRequest;
import br.com.lojasrenner.isldevolution.response.StoreCreditOrderResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do StoreCreditService")
public class StoreCreditServiceTest {

    @Mock
    private StoreCreditClient storeCreditClient;

    @InjectMocks
    private StoreCreditService storeCreditService;

    @Test
    @DisplayName("Deve usar applicationName do @Value, não hardcoded")
    void testUsesConfiguredApplicationName() {
        ReflectionTestUtils.setField(storeCreditService, "applicationName", "APP");

        StoreCreditOrderRequest request = StoreCreditOrderRequest.builder()
                .orderCode("ORD-001")
                .build();

        StoreCreditOrderResponse mockResponse = new StoreCreditOrderResponse();
        mockResponse.setSuccess(true);
        mockResponse.setStoreCredit("VT-TEST");

        doReturn(mockResponse)
                .when(storeCreditClient)
                .createStoreCode(any(), any(), any(), any(), any(), any());

        String vtCode = storeCreditService.generateStoreCredit(request);

        assertEquals("VT-TEST", vtCode);

        verify(storeCreditClient).createStoreCode(
                eq("APP"), anyString(), anyString(), anyString(), any(), any());
    }

    @Test
    @DisplayName("Deve retornar true quando VT já existe para o pedido")
    void testStoreCreditExistsReturnsTrue() {
        ReflectionTestUtils.setField(storeCreditService, "applicationName", "APP");

        StoreCreditOrderResponse mockResponse = new StoreCreditOrderResponse();
        mockResponse.setSuccess(true);

        doReturn(mockResponse)
                .when(storeCreditClient)
                .checkStoreCreditExists(any(), any(), anyLong());

        boolean exists = storeCreditService.storeCreditExists(1L, null);

        assertTrue(exists);
    }

    @Test
    @DisplayName("Deve retornar false quando verificação de VT falha (exception)")
    void testStoreCreditExistsReturnsFalseOnException() {
        ReflectionTestUtils.setField(storeCreditService, "applicationName", "APP");

        when(storeCreditClient.checkStoreCreditExists(anyString(), anyString(), anyLong()))
                .thenThrow(new RuntimeException("Connection refused"));

        boolean exists = storeCreditService.storeCreditExists(1L, null);

        assertFalse(exists);
    }
}