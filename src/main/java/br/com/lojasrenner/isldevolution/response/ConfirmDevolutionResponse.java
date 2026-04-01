package br.com.lojasrenner.isldevolution.response;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.response.DevolutionRetireResponse.OrderDevolutionRetireResponse;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ConfirmDevolutionResponse {
    private List<Order> ordersSuccess;
    private List<Order> ordersError;

    public static ConfirmDevolutionResponse empty() {
        return ConfirmDevolutionResponse.builder()
            .ordersError(new ArrayList<>())
            .ordersSuccess(new ArrayList<>()).build();
    }

    public static ConfirmDevolutionResponse error(List<ConfirmDevolutionOrderRequest> request) {

        final List<Order> orders = request.stream().map(order -> Order.builder()
            .orderCode(order.getOrderCode())
            .source(order.getSource()).build()).collect(Collectors.toList());

        return ConfirmDevolutionResponse.builder()
            .ordersError(orders)
            .ordersSuccess(new ArrayList<>()).build();
    }

    @Builder
    @Getter
    public static class Order {
        private String orderCode;
        private String source;
        private boolean notFound;
        
        public static Order from(OrderDevolutionRetireResponse orderRetire) {
            return Order.builder()
                .orderCode(orderRetire.getNumeroPedido())
                .source(orderRetire.getOrigemPedido()).build();
        }
    }

	public static ConfirmDevolutionResponse from(ConfirmDevolutionRetireResponse confirmDevolutionRetireResponse) {
        return ConfirmDevolutionResponse.builder()
            .ordersSuccess(fromRetire(confirmDevolutionRetireResponse.getPedidosSucesso()))
            .ordersError(fromRetire(confirmDevolutionRetireResponse.getPedidosErro())).build();
    }
	
	public static List<Order> fromRetire(List<OrderDevolutionRetireResponse> orders) {
        return orders.stream().map(orderDevolutionRetireResponse ->
        ConfirmDevolutionResponse.Order.from(orderDevolutionRetireResponse)).collect(Collectors.toList());
    }
}