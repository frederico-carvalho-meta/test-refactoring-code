package br.com.lojasrenner.isldevolution.service;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.OAuth2ClientContext;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import br.com.lojasrenner.isldevolution.facade.RetireNaLojaClient;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRetireRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionRetireResponse;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ConfirmDevolutionFromRetireService {

    @Autowired
    private RetireNaLojaClient retireNaLojaClient;

    @Autowired
    private OAuth2ClientContext context;

    public ConfirmDevolutionResponse execute(List<ConfirmDevolutionOrderRequest> request) {


        ConfirmDevolutionRetireRequest requestRetire = ConfirmDevolutionRetireRequest.fromRetire(request);

        if (CollectionUtils.isEmpty(requestRetire.getPedidos())) {
            return ConfirmDevolutionResponse.empty();
        }

        try {

            final String storeCode = request.get(0).getStoreCode().toString();
            final String locale = request.get(0).getLocale();

            log.debug("Confirmando devolução das ordens: {} no RETIRE", storeCode);

            final ConfirmDevolutionRetireResponse confirmDevolutionRetireResponse = retireNaLojaClient
                .confirmDevolution(storeCode, locale, requestRetire, getToken());

            final ConfirmDevolutionResponse ordersResponse = ConfirmDevolutionResponse
                .from(confirmDevolutionRetireResponse);

            log.info("Devolução confirmada para as ordens: {} no RETIRE.", confirmDevolutionRetireResponse);

            return ordersResponse;
        } catch (FeignException ex) {
            log.warn("Erro ao confirmar devolução das ordens no Retire.", ex);
            return ConfirmDevolutionResponse.empty();
        }
    }

    private String getToken() {
        if (!Objects.isNull(context) && !Objects.isNull(context.getAccessToken())){
            return context.getAccessToken().getTokenType() + " " + context.getAccessToken().getValue();
        }
        return null;
    }
}