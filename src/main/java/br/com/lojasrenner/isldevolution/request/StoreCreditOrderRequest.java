package br.com.lojasrenner.isldevolution.request;

import lombok.*;

import java.io.Serializable;

@Getter
@Builder
@ToString(of = {"orderId", "orderCode"})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreCreditOrderRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private String orderCode;

    private Long customerId;

    private String customerDocument;

    private String customerName;

    private String customerEmail;

    private String customerPhone;

    private Double amount;

    private String reason;

    private String traceId;

    private String source;

    private Boolean autoApproval;

    private Integer expirationDays;

    private String deliveryType;

    private String companyId;
}