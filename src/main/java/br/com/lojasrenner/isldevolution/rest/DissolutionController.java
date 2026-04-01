package br.com.lojasrenner.isldevolution.rest;

import br.com.lojasrenner.isldevolution.entity.DissolutionLog;
import br.com.lojasrenner.isldevolution.repository.DissolutionLogRepository;
import br.com.lojasrenner.isldevolution.request.DissolutionManualRequest;
import br.com.lojasrenner.isldevolution.response.DissolutionManualResponse;
import br.com.lojasrenner.isldevolution.response.DissolutionResponse;
import br.com.lojasrenner.isldevolution.service.DissolutionFlowService;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.util.List;

@RestController
@RequestMapping(value = "/order/dissolution", produces = MediaType.APPLICATION_JSON_VALUE)
@Api(description = "Fluxo Automático de Desfazimento de Pedidos")
@AllArgsConstructor
@Slf4j
public class DissolutionController {

    @Autowired
    private DissolutionFlowService dissolutionFlowService;

    @Autowired
    private DissolutionLogRepository dissolutionLogRepository;

    @PostMapping("/process-expired")
    @ApiOperation(value = "Processar pedidos expirados (RETIRE > 10 dias)")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Processamento concluído com sucesso"),
            @ApiResponse(code = 500, message = "Erro no processamento")
    })
    public ResponseEntity<DissolutionResponse> processExpiredRetireOrders(
            @RequestHeader("applicationName") String applicationName) {

        log.info("MANUAL TRIGGER: Processamento de pedidos expirados");

        try {
            dissolutionFlowService.processExpiredRetireOrders();

            return ResponseEntity.ok(DissolutionResponse.builder()
                    .success(true)
                    .message("Processamento de pedidos expirados concluído com sucesso")
                    .timestamp(ZonedDateTime.now())
                    .build());

        } catch (Exception e) {
            log.error("Erro no processamento de pedidos expirados: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(DissolutionResponse.builder()
                            .success(false)
                            .message("Erro: " + e.getMessage())
                            .timestamp(ZonedDateTime.now())
                            .build());
        }
    }

    @PostMapping("/process-delivery-failure")
    @ApiOperation(value = "Processar pedidos com falha na entrega")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Processamento concluído"),
            @ApiResponse(code = 500, message = "Erro no processamento")
    })
    public ResponseEntity<DissolutionResponse> processDeliveryFailureOrders(
            @RequestHeader("applicationName") String applicationName) {

        log.info("MANUAL TRIGGER: Processamento de falhas na entrega");

        try {
            dissolutionFlowService.processDeliveryFailureOrders();

            return ResponseEntity.ok(DissolutionResponse.builder()
                    .success(true)
                    .message("Processamento de falhas na entrega concluído com sucesso")
                    .timestamp(ZonedDateTime.now())
                    .build());

        } catch (Exception e) {
            log.error("Erro no processamento de falhas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(DissolutionResponse.builder()
                            .success(false)
                            .message("Erro: " + e.getMessage())
                            .timestamp(ZonedDateTime.now())
                            .build());
        }
    }

    @PostMapping("/process-losses-queue")
    @ApiOperation(value = "Mover pedidos para fila de perdas (após 90 dias)")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Movimentação concluída"),
            @ApiResponse(code = 500, message = "Erro na movimentação")
    })
    public ResponseEntity<DissolutionResponse> processMovementToLossesQueue(
            @RequestHeader("applicationName") String applicationName) {

        log.info("MANUAL TRIGGER: Movimentação para fila de perdas");

        try {
            dissolutionFlowService.processMovementToLossesQueue();

            return ResponseEntity.ok(DissolutionResponse.builder()
                    .success(true)
                    .message("Movimentação para fila de perdas concluída com sucesso")
                    .timestamp(ZonedDateTime.now())
                    .build());

        } catch (Exception e) {
            log.error("Erro na movimentação para perdas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(DissolutionResponse.builder()
                            .success(false)
                            .message("Erro: " + e.getMessage())
                            .timestamp(ZonedDateTime.now())
                            .build());
        }
    }

    @GetMapping("/logs")
    @ApiOperation(value = "Obter histórico de desfazimentos (auditoria)")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Logs retornados com sucesso")
    })
    public ResponseEntity<List<DissolutionLog>> getDissolutionLogs(
            @ApiParam("Filtrar por código do pedido")
            @RequestParam(required = false) String orderCode,
            @ApiParam("Filtrar por tipo de ação")
            @RequestParam(required = false) String actionType) {

        try {
            List<DissolutionLog> logs;

            if (orderCode != null && !orderCode.isEmpty()) {
                logs = dissolutionLogRepository.findByOrderCode(orderCode);
            } else if (actionType != null && !actionType.isEmpty()) {
                logs = dissolutionLogRepository.findByActionType(actionType);
            } else {
                logs = dissolutionLogRepository.findAll();
            }

            return ResponseEntity.ok(logs);

        } catch (Exception e) {
            log.error("Erro ao obter logs: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/manual-dissolution")
    @ApiOperation(value = "Desfazer pedido manualmente via API")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Desfazimento executado com sucesso"),
            @ApiResponse(code = 400, message = "Dados inválidos"),
            @ApiResponse(code = 404, message = "Pedido não encontrado"),
            @ApiResponse(code = 500, message = "Erro no desfazimento")
    })
    public ResponseEntity<DissolutionManualResponse> manualDissolution(
            @RequestHeader("applicationName") String applicationName,
            @RequestHeader("collaboratorMatricula") String collaboratorMatricula,
            @RequestBody DissolutionManualRequest request) {

        log.info("MANUAL DISSOLUTION: Pedido {} solicitado por {}",
                request.getOrderCode(), collaboratorMatricula);

        try {
            DissolutionFlowService.DissolutionManualResult result =
                    dissolutionFlowService.processManualDissolution(
                            request.getOrderId(),
                            request.getOrderCode(),
                            request.getReason(),
                            collaboratorMatricula);

            return ResponseEntity.ok(DissolutionManualResponse.builder()
                    .success(result.getSuccess())
                    .message("Pedido desfeito com sucesso")
                    .orderCode(request.getOrderCode())
                    .vtCode(result.getStoreCredit())
                    .rmaCode(result.getRmaCode())
                    .timestamp(ZonedDateTime.now())
                    .build());

        } catch (Exception e) {
            log.error("Erro no desfazimento manual: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(DissolutionManualResponse.builder()
                            .success(false)
                            .message("Erro: " + e.getMessage())
                            .orderCode(request.getOrderCode())
                            .timestamp(ZonedDateTime.now())
                            .build());
        }
    }
}





