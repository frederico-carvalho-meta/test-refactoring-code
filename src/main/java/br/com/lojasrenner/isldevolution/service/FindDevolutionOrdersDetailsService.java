package br.com.lojasrenner.isldevolution.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.entity.Store;
import br.com.lojasrenner.isldevolution.enumerate.Message;
import br.com.lojasrenner.isldevolution.exception.ServerErrorException;
import br.com.lojasrenner.isldevolution.repository.OrderRepository;
import br.com.lojasrenner.isldevolution.repository.StoreRepository;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;

@Service
public class FindDevolutionOrdersDetailsService {

    public static final String OMS = "OMS";
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private MessageService messageService;

    @Autowired
    private BuildDevolutionOrdersDetailsService buildDevolutionOrdersDetailsService;

    public List<FindDevolutionOrdersResponse> execute(Long storeCode, String company,
                                                      final List<FindDevolutionOrdersResponse> sourceOrders) {

        Store store = findStore(storeCode, company);

        List<Order> dataBaseDevolutionOrders = findOrders(sourceOrders, store);

        return buildDevolutionOrdersDetailsService.execute(sourceOrders, dataBaseDevolutionOrders, store);
    }

    private Store findStore(final Long storeCode, final String company) {
        return storeRepository.findOneByCode(storeCode.toString())
            .orElseThrow(() -> new ServerErrorException(
                messageService.get(Message.STORE_NOT_FOUND, storeCode, company)));
    }

    private List<Order> findOrders(final List<FindDevolutionOrdersResponse> sourceDevolutionOrders, final Store store) {
        final List<String> orderCodes = sourceDevolutionOrders.stream()
            .filter(sourceOrder -> OMS.equals(sourceOrder.getSource()))
            .map(FindDevolutionOrdersResponse::getCode)
            .collect(Collectors.toList());

        return orderCodes.isEmpty() ? new ArrayList<>()
            : orderRepository.findOrdersByStoreAndCodesIn(store, orderCodes);
    }
}