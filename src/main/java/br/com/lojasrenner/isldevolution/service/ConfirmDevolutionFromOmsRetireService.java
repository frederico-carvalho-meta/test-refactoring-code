package br.com.lojasrenner.isldevolution.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import br.com.lojasrenner.isldevolution.enumerate.Company;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ConfirmDevolutionFromOmsRetireService {

	@Autowired
	private ConfirmDevolutionFromOmsService confirmDevolutionFromOmsService;

	@Autowired
	private ConfirmDevolutionFromRetireService confirmDevolutionFromRetireService;

	@Value("${client.applicationName}")
	private String applicationName;

	public ConfirmDevolutionResponse execute(String company, List<ConfirmDevolutionOrderRequest> request) {
		if (CollectionUtils.isEmpty(request)) {
			return ConfirmDevolutionResponse.empty();
		}

		try {
			log.debug("Confirmando devolução das ordens: {}.", request);

			final ConfirmDevolutionResponse ordersRetire = confirmDevolutionFromRetireService.execute(request);

			if (!Company.RENNER_UY.getCode().equals(company)) {
				ConfirmDevolutionResponse ordersOms = confirmDevolutionFromOmsService.execute(applicationName,
						company, request);
				return mergeOrders(ordersOms, ordersRetire);
			}

			log.debug("Confirmada devolução das ordens: {}.", request);

			return ordersRetire;
		} catch (Exception e) {
			log.warn("Erro ao confirmar devolução das ordens: {}.", request, e);
			return ConfirmDevolutionResponse.error(request);
		}
	}

	private ConfirmDevolutionResponse mergeOrders(ConfirmDevolutionResponse ordersOms,
			ConfirmDevolutionResponse ordersRetire) {
		ordersRetire.getOrdersSuccess().addAll(0, ordersOms.getOrdersSuccess());
		ordersRetire.getOrdersError().addAll(0, ordersOms.getOrdersError());

		return ordersRetire;
	}
}