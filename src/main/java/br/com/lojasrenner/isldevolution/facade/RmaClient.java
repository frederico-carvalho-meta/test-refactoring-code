package br.com.lojasrenner.isldevolution.facade;

import br.com.lojasrenner.isldevolution.request.RmaClientRequest;
import br.com.lojasrenner.isldevolution.response.RmaOrderResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@ConditionalOnProperty(value = "app.feignclient.enable", havingValue = "true", matchIfMissing = true)
@FeignClient(url = "${client.rma.service-uri}", name = "rma-client")
public interface RmaClient {

    String USER = "ISL-USER";
    String NAME_OF_CREATE_RMA_METHOD = "createRMA";
    String NAME_OF_CHECK_RMA_METHOD = "checkRMAExists";

    /**
     * Cria uma nova RMA (Autorização de Devolução)
     * POST /api/companies/{companyId}/rma
     */
    @PostMapping("${client.rma.base-context}/companies/{companyId}/rma")
    RmaOrderResponse createRMA(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @RequestHeader("X-Current-Date") String currentDate,
            @RequestHeader("X-Locale") String locale,
            @PathVariable("companyId") String companyId,
            @RequestBody RmaClientRequest request);

    /**
     * Verifica se RMA já existe para um pedido
     * GET /api/companies/{companyId}/rma/check/{orderId}
     */
    @GetMapping("${client.rma.base-context}/companies/{companyId}/rma/check/{orderId}")
    RmaOrderResponse checkRMAExists(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("orderId") Long orderId);

    /**
     * Obtém RMA existente pelo ID do pedido
     * GET /api/companies/{companyId}/rma/by-order/{orderId}
     */
    @GetMapping("${client.rma.base-context}/companies/{companyId}/rma/by-order/{orderId}")
    RmaOrderResponse getRMAByOrderId(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("orderId") Long orderId);

    /**
     * Obtém RMA pelo código
     * GET /api/companies/{companyId}/rma/{rmaCode}
     */
    @GetMapping("${client.rma.base-context}/companies/{companyId}/rma/{rmaCode}")
    RmaOrderResponse getRMAByCode(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("rmaCode") String rmaCode);

    /**
     * Aprova uma RMA manualmente
     * PUT /api/companies/{companyId}/rma/{rmaCode}/approve
     */
    @PutMapping("${client.rma.base-context}/companies/{companyId}/rma/{rmaCode}/approve")
    RmaOrderResponse approveRMA(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @PathVariable("rmaCode") String rmaCode);

    /**
     * Rejeita uma RMA
     * PUT /api/companies/{companyId}/rma/{rmaCode}/reject
     */
    @PutMapping("${client.rma.base-context}/companies/{companyId}/rma/{rmaCode}/reject")
    RmaOrderResponse rejectRMA(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @PathVariable("rmaCode") String rmaCode,
            @RequestParam("reason") String reason);

    /**
     * Atualiza status da RMA
     * PUT /api/companies/{companyId}/rma/{rmaCode}/status
     */
    @PutMapping("${client.rma.base-context}/companies/{companyId}/rma/{rmaCode}/status")
    RmaOrderResponse updateRMAStatus(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @PathVariable("companyId") String companyId,
            @PathVariable("rmaCode") String rmaCode,
            @RequestParam("status") String status);

    /**
     * Lista RMAs por período
     * GET /api/companies/{companyId}/rma/list
     */
    @GetMapping("${client.rma.base-context}/companies/{companyId}/rma/list")
    List<RmaOrderResponse> listRMAs(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size);

    /**
     * Valida integração de RMA ao estoque
     * POST /api/companies/{companyId}/rma/{rmaCode}/validate-stock
     */
    @PostMapping("${client.rma.base-context}/companies/{companyId}/rma/{rmaCode}/validate-stock")
    RmaOrderResponse validateStockIntegration(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("rmaCode") String rmaCode);

    /**
     * Gera relatório de RMA
     * GET /api/companies/{companyId}/rma/report
     */
    @GetMapping("${client.rma.base-context}/companies/{companyId}/rma/report")
    String getRMAReport(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @RequestParam(value = "format", defaultValue = "PDF") String format,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate);
}
