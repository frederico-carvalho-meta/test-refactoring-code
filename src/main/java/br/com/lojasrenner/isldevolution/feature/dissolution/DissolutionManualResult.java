package br.com.lojasrenner.isldevolution.feature.dissolution;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class DissolutionManualResult {
    private Boolean success;
    private String storeCredit;
    private String rmaCode;
}