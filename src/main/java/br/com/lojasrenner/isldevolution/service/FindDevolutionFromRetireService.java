package br.com.lojasrenner.isldevolution.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.lojasrenner.isldevolution.facade.RetireNaLojaClient;
import br.com.lojasrenner.isldevolution.response.DevolutionRetireResponse;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FindDevolutionFromRetireService {

    @Autowired
    private RetireNaLojaClient retireNaLojaClient;

    public List<FindDevolutionOrdersResponse> execute(Long storeCode, Integer page, Integer size) {
        try {
            log.debug("Buscando ordens para devolução para loja: {} no RETIRE", storeCode);

            final DevolutionRetireResponse ordersDevolution = retireNaLojaClient.getOrdersDevolution(storeCode, page, size);

            final DevolutionRetireResponse devolutionRetireResponse = validateResponse(ordersDevolution);

            log.info("Retornadas ordens para devolução do RETIRE NA LOJA para loja: {}. Ordens - {}", storeCode,
                devolutionRetireResponse.getPedidos());

            return FindDevolutionOrdersResponse.from(devolutionRetireResponse.getPedidos());

        } catch (FeignException ex) {
            log.warn("Erro ao buscar ordens para devolução para loja: {} no RETIRE", storeCode, ex);
            return new ArrayList<>();
        }
    }

    public DevolutionRetireResponse validateResponse(DevolutionRetireResponse ordersDevolution) {
        return Objects.isNull(ordersDevolution.getPedidos()) ? DevolutionRetireResponse.builder()
            .pedidos(new ArrayList<>()).build() : ordersDevolution;
    }
}