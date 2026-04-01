package br.com.lojasrenner.isldevolution.request;

import java.util.List;
import java.util.stream.Collectors;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@ToString
@Builder
@Getter
public class ConfirmDevolutionRetireRequest {

    private List<Pedido> pedidos;

    public static ConfirmDevolutionRetireRequest fromRetire(List<ConfirmDevolutionOrderRequest> request) {
        final List<Pedido> orders = request.stream().filter(order -> !order.getSource().equals("OMS"))
            .map(confirmDevolutionRequest -> Pedido.from(confirmDevolutionRequest)).collect(Collectors.toList());

        return ConfirmDevolutionRetireRequest.builder().pedidos(orders).build();
    }

    @ToString(of = "numeroPedido")
    @Builder
    @Getter
    public static class Pedido {

        private String numeroPedido;
        private String origemPedido;
        private boolean notFound;

        public static ConfirmDevolutionRetireRequest.Pedido from(ConfirmDevolutionOrderRequest request) {
            return Pedido.builder()
                .numeroPedido(request.getOrderCode())
                .origemPedido(request.getSource())
                .notFound(request.isNotFound()).build();
        }
    }
}