package br.com.lojasrenner.isldevolution.facade;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;

@ConditionalOnProperty(value = "app.feignclient.enable", havingValue = "true", matchIfMissing = true)
@FeignClient(url = "${client.oms.service-uri}", name = "oms-client")
public interface OMSAdapterClient {

	@PostMapping("/order/devolution")
    List<FindDevolutionOrdersResponse> getDevolutionOrders(
            @RequestHeader("applicationName") String applicationName,
            @RequestHeader("company") String company,
            @RequestHeader("storeCode") Long storeCode,
            @RequestHeader("collaboratorUid") String collaboratorUid,
            @RequestHeader("locale") String locale,
            @RequestParam("page") Integer page,
	        @RequestParam("size") Integer size);
	
	@PostMapping("/order/devolution/confirm")
	ConfirmDevolutionResponse confirmDevolution(
            @RequestHeader("applicationName") String applicationName,
            @RequestHeader("company") String company,
            @RequestBody List<ConfirmDevolutionOrderRequest> request);
}