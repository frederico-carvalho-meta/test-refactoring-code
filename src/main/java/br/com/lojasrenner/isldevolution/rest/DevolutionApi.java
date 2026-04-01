package br.com.lojasrenner.isldevolution.rest;

import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@Api("ISL - Devolução")
public interface DevolutionApi {

    @ApiOperation(value = "Buscar ordens para devolução")
    @ApiResponses({
	        @ApiResponse(code = 200, message = "OK"),
	        @ApiResponse(code = 400, message = "Validação de contrato"),
	        @ApiResponse(code = 404, message = "Ordens não encontradas"),
	        @ApiResponse(code = 500, message = "Erro inesperado")})
    List<FindDevolutionOrdersResponse> findOrdersToGiveBack(
    		@RequestHeader String collaboratorUid,
            @RequestHeader Long storeCode,
            @RequestHeader String company,
            @RequestHeader String locale,
            @RequestParam(required = false) Integer page,
	        @RequestParam(required = false) Integer size);

	@ApiOperation(value = "Confirmar devolução", notes = "")
	@ApiResponses({ @ApiResponse(code = 200, message = "OK"),
			@ApiResponse(code = 400, message = "Validação de contrato"),
			@ApiResponse(code = 404, message = "Ordens não encontradas"),
			@ApiResponse(code = 500, message = "Erro inesperado") })
	ConfirmDevolutionResponse confirmDevolution(
			@RequestHeader String collaboratorUid, 
			@RequestHeader Long storeCode,
			@RequestHeader String locale, 
			@RequestHeader String company,
			@RequestBody List<ConfirmDevolutionRequest> request);

}