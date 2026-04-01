package br.com.lojasrenner.isldevolution.response;


import lombok.Builder;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
@Builder
public class DissolutionManualResponse {
    private Boolean success;
    private String message;
    private String orderCode;
    private String storeCreditCode;
    private String rmaCode;
    private ZonedDateTime timestamp;
}