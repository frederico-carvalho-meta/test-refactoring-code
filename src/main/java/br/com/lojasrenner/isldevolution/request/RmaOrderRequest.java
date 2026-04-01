package br.com.lojasrenner.isldevolution.request;

import br.com.lojasrenner.isldevolution.entity.Item;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Builder
@ToString(of = {"orderId", "orderCode", "storeCode"})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RmaOrderRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private String orderCode;

    private String storeCredit;

    private Long customerId;

    private String customerDocument;

    private String customerName;

    private List<Item> items;

    private Integer totalItems;

    private Double totalValue;

    private String reason;

    private String traceId;

    private Boolean autoStockIntegration;

    private Boolean autoApproval;

    private String referenceNumber;

    private String comments;
}
