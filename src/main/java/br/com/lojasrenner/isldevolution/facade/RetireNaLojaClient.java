package br.com.lojasrenner.isldevolution.facade;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRetireRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionRetireResponse;
import br.com.lojasrenner.isldevolution.response.DevolutionRetireResponse;
import br.com.lojasrenner.isldevolution.response.DevolutionRetireResponse.OrderDevolutionRetireResponse;

@ConditionalOnProperty(value = "app.feignclient.enable", havingValue = "true", matchIfMissing = true)
@FeignClient(url = "${client.retire-na-loja.service-uri}", name = "retire-na-loja-client")
public interface RetireNaLojaClient {

    @GetMapping("/devolucao")
	DevolutionRetireResponse getOrdersDevolution(
			@RequestHeader("codLoja") Long storeCode,
			@RequestParam("page") Integer page, 
			@RequestParam("size") Integer size);

    @PostMapping("/devolucao")
    ConfirmDevolutionRetireResponse confirmDevolution(
    		@RequestHeader("codLoja") String storeCode,
			@RequestHeader("locale") String locale,
			@RequestBody ConfirmDevolutionRetireRequest request,
			@RequestHeader("Authorization") String token);

    @GetMapping("/devolucao/{numeroPedido}")
    OrderDevolutionRetireResponse getOrderByCode(@PathVariable("numeroPedido") String numeroPedido);
}