package br.com.lojasrenner.isldevolution.facade;

import br.com.lojasrenner.isldevolution.request.TrueVueReactivationRequest;
import br.com.lojasrenner.isldevolution.response.TrueVueReactivationResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@ConditionalOnProperty(value = "app.feignclient.enable", havingValue = "true", matchIfMissing = true)
@FeignClient(url = "${client.truevueapi.service-uri}", name = "truevue-client")
public interface TrueVueClient {

    /**
     * Reativa alarme RFID de um produto (via UpdateItemLocationRequest no TrueVUE)
     * Suporta entrada automática (leitor RFID) e manual (digitação do EPC).
     * POST /api/companies/{companyId}/rfid/reactivate
     */
    @PostMapping("/api/companies/{companyId}/rfid/reactivate")
    TrueVueReactivationResponse reactivateAlarm(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @PathVariable("companyId") String companyId,
            @RequestBody TrueVueReactivationRequest request);

    /**
     * Reativa alarmes RFID em lote (todos os EPCs de um pedido)
     * POST /api/companies/{companyId}/rfid/reactivate-batch
     */
    @PostMapping("/api/companies/{companyId}/rfid/reactivate-batch")
    List<TrueVueReactivationResponse> reactivateAlarmBatch(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("X-User") String collaboratorUid,
            @PathVariable("companyId") String companyId,
            @RequestBody List<TrueVueReactivationRequest> requests);

    /**
     * Valida um EPC (formato, existência, associação ao pedido)
     * GET /api/companies/{companyId}/rfid/validate/{epc}
     */
    @GetMapping("/api/companies/{companyId}/rfid/validate/{epc}")
    TrueVueReactivationResponse validateEpc(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("epc") String epc,
            @RequestParam(value = "orderId", required = false) Long orderId);

    /**
     * Consulta status de reativação de todos os itens de um pedido
     * GET /api/companies/{companyId}/rfid/status/{orderId}
     */
    @GetMapping("/api/companies/{companyId}/rfid/status/{orderId}")
    List<TrueVueReactivationResponse> getReactivationStatus(
            @RequestHeader("X-Application-Name") String applicationName,
            @PathVariable("companyId") String companyId,
            @PathVariable("orderId") Long orderId);
}
