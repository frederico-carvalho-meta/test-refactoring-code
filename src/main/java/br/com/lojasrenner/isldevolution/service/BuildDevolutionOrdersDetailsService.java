package br.com.lojasrenner.isldevolution.service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.entity.Store;
import br.com.lojasrenner.isldevolution.enumerate.OrderType;
import br.com.lojasrenner.isldevolution.repository.PartOrderRefoundRepository;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;

import static br.com.lojasrenner.isldevolution.enumerate.OrderStatus.STORE_CREDIT_GENERATED;

@Service
public class BuildDevolutionOrdersDetailsService {

    public static final String OMS = "OMS";

    @Autowired
    private PartOrderRefoundRepository partOrderRefoundRepository;

    public static final String VT_STATUS_GERADO = "VT_GERADO"
            ;
    public static final String VT_STATUS_PENDENTE = "VT_PENDENTE";

    public List<FindDevolutionOrdersResponse> execute(final List<FindDevolutionOrdersResponse> sourceOrders,
                                                      final List<Order> orders, final Store store) {

        final Set<String> externalIdsWithRefound = lookupRefoundExternalIds(sourceOrders);

        return sourceOrders.stream().map(sourceOrder -> {

            buildStore(sourceOrder, store);

            boolean hasRefound = externalIdsWithRefound.contains(sourceOrder.getCode());
            sourceOrder.setGeneratedVoucher(hasRefound);

            sourceOrder.setStoreCreditStatus(String.valueOf(hasRefound ? STORE_CREDIT_GENERATED : STORE_CREDIT_GENERATED));

            if (OMS.equals(sourceOrder.getSource())) {

                findOrder(orders, sourceOrder).ifPresent(order -> {
                    sourceOrder.setTag(order.getTag());
                    buildInvoice(sourceOrder, order);
                });
            }

            validateInvoice(sourceOrder);

            return sourceOrder;
        }).collect(Collectors.toList());
    }

    private Set<String> lookupRefoundExternalIds(final List<FindDevolutionOrdersResponse> sourceOrders) {
        final List<String> orderCodes = sourceOrders.stream()
                .map(FindDevolutionOrdersResponse::getCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (orderCodes.isEmpty()) {
            return Collections.emptySet();
        }

        return new HashSet<>(partOrderRefoundRepository.findExternalIdsWithRefound(orderCodes));
    }

    private static void buildStore(final FindDevolutionOrdersResponse order, Store store) {
        order.setStore(FindDevolutionOrdersResponse.Store.builder()
            .code(store.getCode())
            .name(store.getName())
            .build());
    }

    private Optional<Order> findOrder(final List<Order> orders, final FindDevolutionOrdersResponse sourceOrder) {
        return orders.stream()
            .filter(order -> order.getCode().equals(sourceOrder.getCode()))
            .findFirst();
    }

    private void buildInvoice(final FindDevolutionOrdersResponse sourceOrder, final Order order) {

        if (sourceOrder.getType().equals(OrderType.RESERVE)) {
            sourceOrder.setInvoice(null);
        } else {
            sourceOrder.setInvoice(FindDevolutionOrdersResponse.Invoice.builder()
                .invoiceDate(Objects.nonNull(order.getInvoiceDate()) ? order.getInvoiceDate().toLocalDate() : null)
                .nsu(order.getNsu())
                .pdv(Objects.nonNull(sourceOrder.getInvoice()) ? sourceOrder.getInvoice().getPdv() : null).build());
        }
    }

    private void validateInvoice(FindDevolutionOrdersResponse sourceOrder) {

        final FindDevolutionOrdersResponse.Invoice invoice = sourceOrder.getInvoice();

        if (Objects.nonNull(invoice)) {
            if (Objects.isNull(invoice.getNsu()) ||
                Objects.isNull(invoice.getInvoiceDate()) ||
                StringUtils.isEmpty(invoice.getPdv())) {
                sourceOrder.setInvoice(null);
            }
        } else {
            sourceOrder.setInvoice(null);
        }
    }
}