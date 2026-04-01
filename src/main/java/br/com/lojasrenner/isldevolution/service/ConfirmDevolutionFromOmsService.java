package br.com.lojasrenner.isldevolution.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import br.com.lojasrenner.isldevolution.facade.OMSAdapterClient;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ConfirmDevolutionFromOmsService {
    
	@Autowired
    private OMSAdapterClient omsAdapterClient;

    public ConfirmDevolutionResponse execute(
    		String applicationName,
            String company,
            List<ConfirmDevolutionOrderRequest> request) {

        final List<ConfirmDevolutionOrderRequest> ordersOms = getOmsOrders(request);

        if (CollectionUtils.isEmpty(ordersOms)) {
            return ConfirmDevolutionResponse.empty();
        }

        try {

            log.debug("Confirmando devolução das ordens: {}.", ordersOms);

            final ConfirmDevolutionResponse confirmDevolutionOmsResponse = omsAdapterClient
                .confirmDevolution(applicationName, company, ordersOms);

            log.info("Devolução confirmada para as ordens: {}.", ordersOms);

            return confirmDevolutionOmsResponse;

        } catch (FeignException ex) {

            log.error("Erro ao confirmar devolução das ordens: {}.", ordersOms, ex);
            return ConfirmDevolutionResponse.error(ordersOms);
        }
    }

    private List<ConfirmDevolutionOrderRequest> getOmsOrders(List<ConfirmDevolutionOrderRequest> request) {
        return request.stream().filter(order -> order.getSource().equals("OMS")).collect(Collectors.toList());
    }
}