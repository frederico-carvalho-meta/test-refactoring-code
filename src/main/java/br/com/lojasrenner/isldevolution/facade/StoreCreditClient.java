package br.com.lojasrenner.isldevolution.facade;

import br.com.lojasrenner.isldevolution.request.StoreCreditOrderRequest;
import br.com.lojasrenner.isldevolution.response.StoreCreditOrderResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@ConditionalOnProperty(value = "app.feignclient.enable", havingValue = "true", matchIfMissing = true)
@FeignClient(url = "${client.storecredit.service-uri}", name = "storecredit-client")
public interface StoreCreditClient {

    /**
     * Cria um novo Vale-Troca
     * POST /api/companies/{companyId}/storecredit
     */
    @PostMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit")
    StoreCreditOrderResponse createStoreCode(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @RequestHeader("X-Current-Date") String currentDate,
            @RequestHeader("X-Locale") String locale,
            @PathVariable("companyId") String companyId,
            @RequestBody StoreCreditOrderRequest request);

    /**
     * Verifica se VT já existe para um pedido
     * GET /api/companies/{companyId}/storecredit/check/{orderId}
     */
    @GetMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/check/{orderId}")
    StoreCreditOrderResponse checkStoreCreditExists(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("orderId") Long orderId);

    /**
     * Obtém VT existente pelo ID do pedido
     * GET /api/companies/{companyId}/storecredit/by-order/{orderId}
     */
    @GetMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/by-order/{orderId}")
    StoreCreditOrderResponse getStoreCreditOrderId(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("orderId") Long orderId);

    /**
     * Obtém VT pelo código
     * GET /api/companies/{companyId}/storecredit/{vtCode}
     */
    @GetMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/{storeCode}")
    StoreCreditOrderResponse getStoreCreditByCode(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("storeCredit") String storeCredit);

    /**
     * Aprova um Vale-Troca manualmente
     * PUT /api/companies/{companyId}/storecredit/{vtCode}/approve
     */
    @PutMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/{storeCredit}/approve")
    StoreCreditOrderResponse approveStoreCredit(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @PathVariable("storeCredit") String storeCredit);

    /**
     * Rejeita um Vale-Troca
     * PUT /api/companies/{companyId}/storecredit/{storeCredit}/reject
     */
    @PutMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/{storeCredit}/reject")
    StoreCreditOrderResponse rejectStoreCredit(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @PathVariable("storeCredit") String storeCredit,
            @RequestParam("reason") String reason);

    /**
     * Valida um Vale-Troca
     * POST /api/companies/{companyId}/storecredit/{vtCode}/validate
     */
    @PostMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/{storeCredit}/validate")
    StoreCreditOrderResponse validateStoreCredit(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("storeCredit") String storeCredit);

    /**
     * Atualiza status do Vale-Troca
     * PUT /api/companies/{companyId}/storecredit/{storeCredit}/status
     */
    @PutMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/{vtCode}/status")
    StoreCreditOrderResponse updateStoreCreditStatus(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @PathVariable("companyId") String companyId,
            @PathVariable("storeCredit") String storeCredit,
            @RequestParam("status") String status);

    /**
     * Lista VTs por período
     * GET /api/companies/{companyId}/storecredit/list
     */
    @GetMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/list")
    List<StoreCreditOrderResponse> listStoreCredits(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size);

    /**
     * Cancela um Vale-Troca
     * PUT /api/companies/{companyId}/storecredit/{storeCredit}/cancel
     */
    @PutMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/{storeCredit}/cancel")
    StoreCreditOrderResponse cancelStoreCredit(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @PathVariable("storeCredit") String storeCredit,
            @RequestParam("reason") String reason);

    /**
     * Gera relatório de VT
     * GET /api/companies/{companyId}/storecredit/report
     */
    @GetMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/report")
    String getStoreCreditReport(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-Current-Date") String currentDate,
            @PathVariable("companyId") String companyId,
            @RequestParam(value = "format", defaultValue = "PDF") String format,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate);

    /**
     * Verifica saldo/disponibilidade de VT
     * GET /api/companies/{companyId}/storecredit/{vtCode}/balance
     */
    @GetMapping("${client.storecredit.base-context}/companies/{companyId}/storecredit/{storeCredit}/balance")
    StoreCreditOrderResponse checkStoreCreditBalance(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("storeCredit") String storeCredit);
}
