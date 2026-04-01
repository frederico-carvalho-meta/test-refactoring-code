package br.com.lojasrenner.isldevolution.response;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonFormat;

import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;
import br.com.lojasrenner.isldevolution.enumerate.OrderType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FindDevolutionOrderDetailResponse {

    private String code;
    private String number;
    private OrderType type;
    private OrderStatus status;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate expirationDate;
    private Customer customer;
    private List<ItemDetail> items;
    private String error;
    private boolean generatedVoucher;

    public static FindDevolutionOrderDetailResponse from(Order order, boolean hasRefound) {
        return FindDevolutionOrderDetailResponse.builder()
            .code(order.getCode())
            .number(order.getNumber())
            .type(order.getType())
            .status(order.getStatus())
            .expirationDate(order.getExpirationDate())
            .customer(Customer.builder()
                .name(order.getCustomer().getName())
                .identificationDocument(order.getCustomer().getIdentificationDocument())
                .email(order.getCustomer().getEmail())
                .phone(order.getCustomer().getPhone())
                .build())
        .items(order.getItems().stream().map(item -> ItemDetail.builder()
                .id(item.getId())
                .quantity(item.getQuantity())
                .product(ProductDetail.builder()
                    .sku(item.getProduct().getSku())
                    .color(item.getProduct().getColor())
                    .size(item.getProduct().getSize())
                    .description(item.getProduct().getDescription())
                    .urlImageSmall(item.getProduct().getUrlImageSmall())
                    .images(item.getProduct().getImages())
                    .build())
                .itemPartials(item.getItemPartials() != null
                    ? item.getItemPartials().stream().map(ip -> ItemPartialDetail.builder()
                        .id(ip.getId())
                        .epc(ip.getEpc())
                        .build()).collect(Collectors.toList())
                    : null)
                .build()).collect(Collectors.toList()))
                .generatedVoucher(hasRefound)
            .build();
    }

    public static FindDevolutionOrderDetailResponse error(String orderCode, String errorMessage) {
        return FindDevolutionOrderDetailResponse.builder()
            .code(orderCode)
            .error(errorMessage)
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
        private String identificationDocument;
        private String email;
        private String phone;
    }

    @Builder
    @Getter
    public static class ItemDetail {
        private Long id;
        private Long quantity;
        private ProductDetail product;
        private List<ItemPartialDetail> itemPartials;
    }

    @Builder
    @Getter
    public static class ItemPartialDetail {
        private Long id;
        private String epc;
    }

    @Builder
    @Getter
    public static class ProductDetail {
        private String sku;
        private String color;
        private String size;
        private String description;
        private String urlImageSmall;
        private List<String> images;
    }
}
