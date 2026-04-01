package br.com.lojasrenner.isldevolution.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.lojasrenner.isldevolution.facade.OMSAdapterClient;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FindDevolutionFromOmsService {

    @Autowired
    private OMSAdapterClient omsAdapterClient;

    public List<FindDevolutionOrdersResponse> execute(String applicationName,
    		String company, Long storeCode, String collaboratorUid, String locale, Integer page, Integer size) {
        try {
            log.debug("Buscando ordens para devolução para loja: {} no OMS ADAPTER", storeCode);

            List<FindDevolutionOrdersResponse> ordersDevolutionResponse = omsAdapterClient
            		.getDevolutionOrders(applicationName, company, storeCode, collaboratorUid, locale, page, size);

            log.info("Retornadas ordens para devolução do OMS ADAPTER para loja: {}. Ordens - {}",
                storeCode, ordersDevolutionResponse);

            return ordersDevolutionResponse;

        } catch (FeignException ex) {
            log.error("Erro ao buscar ordens para devolução para a loja: {}", storeCode, ex);
            return new ArrayList<>();
        }
    }
}