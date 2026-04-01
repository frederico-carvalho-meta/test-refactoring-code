package br.com.lojasrenner.isldevolution.cucumber.datatable;

import static lombok.AccessLevel.NONE;

import java.io.Serializable;

import br.com.lojasrenner.isldevolution.entity.Shipping;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDataTable implements Serializable {

	private static final long serialVersionUID = -3451577080887476903L;

	private Long id;
    private String code;
    @Getter(NONE)
    private String partialId;
    private String number;
    @Getter(NONE)
    private String waveCode;
    private String status;
    private Long responsibleId;
    private Long targetStoreId;
    private String tag;
    private Long priority;
    private Long groupPriority;
    private Boolean allowPartialBilling;
    private Shipping shipping;
    private String invoiceNumber;
    private Long nsu;
    private Boolean nfeExceptionFlow;
    private long version;

    public String getPartialId() {
        if (partialId == null || "".equalsIgnoreCase(partialId)) {
            return null;
        }
        return partialId;
    }

    public String getWaveCode() {
        if (waveCode == null || "".equalsIgnoreCase(waveCode)) {
            return null;
        }
        return waveCode;
    }
}