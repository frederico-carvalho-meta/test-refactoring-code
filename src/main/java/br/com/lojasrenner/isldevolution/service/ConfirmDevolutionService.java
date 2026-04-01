package br.com.lojasrenner.isldevolution.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import br.com.lojasrenner.isldevolution.validator.ConfirmDevolutionValidator;

@Service
public class ConfirmDevolutionService {
	
	@Autowired
	private ConfirmDevolutionValidator validator;

    @Autowired
    private ConfirmDevolutionFromOmsRetireService confirmDevolutionFromSource;

    @Autowired
    private UpdateDevolutionService updateDevolutionService;

    public ConfirmDevolutionResponse execute(String collaboratorUid, Long storeCode, String locale, String company,
                                             List<ConfirmDevolutionRequest> request) {

        validator.validate(collaboratorUid, storeCode, locale, company, request);

        List<ConfirmDevolutionOrderRequest> ordersRequest = ConfirmDevolutionOrderRequest.from(request, locale, storeCode, collaboratorUid);

        final ConfirmDevolutionResponse ordersResponse = confirmDevolutionFromSource.execute(company, ordersRequest);

        updateDevolutionService.execute(ordersResponse);

        return ordersResponse;
    }


}