package br.com.lojasrenner.isldevolution.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.enumerate.Message;
import br.com.lojasrenner.isldevolution.repository.OrderRepository;
import br.com.lojasrenner.isldevolution.repository.PartOrderRefoundRepository;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrderDetailResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@Transactional(readOnly = true)
public class FindDevolutionOrderDetailByCodeService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PartOrderRefoundRepository partOrderRefoundRepository;

    @Autowired
    private MessageService messageService;

    public FindDevolutionOrderDetailResponse execute(String orderCode, Long storeCode) {
        try {
            log.debug("Buscando ordem por código: {}, loja: {}", orderCode, storeCode);

            Order order = orderRepository.findByCodeWithItemsAndStore(orderCode, storeCode.toString())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            messageService.get(Message.ORDER_NOT_FOUND_BY_CODE, orderCode)
                    ));

            boolean hasRefound = partOrderRefoundRepository.existsByExternalId(orderCode);
            log.info("Ordem encontrada com código: {}. VT gerado: {}", orderCode, hasRefound);

            return FindDevolutionOrderDetailResponse.from(order, hasRefound);

        } catch (ResponseStatusException ex) {
            log.error("Ordem não encontrada para o código: {}", orderCode);
            return FindDevolutionOrderDetailResponse.error(orderCode, ex.getReason());
        } catch (Exception ex) {
            log.error("Erro ao buscar ordem por código: {}", orderCode, ex);
            return FindDevolutionOrderDetailResponse.error(orderCode,
                messageService.get(Message.UNEXPECTED_FAILURE));
        }
    }
}
