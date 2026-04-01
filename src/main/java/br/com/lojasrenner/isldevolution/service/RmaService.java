package br.com.lojasrenner.isldevolution.service;

import br.com.lojasrenner.isldevolution.facade.RmaClient;
import br.com.lojasrenner.isldevolution.request.RmaClientRequest;
import br.com.lojasrenner.isldevolution.request.RmaOrderRequest;
import br.com.lojasrenner.isldevolution.response.RmaOrderResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
@AllArgsConstructor
public class RmaService {

    @Autowired
    private RmaClient rmaClient;

    public String generateRMA(RmaOrderRequest request) {
        log.info("Gerando RMA para pedido: {} | VT: {} | TraceId: {}",
                request.getOrderCode(), request.getStoreCredit(), request.getTraceId());

        if (rmaExists(request.getOrderId())) {
            return getRMAByOrderId(request.getOrderId());
        }

        RmaOrderResponse response = rmaClient.createRMA(
                "ISL-APP", "SYSTEM", LocalDate.now().toString(),
                "pt-BR", "001", buildRmaClientRequest(request));

        return response.getRmaCode();
    }

    public boolean rmaExists(Long orderId) {
        try {
            RmaOrderResponse response = rmaClient.checkRMAExists(
                    "ISL-APP",
                    "001",
                    orderId
            );

            return response != null && response.getSuccess();

        } catch (Exception e) {
            log.warn("Erro ao verificar existência de RMA: {}", e.getMessage());
            return false;
        }
    }

    public String getRMAByOrderId(Long orderId) {
        try {
            RmaOrderResponse response = rmaClient.getRMAByOrderId(
                    "ISL-APP",
                    "001",
                    orderId
            );

            if (response != null && response.getSuccess()) {
                return response.getRmaCode();
            }
            return null;
        } catch (Exception e) {
            log.warn("Erro ao obter RMA do pedido {}: {}", orderId, e.getMessage());
            return null;
        }
    }

    private RmaClientRequest buildRmaClientRequest(RmaOrderRequest request) {
        return RmaClientRequest.builder()
                .orderId(request.getOrderId())
                .orderCode(request.getOrderCode())
                .storeCredit(request.getStoreCredit())
                .customerId(request.getCustomerId())
                .items(request.getItems())
                .reason(request.getReason())
                .autoStockIntegration(request.getAutoStockIntegration())
                .traceId(request.getTraceId())
                .source("DISSOLUTION_FLOW")
                .applicationName("ISL-APP")
                .build();
    }
}