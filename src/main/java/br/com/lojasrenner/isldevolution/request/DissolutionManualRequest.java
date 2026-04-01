package br.com.lojasrenner.isldevolution.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DissolutionManualRequest {
    private String orderCode;
    private Long orderId;
    private String reason;
}
