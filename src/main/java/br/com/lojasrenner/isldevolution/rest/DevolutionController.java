package br.com.lojasrenner.isldevolution.rest;

import java.util.List;

import br.com.lojasrenner.isldevolution.response.FindDevolutionOrderDetailResponse;
import br.com.lojasrenner.isldevolution.service.FindDevolutionOrderDetailByCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRequest;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionOrderResponse;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;
import br.com.lojasrenner.isldevolution.service.ConfirmDevolutionService;
import br.com.lojasrenner.isldevolution.service.ConfirmDevolutionOrderService;
import br.com.lojasrenner.isldevolution.service.FindDevolutionService;

@RestController
@PreAuthorize("#oauth2.hasScope('order')")
@RequestMapping(value = "/devolution", produces = MediaType.APPLICATION_JSON_VALUE)
public class DevolutionController implements DevolutionApi {

    @Autowired
    private FindDevolutionService findOrdersDevolutionService;

    @Autowired
    private ConfirmDevolutionService confirmDevolutionService;

    @Autowired
    private ConfirmDevolutionOrderService confirmDevolutionOrderService;

    @Autowired
    private FindDevolutionOrderDetailByCodeService findDevolutionOrderDetailByCodeService;
    
    @Override
    @GetMapping
    public List<FindDevolutionOrdersResponse> findOrdersToGiveBack(
    		@RequestHeader String collaboratorUid,
			@RequestHeader Long storeCode,
			@RequestHeader String company,
			@RequestHeader("Accept-Language") String locale,
			@RequestParam(required = false) Integer page,
	        @RequestParam(required = false) Integer size) {

        return findOrdersDevolutionService.execute(collaboratorUid, storeCode, company, locale, page, size);
    }
    
    @GetMapping("/{orderCode}")
    public FindDevolutionOrderDetailResponse findOrderDetailByCode(
            @PathVariable String orderCode,
            @RequestHeader Long storeCode) {
        return findDevolutionOrderDetailByCodeService.execute(orderCode, storeCode);
    }

    @PostMapping
    public ConfirmDevolutionResponse confirmDevolution(
    		@RequestHeader String collaboratorUid,
			@RequestHeader Long storeCode,
			@RequestHeader("Accept-Language") String locale,
			@RequestHeader String company,
			@RequestBody List<ConfirmDevolutionRequest> request) {

        return confirmDevolutionService.execute(collaboratorUid, storeCode, locale, company, request);
    }

    @PostMapping("/order")
    public ConfirmDevolutionOrderResponse confirmDevolutionOrder(
            @RequestHeader String collaboratorUid,
            @RequestHeader Long storeCode,
            @RequestHeader("Accept-Language") String locale,
            @RequestHeader String company,
            @RequestBody ConfirmDevolutionOrderRequest request) {

        return confirmDevolutionOrderService.execute(collaboratorUid, storeCode, locale, company, request);
    }
}