package br.com.lojasrenner.isldevolution.response;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Builder
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreCreditOrderResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String storeCredit;

    private Long vtId;

    private String orderId;

    private String orderCode;

    private Boolean success;

    private String status;

    private String statusMessage;

    private String errorMessage;

    private Double amount;

    private String currency;

    private ZonedDateTime createdAt;

    private LocalDate validUntil;

    private Integer expirationDays;

    private Boolean approved;

    private ZonedDateTime approvedAt;

    private String approvedBy;

    private String traceId;

    private Integer attemptNumber;

    private Integer maxRetries;

    private String deepLink;

    private String reference;
}
