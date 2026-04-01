package br.com.lojasrenner.isldevolution.service;

import br.com.lojasrenner.isldevolution.facade.StoreCreditClient;
import br.com.lojasrenner.isldevolution.request.StoreCreditOrderRequest;
import br.com.lojasrenner.isldevolution.response.StoreCreditOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
public class StoreCreditService {

    @Autowired
    private StoreCreditClient storeCreditClient;

    @Value("${client.applicationName}")
    private String applicationName;

    @Value("${client.default-company-id:001}")
    private String defaultCompanyId;

    public String generateStoreCredit(StoreCreditOrderRequest request) {
        log.debug("Gerando VT para pedido: {} | Valor: {} | TraceId: {}",
                request.getOrderCode(), request.getAmount(), request.getTraceId());

        try {
            StoreCreditOrderResponse response = storeCreditClient.createStoreCode(
                    applicationName, "DISSOLUTION_FLOW",
                    LocalDate.now().toString(),
                    "pt-BR",
                    resolveCompanyId(request),
                    request
            );

            if (response == null || !response.getSuccess()) {
                throw new RuntimeException("Falha ao gerar Vale troca: " +
                        (response != null ? response.getErrorMessage() : "Resposta nula"));
            }

            log.info("VT gerado com sucesso: {}", response.getStoreCredit());
            return response.getStoreCredit();

        } catch (Exception e) {
            log.error("Erro ao gerar VT para pedido {}: {}", request.getOrderCode(), e.getMessage());
            throw new RuntimeException("Erro na geração de VT", e);
        }
    }

    public boolean storeCreditExists(Long orderId, String companyId) {
        try {
            StoreCreditOrderResponse response = storeCreditClient.checkStoreCreditExists(
                    applicationName,
                    companyId != null ? companyId : defaultCompanyId,
                    orderId
            );
            return response != null && response.getSuccess();

        } catch (Exception e) {
            log.warn("Erro ao verificar existência de VT: {}", e.getMessage());
            return false;
        }
    }

    private String resolveCompanyId(StoreCreditOrderRequest request) {
        if (request.getCompanyId() != null && !request.getCompanyId().isEmpty()) {
            log.debug("CompanyId resolvido do request: {}", request.getCompanyId());
            return request.getCompanyId();
        }
        log.debug("CompanyId resolvido do default: {}", defaultCompanyId);
        return defaultCompanyId;
    }
}