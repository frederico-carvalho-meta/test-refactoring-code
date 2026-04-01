package br.com.lojasrenner.isldevolution.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import br.com.lojasrenner.isldevolution.entity.ItemPartial;
import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.facade.RetireNaLojaClient;
import br.com.lojasrenner.isldevolution.repository.OrderRepository;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionOrderResponse;
import br.com.lojasrenner.isldevolution.response.DevolutionRetireResponse.OrderDevolutionRetireResponse;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ConfirmDevolutionOrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ConfirmDevolutionFromOmsRetireService confirmDevolutionFromOmsRetireService;

    @Autowired
    private UpdateDevolutionService updateDevolutionService;

    @Autowired
    private TrueVueService trueVueService;

    @Autowired
    private RetireNaLojaClient retireNaLojaClient;

    @Transactional(rollbackFor = Exception.class)
    public ConfirmDevolutionOrderResponse execute(
            String collaboratorUid,
            Long storeCode,
            String locale,
            String company,
            ConfirmDevolutionOrderRequest request) {

        String orderCode = request.getOrderCode();
        String source = null;

        try {
            log.info("Iniciando confirmação de devolução para order: {} (source: {})", orderCode, source);

            if (source == null || source.trim().isEmpty()) {
                log.info("Source não informado, buscando do microserviço Retire na Loja");
                source = fetchSourceFromRetire(orderCode);
                log.info("Source obtido do Retire na Loja: {}", source);
            }

            Optional<Order> orderOpt = orderRepository.findByCode(orderCode);
            if (!orderOpt.isPresent()) {
                log.warn("Order não encontrada no banco local: {}", orderCode);
                return ConfirmDevolutionOrderResponse.error(
                    orderCode,
                    source,
                    "Order não encontrada no banco local: " + orderCode
                );
            }

            Order order = orderOpt.get();

            List<String> epcs = extractEpcsFromOrder(order);
            log.info("Extraídos {} EPCs da order {}", epcs.size(), orderCode);

            ConfirmDevolutionRequest confirmRequest = ConfirmDevolutionRequest.builder()
                .orderCode(orderCode)
                .source(source)
                .notFound(false)
                .build();

            List<ConfirmDevolutionOrderRequest> ordersRequest = 
                ConfirmDevolutionOrderRequest.from(Arrays.asList(confirmRequest), locale, storeCode, collaboratorUid);

            ConfirmDevolutionResponse devolutionResponse = confirmDevolutionFromOmsRetireService.execute(company, ordersRequest);

            String validationError = validateDevolutionResponse(devolutionResponse, orderCode);
            if (validationError != null) {
                log.error("Erro ao validar resposta de devolução: {}", validationError);
                return ConfirmDevolutionOrderResponse.error(orderCode, source, validationError);
            }

            updateDevolutionService.execute(devolutionResponse);
            log.info("Status de devolução atualizado localmente para order: {}", orderCode);

            String trueVueResult = updateTrueVueLocation(epcs, orderCode, storeCode.toString());

            log.info("Confirmação de devolução concluída com sucesso para order: {}", orderCode);
            return ConfirmDevolutionOrderResponse.success(orderCode, source, trueVueResult);

        } catch (Exception e) {
            log.error("Erro ao processar confirmação de devolução para order {}: {}", orderCode, e.getMessage(), e);
            return ConfirmDevolutionOrderResponse.error(
                orderCode,
                source,
                "Erro ao processar devolução: " + e.getMessage()
            );
        }
    }

     private String validateDevolutionResponse(ConfirmDevolutionResponse response, String orderCode) {
        boolean hasError = !CollectionUtils.isEmpty(response.getOrdersError()) &&
                           response.getOrdersError().stream()
                               .anyMatch(o -> o.getOrderCode().equals(orderCode));

        if (hasError) {
            return "Erro ao confirmar devolução no sistema externo para order: " + orderCode;
        }

        boolean hasSuccess = !CollectionUtils.isEmpty(response.getOrdersSuccess()) &&
                             response.getOrdersSuccess().stream()
                                 .anyMatch(o -> o.getOrderCode().equals(orderCode));

        if (!hasSuccess) {
            return "Confirmação de devolução não retornou sucesso para order: " + orderCode;
        }

        return null;
    }

    private String updateTrueVueLocation(List<String> epcs, String orderCode, String siteCode) {
        if (CollectionUtils.isEmpty(epcs)) {
            log.warn("Nenhum EPC encontrado para a order: {}", orderCode);
            return "Nenhum EPC disponível para atualização";
        }

        try {
            log.info("Enviando {} EPCs para TrueVUE (order: {}, loja: {})", epcs.size(), orderCode, siteCode);
            String result = trueVueService.updateItemLocation(epcs, siteCode);
            log.info("Localização atualizada no TrueVUE com sucesso: {}", result);
            return result;
        } catch (Exception e) {
            log.error("Erro ao atualizar localização no TrueVUE para order {}: {}", orderCode, e.getMessage(), e);
            return "Aviso: Erro ao atualizar TrueVUE: " + e.getMessage();
        }
    }

    private List<String> extractEpcsFromOrder(Order order) {
        if (CollectionUtils.isEmpty(order.getItems())) {
            return Arrays.asList();
        }

        return order.getItems().stream()
            .filter(item -> !CollectionUtils.isEmpty(item.getItemPartials()))
            .flatMap(item -> item.getItemPartials().stream())
            .map(ItemPartial::getEpc)
            .filter(epc -> epc != null && !epc.trim().isEmpty())
            .collect(Collectors.toList());
    }

   private String fetchSourceFromRetire(String orderCode) {
        try {
            OrderDevolutionRetireResponse orderData = retireNaLojaClient.getOrderByCode(orderCode);
            
            String origin = orderData.getOrigemPedido();
            
            if ("OMS".equals(origin) || "OMS_SHIPPING_TO".equals(origin)) {
                return "OMS";
            } else if ("ISL".equals(origin) || "INTELIPOST".equals(origin)) {
                return "RETIRE";
            }
            
            log.warn("Origem desconhecida recebida do Retire na Loja: {}. Usando RETIRE como padrão", origin);
            return "RETIRE";
        } catch (FeignException.NotFound e) {
            log.warn("Pedido {} não encontrado no Retire na Loja. Assumindo origem OMS", orderCode);
            return "OMS";
        } catch (FeignException e) {
            log.error("Erro de comunicação ao buscar pedido {} no Retire na Loja: {}", orderCode, e.getMessage(), e);
            throw new RuntimeException("Não foi possível determinar a origem do pedido devido a erro de comunicação", e);
        } catch (Exception e) {
            log.error("Erro inesperado ao buscar origem do pedido {} no Retire na Loja: {}", orderCode, e.getMessage(), e);
            throw new RuntimeException("Erro ao determinar origem do pedido", e);
        }
    }
}
