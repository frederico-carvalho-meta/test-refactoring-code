package br.com.lojasrenner.isldevolution.cucumber.funcionalidade;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.com.lojasrenner.isldevolution.cucumber.datatable.OrderDataTable;
import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.entity.Store;
import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;
import br.com.lojasrenner.isldevolution.repository.OrderRepositoryTestHelper;

@Component
public class OrderContexto {

    @Autowired
    private OrderRepositoryTestHelper orderRepository;

    public void cadastrar(List<OrderDataTable> orderDataTableList) {
        orderDataTableList.forEach(orderDataTable -> {
            Order order = gerarOrder(orderDataTable);
            Order orderSalva = orderRepository.saveAndFlush(order);
            orderSalva.setNfeExceptionFlow(order.getNfeExceptionFlow());
            orderRepository.updateOrder(orderSalva.getId(), orderDataTable.getNfeExceptionFlow());
        });
    }
    
    public void alterar(List<OrderDataTable> orderDataTableList) {
    	orderDataTableList.forEach(orderDataTable -> {
    		Order order = gerarOrder(orderDataTable);
    		Order orderSalva = orderRepository.saveAndFlush(order);
    		orderSalva.setNfeExceptionFlow(order.getNfeExceptionFlow());
    		orderRepository.updateOrder(orderSalva.getId(), orderDataTable.getNfeExceptionFlow());
    	});
    }

    private Order gerarOrder(OrderDataTable orderDataTable) {
        return Order.builder()
                .id(orderDataTable.getId())
                .code(orderDataTable.getCode())
                .partialId(orderDataTable.getPartialId())
                .number(orderDataTable.getNumber())
                .waveCode(orderDataTable.getWaveCode())
                .status(OrderStatus.getEnum(orderDataTable.getStatus()))
                .targetStore(gerarTargetStore(orderDataTable))
                .tag(orderDataTable.getTag())
                .priority(orderDataTable.getPriority())
                .originStore(gerarTargetStore(orderDataTable))
                .groupPriority(orderDataTable.getGroupPriority())
                .allowPartialBilling(orderDataTable.getAllowPartialBilling())
                .shipping(orderDataTable.getShipping())
                .invoiceNumber(orderDataTable.getInvoiceNumber())
                .nsu(orderDataTable.getNsu())
                .nfeExceptionFlow(orderDataTable.getNfeExceptionFlow())
                .version(orderDataTable.getVersion())
                .build();
    }

	private Store gerarTargetStore(OrderDataTable orderDataTable) {
        return Store.builder()
                .id(orderDataTable.getTargetStoreId())
                .build();
    }
}