package br.com.lojasrenner.isldevolution.service;

import static java.util.stream.Collectors.toList;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;
import br.com.lojasrenner.isldevolution.repository.OrderRepository;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;

@Service
public class UpdateDevolutionService {

    @Autowired
    private OrderRepository orderRepository;

    @Transactional
    public void execute(ConfirmDevolutionResponse ordersResponse) {

        final List<ConfirmDevolutionResponse.Order> ordersOms = ordersResponse.getOrdersSuccess().stream()
            .filter(order -> order.getSource().equals("OMS")).collect(toList());

        ordersOms.forEach(order ->
            orderRepository.findByCode(order.getOrderCode())
                .ifPresent(orderResponse -> {
                    orderResponse.setStatus(order.isNotFound() ? OrderStatus.RETURNED_NOT_FOUND : OrderStatus.RETURNED_FOUND);
                    orderRepository.save(orderResponse);
                })
        );
    }
}