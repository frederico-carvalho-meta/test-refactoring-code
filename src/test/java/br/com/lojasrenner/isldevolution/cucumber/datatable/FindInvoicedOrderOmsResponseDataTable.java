package br.com.lojasrenner.isldevolution.cucumber.datatable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FindInvoicedOrderOmsResponseDataTable {

	private String applicationName;
	private String storeCode;
	private String company;
	private String collaboratorUid;
	
    private String code;
    private String source;
    private String partOrderId;
    @JsonProperty("autorizationKey")
    private String authorizationKey;
    private String file;
    private String pdvId;
    private String numberBilling;
    private String serie;
}