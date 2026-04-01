package br.com.lojasrenner.isldevolution.response;

import lombok.*;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Builder
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RmaOrderResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String rmaCode;

    private Long rmaId;

    private String orderId;

    private String orderCode;

    private String storeCredit;

    private Boolean success;

    private String statusMessage;

    private String errorMessage;

    private String statusCode;

    private Integer totalItems;

    private Double totalValue;

    private String reason;

    private Boolean stockIntegrated;

    private String stockIntegrationStatus;

    private Boolean autoApproved;

    private ZonedDateTime createdAt;

    private ZonedDateTime approvedAt;

    private String createdBy;

    private String approvedBy;

    private String traceId;

    private Integer attemptNumber;

    private Integer maxRetries;
}
