package br.com.lojasrenner.isldevolution.cucumber.datatable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StoreDataTable implements Serializable {

	private static final long serialVersionUID = 1492355971905636179L;

	private Long id;
    private String company;
    private String code;
    private String name;
    private boolean active;
    private Long limitOrderWave;
    private Long limitItemWave;
    private String address;
    private String stateName;
    private String countryName;
    private String postalCode;
    private String cityName;
}