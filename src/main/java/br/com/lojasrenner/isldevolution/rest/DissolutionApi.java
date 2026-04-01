package br.com.lojasrenner.isldevolution.rest;

import br.com.lojasrenner.isldevolution.entity.DissolutionLog;
import br.com.lojasrenner.isldevolution.request.DissolutionManualRequest;
import br.com.lojasrenner.isldevolution.response.DissolutionManualResponse;
import br.com.lojasrenner.isldevolution.response.DissolutionResponse;
import io.swagger.annotations.*;

import java.util.List;

@Api(description = "API de Desfazimento Automático de Pedidos")
public interface DissolutionApi {

    @ApiOperation(value = "Processar pedidos expirados")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Sucesso"),
            @ApiResponse(code = 500, message = "Erro interno")
    })
    DissolutionResponse processExpiredRetireOrders(
            @ApiParam(value = "Nome da aplicação", required = true) String applicationName);

    @ApiOperation(value = "Processar falhas na entrega")
    DissolutionResponse processDeliveryFailureOrders(
            @ApiParam(value = "Nome da aplicação", required = true) String applicationName);

    @ApiOperation(value = "Processar movimentação para perdas")
    DissolutionResponse processMovementToLossesQueue(
            @ApiParam(value = "Nome da aplicação", required = true) String applicationName);

    @ApiOperation(value = "Obter logs de auditoria")
    List<DissolutionLog> getDissolutionLogs(
            @ApiParam(value = "Código do pedido", required = false) String orderCode,
            @ApiParam(value = "Tipo de ação", required = false) String actionType);

    @ApiOperation(value = "Desfazimento manual")
    DissolutionManualResponse manualDissolution(
            @ApiParam(value = "Nome da aplicação", required = true) String applicationName,
            @ApiParam(value = "Matrícula do colaborador", required = true) String collaboratorMatricula,
            @ApiParam(value = "Dados do desfazimento", required = true) DissolutionManualRequest request);
}
