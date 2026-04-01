package br.com.lojasrenner.isldevolution.request;

import br.com.lojasrenner.isldevolution.entity.Item;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Builder
@ToString(of = {"orderId", "orderCode"})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RmaClientRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private String orderCode;

    private String storeCredit;

    private Long customerId;

    private List<Item> items;

    private String reason;

    private Boolean autoStockIntegration;

    private String traceId;

    private String source;

    private String applicationName;
}
