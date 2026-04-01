package br.com.lojasrenner.isldevolution.response;

import static java.lang.Boolean.FALSE;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonFormat;

import br.com.lojasrenner.isldevolution.enumerate.OrderType;
import br.com.lojasrenner.isldevolution.response.DevolutionRetireResponse.OrderDevolutionRetireResponse;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString(of = "code")
public class FindDevolutionOrdersResponse {

    private String code;
    private String number;
    private String tag;
    private OrderType type;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate expirationDate;
    private String source;
    private Store store;
    private Customer customer;
    private Invoice invoice;
    private boolean requireVoucher;
    private boolean generatedVoucher;
    private String storeCreditStatus;

    public static List<FindDevolutionOrdersResponse> from(List<OrderDevolutionRetireResponse> orders) {
        return orders.stream().map(FindDevolutionOrdersResponse::from).collect(Collectors.toList());
    }

    public static FindDevolutionOrdersResponse from(OrderDevolutionRetireResponse order) {
        final LocalDate invoiceDate = Objects.isNull(order.getDataFaturamento()) ? null
            : order.getDataFaturamento().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return FindDevolutionOrdersResponse.builder()
            .code(order.getNumeroPedido())
            .number(order.getNumeroPedido())
            .tag(order.getAgrupadorPedido())
            .expirationDate(order.getDataExpiracao())
            .source(order.getOrigemPedido())
            .requireVoucher(FALSE)
            .store(Store.builder()
                .code(order.getCodigoLoja())
                .name(order.getNomeLoja()).build())
            .customer(Customer.builder()
                .name(order.getNomeCliente())
                .lastName(order.getSobrenomeCliente())
                .identificationDocument(order.getDocumentoCliente()).build())
            .invoice(Invoice.builder()
                .nsu(null != order.getNsu() ? Long.parseLong(order.getNsu()) : null)
                .pdv(order.getPdv())
                .invoiceDate(invoiceDate)
                .build())
            .build();
    }

    @Builder
    @Getter
    public static class Store {

        private String code;
        private String name;

    }

    @Builder
    @Getter
    public static class Customer {

        private String name;
        private String lastName;
        private String identificationDocument;

    }

    @Builder
    @Getter
    @Setter
    public static class Invoice {

        private Long nsu;
        private String pdv;
        @JsonFormat(pattern = "dd/MM/yyyy")
        private LocalDate invoiceDate;

    }
}