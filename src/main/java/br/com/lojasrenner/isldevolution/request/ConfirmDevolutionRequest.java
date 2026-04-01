package br.com.lojasrenner.isldevolution.request;

import java.util.List;
import java.util.stream.Collectors;

import br.com.lojasrenner.isldevolution.entity.Order;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ConfirmDevolutionRequest {

    private String orderCode;
    private String source;
    private boolean notFound;

    public static ConfirmDevolutionRequest from(Order order) {
        return ConfirmDevolutionRequest.builder()
            .orderCode(order.getCode())
            .source("OMS").build();
    }

    public static List<ConfirmDevolutionRequest> from(List<Order> orders) {
        return orders.stream().map(order -> ConfirmDevolutionRequest.from(order)).collect(Collectors.toList());
    }
}