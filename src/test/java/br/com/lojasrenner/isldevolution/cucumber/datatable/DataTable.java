package br.com.lojasrenner.isldevolution.cucumber.datatable;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DataTable {

	private String collaboratorUid;
	private String storeCode;
	private String company;
	private String locale;
	private String page;
	private String size;
}